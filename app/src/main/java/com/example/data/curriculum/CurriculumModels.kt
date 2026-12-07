package com.example.data.curriculum

enum class CompetencePhase(
    val code: String,
    val title: String,
    val subtitle: String,
    val eloTrendSummary: String,
    val isRegulationPeriod: Boolean = false
) {
    II(
        code = "II",
        title = "Incapacidad inconsciente",
        subtitle = "Fase 1 del ciclo de competencia",
        eloTrendSummary = "Tendencia orientativa personal: suele perder ~50–200 Elo al exponerse a conceptos nuevos aún no detectados."
    ),
    IC(
        code = "IC",
        title = "Incapacidad consciente",
        subtitle = "Fase 2 del ciclo de competencia",
        eloTrendSummary = "Tendencia orientativa personal: suele perder ~50–80 Elo mientras intenta aplicar ideas nuevas con esfuerzo consciente."
    ),
    CC(
        code = "CC",
        title = "Capacidad consciente",
        subtitle = "Fase 3 del ciclo de competencia",
        eloTrendSummary = "Tendencia orientativa personal: suele ganar ~100 Elo al ejecutar planes correctamente con cálculo deliberado."
    ),
    CI(
        code = "CI",
        title = "Capacidad inconsciente",
        subtitle = "Fase 4 del ciclo de competencia",
        eloTrendSummary = "Tendencia orientativa personal: suele ganar ~120–300 Elo cuando los patrones fluyen de forma automática."
    ),
    RG(
        code = "RG",
        title = "Regulación",
        subtitle = "Periodo de regulación (no es una 5.ª fase de competencia)",
        eloTrendSummary = "Tendencia orientativa personal: puede perder ~30 Elo o mantenerse/ganar +5 o más durante la consolidación.",
        isRegulationPeriod = true
    );

    fun nextInCycle(): CompetencePhase = when (this) {
        II -> IC
        IC -> CC
        CC -> CI
        CI -> RG
        RG -> II
    }

    companion object {
        fun fromCode(code: String): CompetencePhase =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: II
    }
}

enum class SessionDurationType(val totalMinutes: Int, val label: String) {
    NINETY(90, "90 min"),
    ONE_EIGHTY(180, "180 min")
}

enum class ActivitySlotKey {
    TACTICS,
    STRATEGIC,
    POSITIONAL,
    MASTER_GAME,
    VIDEO,
    CONCLUSIONS
}

data class SessionActivitySpec(
    val key: ActivitySlotKey,
    val title: String,
    val minutes: Int,
    val description: String
)

data class TrainingBlock(
    val number: Int,
    val title: String,
    val objective: String
)

data class TrainingSession(
    val dayNumber: Int,
    val dateDisplay: String, // dd/MM/yyyy
    val isoDate: String,     // yyyy-MM-dd
    val blockNumber: Int,
    val title: String,
    val youtubeUrl: String,
    val durationType: SessionDurationType
) {
    fun activities(): List<SessionActivitySpec> = when (durationType) {
        SessionDurationType.ONE_EIGHTY -> listOf(
            SessionActivitySpec(
                ActivitySlotKey.TACTICS,
                "Táctica y cálculo",
                20,
                "Amenazas propias/rivales, jugadas candidatas, variantes completas, respuestas forzadas, evaluación final y descarte de alternativas."
            ),
            SessionActivitySpec(
                ActivitySlotKey.STRATEGIC,
                "Estudio estratégico",
                35,
                "Explicación del concepto del día, ejemplos, posición ilustrativa, preguntas de comprensión, aplicación práctica y errores típicos."
            ),
            SessionActivitySpec(
                ActivitySlotKey.POSITIONAL,
                "Ejercicio posicional",
                45,
                "Posición real verificada en tablero interactivo: formula un plan antes de revelar solución y variantes."
            ),
            SessionActivitySpec(
                ActivitySlotKey.MASTER_GAME,
                "Partida magistral",
                40,
                "Reproducción interactiva, pausas críticas, 3 decisiones estratégicas, estructura de peones y análisis bilateral."
            ),
            SessionActivitySpec(
                ActivitySlotKey.VIDEO,
                "Vídeo del día",
                25,
                "Visualización enfocada del vídeo asignado y registro de ideas clave."
            ),
            SessionActivitySpec(
                ActivitySlotKey.CONCLUSIONS,
                "Conclusiones",
                15,
                "Síntesis escrita, debilidades detectadas y preparación de las 8 partidas rapid posteriores."
            )
        )
        SessionDurationType.NINETY -> listOf(
            SessionActivitySpec(
                ActivitySlotKey.TACTICS,
                "Táctica y cálculo",
                15,
                "Protocolo completo de cálculo: amenazas, candidatas, variantes, respuestas forzadas, evaluación y descarte."
            ),
            SessionActivitySpec(
                ActivitySlotKey.STRATEGIC,
                "Repaso estratégico (incluye vídeo)",
                25,
                "Concepto del día, ejemplos ilustrativos, errores típicos y visualización integrada del vídeo asignado."
            ),
            SessionActivitySpec(
                ActivitySlotKey.POSITIONAL,
                "Ejercicio posicional",
                25,
                "Posición verificada en tablero interactivo con formulación de plan antes de ver la solución."
            ),
            SessionActivitySpec(
                ActivitySlotKey.MASTER_GAME,
                "Partida magistral",
                15,
                "Reproducción y revisión de momentos críticos, 3 decisiones y estructura de peones."
            ),
            SessionActivitySpec(
                ActivitySlotKey.CONCLUSIONS,
                "Conclusiones",
                10,
                "Cierre breve de aprendizajes y registro antes de la tarea separada de 8 partidas rapid."
            )
        )
    }
}

data class TacticalExercise(
    val id: String,
    val blockNumber: Int,
    val title: String,
    val source: String,
    val fen: String,
    val sideToMoveSpanish: String,
    val promptQuestion: String,
    val solutionUci: String,
    val solutionSan: String,
    val forcedLine: String,
    val discardedAlternatives: String,
    val finalEvaluation: String
)

data class PositionalExercise(
    val id: String,
    val blockNumber: Int,
    val title: String,
    val fen: String,
    val sourcePgnOrGame: String,
    val players: String,
    val tournamentAndYear: String,
    val moveNumber: Int,
    val sideToMoveSpanish: String,
    val strategicTheme: String,
    val objective: String,
    val solutionSan: String,
    val explainedSolution: String,
    val relevantVariations: String
)

data class MasterGame(
    val id: String,
    val blockNumber: Int,
    val title: String,
    val players: String,
    val tournamentAndYear: String,
    val sourceReference: String,
    val strategicFocus: String,
    val pgn: String,
    val criticalMovePlies: List<Int>,
    val threeStrategicDecisions: List<String>,
    val pawnStructureAndKeySquares: String,
    val bothSidesAnalysis: String
)

data class StrategicConceptGuide(
    val blockNumber: Int,
    val themeTitle: String,
    val explanation: String,
    val concreteExamples: String,
    val illustrativeFen: String,
    val illustrativeCaption: String,
    val comprehensionQuestions: List<String>,
    val practicalApplication: String,
    val typicalErrors: List<String>
)

data class ExamQuestion(
    val id: String,
    val targetCode: String, // II, IC, CC, CI, RG, or GENERAL
    val topic: String,
    val question: String,
    val fen: String?, // optional board preview
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)
