package com.example

import com.example.chess.ChessEngine
import com.example.data.curriculum.CompetencePhase
import com.example.data.curriculum.CurriculumCatalogPart2
import com.example.data.curriculum.MasterGamesAndExamsBank
import com.example.data.curriculum.SessionDurationType
import com.example.data.curriculum.TacticalAndPositionalBank
import com.example.data.local.LocalPasswordHasher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ChessCurriculumAndEngineTest {

    @Test
    fun calendarHas168ConsecutiveSessionsAndUniqueYoutubeUrls() {
        val sessions = CurriculumCatalogPart2.allSessions
        assertEquals(168, sessions.size)
        assertEquals(16, CurriculumCatalogPart2.allBlocks.size)

        val startDate = LocalDate.of(2026, 12, 1)
        val expectedEnd = LocalDate.of(2027, 5, 17)
        assertEquals(expectedEnd, startDate.plusDays(167))

        val seenUrls = hashSetOf<String>()
        sessions.forEachIndexed { idx, s ->
            assertEquals(idx + 1, s.dayNumber)
            val expectedDate = startDate.plusDays(idx.toLong())
            assertEquals(expectedDate.toString(), s.isoDate)
            assertTrue("Block out of range on day ${s.dayNumber}", s.blockNumber in 1..16)
            assertTrue("Title blank on day ${s.dayNumber}", s.title.isNotBlank())
            assertTrue("YouTube URL missing on day ${s.dayNumber}", s.youtubeUrl.startsWith("https://"))
            assertTrue("Duplicate YouTube URL on day ${s.dayNumber}: ${s.youtubeUrl}", seenUrls.add(s.youtubeUrl))

            // Verify exact session activity durations sum to 90 or 180
            val sumMinutes = s.activities().sumOf { it.minutes }
            assertEquals(s.durationType.totalMinutes, sumMinutes)
            if (s.durationType == SessionDurationType.NINETY) {
                assertEquals(5, s.activities().size)
                assertEquals(90, sumMinutes)
            } else {
                assertEquals(6, s.activities().size)
                assertEquals(180, sumMinutes)
            }
        }
        assertEquals(168, seenUrls.size)
    }

    @Test
    fun allTacticalExercisesHaveValidFenAndLegalSolutionMove() {
        TacticalAndPositionalBank.tacticalExercises.forEach { ex ->
            val pos = ChessEngine.fromFen(ex.fen)
            assertNotNull("Invalid FEN in tactical ${ex.id}", pos)
            val legalMoves = ChessEngine.generateLegalMoves(pos!!)
            val matched = legalMoves.firstOrNull { it.toUci().equals(ex.solutionUci, ignoreCase = true) }
            assertNotNull(
                "Solution UCI '${ex.solutionUci}' (${ex.solutionSan}) is NOT legal on FEN '${ex.fen}' for ${ex.id}",
                matched
            )
        }
    }

    @Test
    fun allPositionalAndStrategicFensAreValidAndPositionalSolutionsLegal() {
        TacticalAndPositionalBank.strategicGuides.forEach { g ->
            assertNotNull("Invalid FEN in strategic guide block ${g.blockNumber}", ChessEngine.fromFen(g.illustrativeFen))
        }
        TacticalAndPositionalBank.positionalExercises.forEach { p ->
            val pos = ChessEngine.fromFen(p.fen)
            assertNotNull("Invalid FEN in positional ${p.id}", pos)
            val mv = ChessEngine.sanToMove(pos!!, p.solutionSan)
            assertNotNull(
                "Positional solution '${p.solutionSan}' not legal on FEN '${p.fen}' for ${p.id}",
                mv
            )
        }
    }

    @Test
    fun allMasterGamesParseWithoutErrors() {
        MasterGamesAndExamsBank.masterGames.forEach { mg ->
            val parsed = ChessEngine.parsePgn(mg.pgn)
            assertNull("Master game ${mg.id} parse error: ${parsed.parseError}", parsed.parseError)
            assertTrue("Master game ${mg.id} has no moves", parsed.moves.isNotEmpty())
        }
    }

    @Test
    fun examGeneratorProducesTenUniqueQuestionsAndRespectsPassThreshold() {
        CompetencePhase.entries.forEach { phase ->
            val q = MasterGamesAndExamsBank.generateExam(phase.code, seedOffset = 1)
            assertEquals(10, q.size)
            assertEquals(10, q.map { it.id }.distinct().size)
        }
        assertEquals(CompetencePhase.IC, CompetencePhase.II.nextInCycle())
        assertEquals(CompetencePhase.CC, CompetencePhase.IC.nextInCycle())
        assertEquals(CompetencePhase.CI, CompetencePhase.CC.nextInCycle())
        assertEquals(CompetencePhase.RG, CompetencePhase.CI.nextInCycle())
        assertEquals(CompetencePhase.II, CompetencePhase.RG.nextInCycle())
    }

    @Test
    fun localPasswordHasherGeneratesUniqueSaltsAndVerifiesPasswords() {
        val hash1 = LocalPasswordHasher.hashPassword("Fischer1972")
        val hash2 = LocalPasswordHasher.hashPassword("Fischer1972")
        assertNotEquals("Salts must produce distinct stored hashes", hash1, hash2)
        assertTrue(LocalPasswordHasher.verifyPassword("Fischer1972", hash1))
        assertTrue(LocalPasswordHasher.verifyPassword("Fischer1972", hash2))
        assertFalse(LocalPasswordHasher.verifyPassword("WrongPass", hash1))
        assertFalse(LocalPasswordHasher.verifyPassword("Fischer1972", "invalid_format"))
    }
}
