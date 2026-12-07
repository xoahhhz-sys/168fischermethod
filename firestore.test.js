const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_chess_123";
const BOB_UID = "bob_chess_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function validProfilePayload(uid) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    currentRapidElo: 1500,
    currentBlitzElo: 1420,
    bestRapidElo: 1520,
    targetRapidElo: 2100,
    currentPhase: "II",
    currentCycleNumber: 1,
    activePhaseStartedAt: "2026-12-01",
    activePhaseStartElo: 1500,
    activePhaseMaxElo: 1520,
    activePhaseMinElo: 1480,
    totalTrainingMinutes: 180,
    lichessUsername: "fischer_student",
    skippedPhases: [],
    skippedCyclesCount: 0,
    masteredTopics: ["Complejo de casillas débiles"],
    recurringWeaknesses: [],
    createdAt: now,
    updatedAt: now,
  };
}

function validSessionPayload(uid, day = 1) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    dayNumber: day,
    completed: false,
    videoWatched: false,
    tacticsSolved: false,
    positionalSolved: false,
    masterGameReviewed: false,
    notes: "Control de casillas d5 y f5",
    conclusions: "",
    strategicPlan: "Maniobra Cd2-f1-e3-d5",
    masterGameDecisions: "",
    tacticsSeconds: 1200,
    strategicSeconds: 0,
    positionalSeconds: 0,
    masterGameSeconds: 0,
    videoSeconds: 0,
    conclusionsSeconds: 0,
    exercisesSolvedCount: 2,
    errorCount: 0,
    rapidGamesCount: 0,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user cannot read or write any user profile or subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sessionProgress").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("rapidGames").get()
  );
});

test("Authenticated owner can create and partially update UserProfile, rejecting ghost fields and invalid phase", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));

  // Partial update allowed fields
  await assertSucceeds(
    profileRef.update({
      currentRapidElo: 1580,
      bestRapidElo: 1580,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid phase enum
  await assertFails(
    profileRef.update({
      currentPhase: "INVALID",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt change
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Authenticated user cannot read or write another user's data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ currentRapidElo: 2100 })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sessionProgress")
      .doc("day_1")
      .set(validSessionPayload(ALICE_UID, 1))
  );
});

test("SessionProgress, PhaseRecord, ExamResult, RapidGame, EloEntry, and CoachMessage succeed for owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);
  const now = new Date(Date.now() - 1000);

  // SessionProgress create + update + reject @DocumentId 'id'
  await assertSucceeds(
    userRef.collection("sessionProgress").doc("day_1").set(validSessionPayload(ALICE_UID, 1))
  );
  await assertSucceeds(
    userRef.collection("sessionProgress").doc("day_1").update({
      completed: true,
      videoWatched: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    userRef.collection("sessionProgress").doc("day_2").set({
      ...validSessionPayload(ALICE_UID, 2),
      id: "day_2",
    })
  );
  await assertSucceeds(userRef.collection("sessionProgress").get());

  // PhaseRecord
  await assertSucceeds(
    userRef.collection("phaseRecords").doc("rec_1").set({
      userId: ALICE_UID,
      cycleNumber: 1,
      phaseCode: "II",
      startDate: "2026-12-01",
      endDate: "2026-12-06",
      startElo: 1500,
      maxElo: 1520,
      minElo: 1410,
      endElo: 1430,
      eloDelta: -70,
      notes: "Transición a IC",
      createdAt: now,
      updatedAt: now,
    })
  );

  // ExamResult
  await assertSucceeds(
    userRef.collection("examResults").doc("exam_1").set({
      userId: ALICE_UID,
      targetType: "PHASE",
      targetCode: "II",
      score: 9,
      totalQuestions: 10,
      passed: true,
      skippedConfirmed: false,
      incorrectTopics: ["Finales de torres"],
      errorExplanations: ["En Lucena hay que construir el puente en la 4ta fila."],
      dateStr: "2026-12-06",
      createdAt: now,
      updatedAt: now,
    })
  );

  // RapidGame
  await assertSucceeds(
    userRef.collection("rapidGames").doc("game_1").set({
      userId: ALICE_UID,
      sessionDay: 1,
      dateStr: "2026-12-06",
      whitePlayer: "Usuario",
      blackPlayer: "Rival1500",
      userColor: "WHITE",
      result: "1-0",
      userElo: 1510,
      opponentElo: 1505,
      eloChange: 10,
      pgn: "1. e4 c5 2. Nf3 d6 3. d4 cxd4 4. Nxd4 Nf6 5. Nc3 a6 1-0",
      userPlanAnalysis: "Ocupar d5",
      recommendedPlan: "Ocupar d5 con el caballo y presionar d6",
      criticalMoments: "Jugada 12",
      tacticalErrors: 0,
      strategicErrors: 1,
      calculationErrors: 0,
      stockfishSummary: "+0.8",
      aiSummary: "Buen control central.",
      analyzedWithoutEngine: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // EloEntry
  await assertSucceeds(
    userRef.collection("eloHistory").doc("elo_1").set({
      userId: ALICE_UID,
      dateStr: "2026-12-06",
      rapidElo: 1510,
      blitzElo: 1420,
      phaseCode: "II",
      cycleNumber: 1,
      sessionDay: 1,
      note: "Inicio",
      createdAt: now,
      updatedAt: now,
    })
  );

  // CoachMessage
  await assertSucceeds(
    userRef.collection("coachMessages").doc("msg_1").set({
      userId: ALICE_UID,
      sender: "USER",
      content: "¿Cómo detecto un puesto avanzado real?",
      contextTopic: "Complejo de casillas débiles",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    userRef.collection("eloHistory").doc("elo_future").set({
      userId: ALICE_UID,
      dateStr: "2026-12-07",
      rapidElo: 1550,
      blitzElo: 0,
      phaseCode: "II",
      cycleNumber: 1,
      sessionDay: 1,
      note: "Future",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
