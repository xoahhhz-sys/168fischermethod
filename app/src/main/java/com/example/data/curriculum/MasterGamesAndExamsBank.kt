package com.example.data.curriculum

object MasterGamesAndExamsBank {

    val masterGames: List<MasterGame> = listOf(
        MasterGame(
            id = "mg_fischer_century",
            blockNumber = 1,
            title = "La Partida del Siglo — Casillas débiles e iniciativa",
            players = "Donald Byrne vs Bobby Fischer",
            tournamentAndYear = "Rosenwald Memorial, New York 1956",
            sourceReference = "Byrne - Fischer, New York 1956 (PGN completo verificado)",
            strategicFocus = "Explotación del complejo de casillas oscuras débiles y sacrificio posicional/táctico de dama por coordinación total.",
            pgn = "1. Nf3 Nf6 2. c4 g6 3. Nc3 Bg7 4. d4 O-O 5. Bf4 d5 6. Qb3 dxc4 7. Qxc4 c6 8. e4 Nbd7 9. Rd1 Nb6 10. Qc5 Bg4 11. Bg5 Na4 12. Qa3 Nxc3 13. bxc3 Nxe4 14. Bxe7 Qb6 15. Bc4 Nxc3 16. Bc5 Rfe8+ 17. Kf1 Be6 18. Bxb6 Bxc4+ 19. Kg1 Ne2+ 20. Kf1 Nxd4+ 21. Kg1 Ne2+ 22. Kf1 Nc3+ 23. Kg1 axb6 24. Qb4 Ra4 25. Qxb6 Nxd1 26. h3 Rxa2 27. Kh2 Nxf2 28. Re1 Rxe1 29. Qd8+ Bf8 30. Nxe1 Bd5 31. Nf3 Ne4 32. Qb8 b5 33. h4 h5 34. Ne5 Kg7 35. Kg1 Bc5+ 36. Kf1 Ng3+ 37. Ke1 Bb4+ 38. Kd1 Bb3+ 39. Kc1 Ne2+ 40. Kb1 Nc3+ 41. Kc1 Rc2# 0-1",
            criticalMovePlies = listOf(21, 33, 34), // 11. Bg5, 17. Kf1, 17... Be6!
            threeStrategicDecisions = listOf(
                "11... Na4! — Desvía la dama blanca y rompe el control sobre e4.",
                "17... Be6!! — Sacrifica la dama en b6 para desatar el molino sobre el rey sin enrocar en f1.",
                "24... Ra4! — Activa la torre de a8 atacando a la dama y ganando tiempos decisivos."
            ),
            pawnStructureAndKeySquares = "El avance blanco e4 dejó sin defensa la diagonal g1-a7 y las casillas oscuras centrales (e4, d4). Con el rey blanco atrapado en el centro, los alfiles negros de g7 y c4 dominan todo el tablero.",
            bothSidesAnalysis = "Byrne perdió varios tiempos con su dama (Qb3-Qc4-Qc5-Qa3) dejando su rey en e1. Fischer castigó la falta de desarrollo con precisión quirúrgica."
        ),
        MasterGame(
            id = "mg_fischer_spassky_6",
            blockNumber = 2,
            title = "Gambito de Dama: Peones colgantes y ataque — Fischer vs Spassky (1972)",
            players = "Bobby Fischer vs Boris Spassky",
            tournamentAndYear = "Campeonato del Mundo, Reikiavik 1972 (Partida 6)",
            sourceReference = "Fischer - Spassky, Reikiavik 1972, Game 6",
            strategicFocus = "Juego contra los peones colgantes c5-d5, presión en columna c abierta y transformación en ataque al rey.",
            pgn = "1. c4 e6 2. Nf3 d5 3. d4 Nf6 4. Nc3 Be7 5. Bg5 O-O 6. e3 h6 7. Bh4 b6 8. cxd5 Nxd5 9. Bxe7 Qxe7 10. Nxd5 exd5 11. Rc1 Be6 12. Qa4 c5 13. Qa3 Rc8 14. Bb5 a6 15. dxc5 bxc5 16. O-O Ra7 17. Be2 Nd7 18. Nd4 Qf8 19. Nxe6 fxe6 20. e4 d4 21. f4 Qe7 22. e5 Rb8 23. Bc4 Kh8 24. Qh3 Nf8 25. b3 a5 26. f5 exf5 27. Rxf5 Nh7 28. Rcf1 Qd8 29. Qg3 Re7 30. h4 Rbb7 31. e6 Rbc7 32. Qe5 Qe8 33. a4 Qd8 34. R1f2 Qe8 35. R2f3 Qd8 36. Bd3 Qe8 37. Qe4 Nf6 38. Rxf6 gxf6 39. Rxf6 Kg8 40. Bc4 Kh8 41. Qf4 1-0",
            criticalMovePlies = listOf(23, 39, 51),
            threeStrategicDecisions = listOf(
                "12. Qa4! y 13. Qa3 — Presión directa sobre los peones colgantes en c5 y a6.",
                "20. e4! — Aprovecha el peón d4 pasado protegido negro abriendo la diagonal del alfil de c4 hacia e6.",
                "38. Rxf6! — Sacrificio de calidad decisivo que destruye el refugio del rey."
            ),
            pawnStructureAndKeySquares = "Las negras obtienen peones colgantes c5-d5 tras 15... bxc5; Fischer provoca 20... d4 para bloquear el centro y dominar las casillas oscuras y la columna f.",
            bothSidesAnalysis = "Spassky defendió con tenacidad pero sus torres quedaron pasivas protegiendo el peón d4 y la entrada en f7/e6."
        ),
        MasterGame(
            id = "mg_fischer_petrosian_7",
            blockNumber = 4,
            title = "Puesto avanzado en c5 y columna c — Fischer vs Petrosian (1971)",
            players = "Bobby Fischer vs Tigran Petrosian",
            tournamentAndYear = "Match de Candidatos, Buenos Aires 1971 (Partida 7)",
            sourceReference = "Fischer - Petrosian, Buenos Aires 1971, Game 7",
            strategicFocus = "Ocupación de c5, invasión en la 7.ª fila y superioridad del caballo sobre el alfil malo.",
            pgn = "1. e4 c5 2. Nf3 e6 3. d4 cxd4 4. Nxd4 a6 5. Bd3 Nc6 6. Nxc6 bxc6 7. O-O d5 8. c4 Nf6 9. cxd5 cxd5 10. exd5 exd5 11. Nc3 Be7 12. Qa4+ Qd7 13. Re1 Qxa4 14. Nxa4 Be6 15. Be3 O-O 16. Bc5 Rfe8 17. Bxe7 Rxe7 18. b4 Kf8 19. Nc5 Bc8 20. f3 Rea7 21. Re5 Bd7 22. Nxd7+ Rxd7 23. Rc1 Rd6 24. Rc7 Nd7 25. Re2 g6 26. Kf2 h5 27. f4 h4 28. Kf3 f5 29. Ke3 d4+ 30. Kd2 Nb6 31. Ree7 Nd5 32. Rf7+ Ke8 33. Rb7 Nxf4 34. Bc4 1-0",
            criticalMovePlies = listOf(31, 37, 45),
            threeStrategicDecisions = listOf(
                "16. Bc5! — Cambia el buen alfil negro de e7 dejando vulnerable la casilla c5 y el peón de a6.",
                "19. Nc5! — Instala un puesto avanzado eterno en c5.",
                "24. Rc7! — Invade la séptima fila combinando amenazas de mate y ganancia de peones."
            ),
            pawnStructureAndKeySquares = "Peón aislado negro en d5 y peón débil en a6. Las casillas c5 y c7 son las llaves posicionales de la partida.",
            bothSidesAnalysis = "Fischer simplificó con precisión hacia un final donde las torres dobladas en séptima fila deciden la partida pese al peón entregado temporalmente."
        ),
        MasterGame(
            id = "mg_karpov_unzicker",
            blockNumber = 7,
            title = "Profilaxis y restricción total — Karpov vs Unzicker (1974)",
            players = "Anatoly Karpov vs Wolfgang Unzicker",
            tournamentAndYear = "Olimpiada de Niza, 1974",
            sourceReference = "Karpov - Unzicker, Nice Olympiad 1974",
            strategicFocus = "La profilaxis absoluta con Aa7!, asfixia en la columna a y ataque paciente en el flanco de rey.",
            pgn = "1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 4. Ba4 Nf6 5. O-O Be7 6. Re1 b5 7. Bb3 d6 8. c3 O-O 9. h3 Na5 10. Bc2 c5 11. d4 Qc7 12. Nbd2 Nc6 13. d5 Nd8 14. a4 Rb8 15. axb5 axb5 16. b4 Nb7 17. Nf1 Bd7 18. Be3 Ra8 19. Qd2 Rfc8 20. Bd3 g6 21. Ng3 Bf8 22. Ra2 c4 23. Bb1 Qd8 24. Ba7 Ne8 25. Bc2 Nc7 26. Rea1 Qe7 27. Bb1 Be8 28. Ne2 Nd8 29. Nh2 Bg7 30. f4 f6 31. f5 g5 32. Bc2 Bf7 33. Ng3 Nb7 34. Bd1 h6 35. Bh5 Qe8 36. Qd1 Nd8 37. Ra3 Kf8 38. R1a2 Kg8 39. Ng4 Kf8 40. Ne3 Kg8 41. Bxf7+ Nxf7 42. Qh5 Nd8 43. Qg6 Kf8 44. Nh5 1-0",
            criticalMovePlies = listOf(43, 47, 83),
            threeStrategicDecisions = listOf(
                "16. b4! — Fija la estructura y garantiza la apertura controlada de la columna a.",
                "24. Ba7!! — Jugada profiláctica legendaria que cierra el contrajuego negro en la columna a.",
                "30. f4! — Una vez inmovilizado el flanco de dama, abre el segundo frente contra el rey."
            ),
            pawnStructureAndKeySquares = "Centro cerrado con d5-e4 vs d6-e5. La casilla a7 sirve de tapón perfecto para doblar torres detrás del alfil.",
            bothSidesAnalysis = "Unzicker quedó sin rupturas válidas ni espacio de maniobra; Karpov mejoró cada pieza hasta el colapso en casillas blancas del flanco de rey."
        ),
        MasterGame(
            id = "mg_capablanca_tartakower",
            blockNumber = 5,
            title = "Actividad del rey y mayoría de peones — Capablanca vs Tartakower (1924)",
            players = "José Raúl Capablanca vs Savielly Tartakower",
            tournamentAndYear = "Torneo Internacional de New York, 1924",
            sourceReference = "Capablanca - Tartakower, New York 1924",
            strategicFocus = "Técnica de finales de torres, sacrificio posicional de peones por actividad del rey y creación de peones pasados.",
            pgn = "1. d4 e6 2. Nf3 f5 3. c4 Nf6 4. Bg5 Be7 5. Nc3 O-O 6. e3 b6 7. Bd3 Bb7 8. O-O Qe8 9. Qe2 Ne4 10. Bxe7 Nxc3 11. bxc3 Qxe7 12. a4 Bxf3 13. Qxf3 Nc6 14. Rfb1 Rae8 15. Qh3 Rf6 16. f4 Na5 17. Qf3 d6 18. Re1 Qd7 19. e4 fxe4 20. Qxe4 g6 21. g3 Kf8 22. Kg2 Rf7 23. h4 d5 24. cxd5 exd5 25. Qxe8+ Qxe8 26. Rxe8+ Kxe8 27. h5 Rf6 28. hxg6 hxg6 29. Rh1 Kf8 30. Rh7 Rc6 31. g4 Nc4 32. g5 Ne3+ 33. Kf3 Nf5 34. Bxf5 gxf5 35. Kg3 Rxc3+ 36. Kh4 Rf3 37. g6 Rxf4+ 38. Kg5 Re4 39. Kf6 Kg8 40. Rg7+ Kh8 41. Rxc7 Re8 42. Kxf5 Re4 43. Kf6 Rf4+ 44. Ke5 Rg4 45. g7+ Kg8 46. Rxa7 Rg1 47. Kxd5 Rc1 48. Kd6 Rc2 49. d5 Rc1 50. Rc7 Ra1 51. Kc6 Rxa4 52. d6 1-0",
            criticalMovePlies = listOf(67, 69, 75),
            threeStrategicDecisions = listOf(
                "34. Bxf5! — Acepta peones doblados enemigos en f5 y prepara la marcha triunfal del rey.",
                "35. Kg3! — Entrega el peón c3 para que el rey blanco entre vía h4-g5-f6.",
                "39. Kf6! — Crea amenazas de mate que inmovilizan por completo la torre negra."
            ),
            pawnStructureAndKeySquares = "El paso del rey blanco por las casillas g5 y f6 convierte el peón g en arma mortal.",
            bothSidesAnalysis = "Obra maestra de evaluación dinámica del final: el rey activo supera ampliamente la ventaja material temporal de peones."
        ),
        MasterGame(
            id = "mg_morphy_opera",
            blockNumber = 12,
            title = "Desarrollo y ataque al rey en el centro — Morphy (Ópera 1858)",
            players = "Paul Morphy vs Duque Karl / Conde Isouard",
            tournamentAndYear = "París, 1858",
            sourceReference = "Morphy - Duke Karl / Count Isouard, Paris 1858",
            strategicFocus = "Castigar pérdidas de tiempo en la apertura, abrir líneas contra el rey no enrocado y coordinación total.",
            pgn = "1. e4 e5 2. Nf3 d6 3. d4 Bg4 4. dxe5 Bxf3 5. Qxf3 dxe5 6. Bc4 Nf6 7. Qb3 Qe7 8. Nc3 c6 9. Bg5 b5 10. Nxb5 cxb5 11. Bxb5+ Nbd7 12. O-O-O Rd8 13. Rxd7 Rxd7 14. Rd1 Qe6 15. Bxd7+ Nxd7 16. Qb8+ Nxb8 17. Rd8# 1-0",
            criticalMovePlies = listOf(19, 25, 31),
            threeStrategicDecisions = listOf(
                "10. Nxb5! — Sacrifica una pieza menor para abrir diagonales y columnas contra e8.",
                "12. O-O-O! — Enroque largo que incorpora la última torre al ataque en la columna d.",
                "16. Qb8+! — Sacrificio de dama de atracción para Rd8#."
            ),
            pawnStructureAndKeySquares = "La columna d y las casillas claras alrededor de e8 colapsan por falta de enroque.",
            bothSidesAnalysis = "Ejemplo didáctico obligatorio de cómo cada tiempo perdido en apertura se castiga abriendo el centro."
        ),
        MasterGame(
            id = "mg_steinitz_bardeleben",
            blockNumber = 10,
            title = "Ruptura central y ataque en la 7.ª fila — Steinitz vs Bardeleben (1895)",
            players = "Wilhelm Steinitz vs Curt von Bardeleben",
            tournamentAndYear = "Hastings 1895",
            sourceReference = "Steinitz - von Bardeleben, Hastings 1895",
            strategicFocus = "Ruptura central d4-d5 para abrir líneas, puesto avanzado e6 y secuencia forzada contra el rey.",
            pgn = "1. e4 e5 2. Nf3 Nc6 3. Bc4 Bc5 4. c3 Nf6 5. d4 exd4 6. cxd4 Bb4+ 7. Nc3 d5 8. exd5 Nxd5 9. O-O Be6 10. Bg5 Be7 11. Bxd5 Bxd5 12. Nxd5 Qxd5 13. Bxe7 Nxe7 14. Re1 f6 15. Qe2 Qd7 16. Rac1 c6 17. d5 cxd5 18. Nd4 Kf7 19. Ne6 Rhc8 20. Qg4 g6 21. Ng5+ Ke8 22. Rxe7+ Kf8 23. Rf7+ Kg8 24. Rg7+ Kh8 25. Rxh7+ 1-0",
            criticalMovePlies = listOf(33, 41, 43),
            threeStrategicDecisions = listOf(
                "17. d5! — Sacrificio de peón para despejar la casilla d4 para el caballo y abrir la columna e.",
                "18. Nd4! — Activa el caballo hacia el puesto avanzado e6.",
                "22. Rxe7+! — Aprovecha la debilidad de la última fila con combinación inmortal."
            ),
            pawnStructureAndKeySquares = "La ruptura d4-d5 destruye la cohesión negra impidiendo el enroque artificial.",
            bothSidesAnalysis = "Steinitz demostró que la iniciativa táctica nace de una ventaja sólida de desarrollo y estructura."
        ),
        MasterGame(
            id = "mg_petrosian_spassky_10",
            blockNumber = 15,
            title = "Sacrificio de calidad posicional y remate — Petrosian vs Spassky (1966)",
            players = "Tigran Petrosian vs Boris Spassky",
            tournamentAndYear = "Campeonato del Mundo, Moscú 1966 (Partida 10)",
            sourceReference = "Petrosian - Spassky, Moscow 1966, Game 10",
            strategicFocus = "Control central, ataque en columnas abiertas del flanco de rey y sacrificio de calidad por coordinación.",
            pgn = "1. Nf3 Nf6 2. g3 g6 3. c4 Bg7 4. Bg2 O-O 5. O-O Nc6 6. Nc3 d6 7. d4 a6 8. d5 Na5 9. Nd2 c5 10. Qc2 e5 11. b3 Ng4 12. e4 f5 13. exf5 gxf5 14. Nd1 b5 15. f3 e4 16. Bb2 exf3 17. Bxf3 Bxb2 18. Qxb2 Ne5 19. Be2 f4 20. gxf4 Bh3 21. Ne3 Bxf1 22. Rxf1 Ng6 23. Bg4 Nxf4 24. Rxf4 Rxf4 25. Be6+ Rf7 26. Ne4 Qh4 27. Nxd6 Qg5+ 28. Kh1 Qxe3 29. Bxf7+ Kf8 30. Qh8+ Ke7 1-0",
            criticalMovePlies = listOf(41, 47, 57),
            threeStrategicDecisions = listOf(
                "21. Ne3! — Cede la calidad en f1 para dominar las casillas claras y encerrar el rey negro.",
                "24. Rxf4! — Segundo sacrificio de calidad que deja al alfil en e6 y al caballo listos para el mate.",
                "29. Bxf7+! — Recupera la iniciativa mortal sobre la octava fila."
            ),
            pawnStructureAndKeySquares = "Las casillas claras e6, f5 y la diagonal a1-h8 compensan con creces el material sacrificado.",
            bothSidesAnalysis = "Obra cumbre de compensación dinámica y cálculo defensivo-ofensivo."
        )
    )

    fun getMasterGameForBlock(blockNumber: Int): MasterGame {
        val exact = masterGames.firstOrNull { it.blockNumber == blockNumber }
        if (exact != null) return exact
        return when (blockNumber) {
            3, 6, 9, 13 -> masterGames[2] // Fischer vs Petrosian
            8, 11 -> masterGames[3] // Karpov vs Unzicker
            14 -> masterGames[1] // Fischer vs Spassky
            16 -> masterGames[4] // Capablanca vs Tartakower
            else -> masterGames[0] // Byrne vs Fischer
        }
    }

    // Large varied question bank for 10-question phase/cycle skip exams (no hints, varied pool!)
    val examQuestionBank: List<ExamQuestion> = listOf(
        // II — Incapacidad inconsciente / fundamentos de casillas débiles, estructura y piezas
        ExamQuestion(
            id = "ex_1",
            targetCode = "II",
            topic = "Casillas débiles y puestos avanzados",
            question = "¿Qué condición define a un puesto avanzado real en el medio juego?",
            fen = null,
            options = listOf(
                "Cualquier casilla central donde pueda saltar un caballo una jugada.",
                "Una casilla en campo rival que no puede ser atacada por peones enemigos, protegida por un peón propio y accesible.",
                "Una casilla situada detrás de tu propia cadena de peones en la segunda fila.",
                "Un peón pasado bloqueado en la cuarta fila."
            ),
            correctIndex = 1,
            explanation = "Un puesto avanzado real requiere que ningún peón rival pueda expulsar a nuestra pieza y que exista una ruta segura (y preferiblemente apoyo de peón propio)."
        ),
        ExamQuestion(
            id = "ex_2",
            targetCode = "II",
            topic = "Alfil malo",
            question = "¿Cómo se define un 'alfil malo' en ajedrez posicional?",
            fen = "r2qk2r/pp1nbppp/2p1p3/3pP3/3P4/2PB1N2/PP3PPP/R1BQ1RK1 b kq - 0 10",
            options = listOf(
                "Un alfil que se mueve por las casillas del mismo color que la mayoría de sus propios peones centrales bloqueados.",
                "Un alfil que no ha sido fianchetado en b2 o g2.",
                "Un alfil capturado antes de la jugada 15.",
                "Cualquier alfil que defiende un peón en la columna torre."
            ),
            correctIndex = 0,
            explanation = "Cuando los peones centrales fijos están en el mismo color que el alfil, restringen sus diagonales y lo convierten en una pieza pasiva."
        ),
        ExamQuestion(
            id = "ex_3",
            targetCode = "II",
            topic = "Peón de dama aislado",
            question = "Cuando juegas CON un peón de dama aislado en d4, ¿qué estrategia general debes buscar en el medio juego?",
            fen = "r1bq1rk1/pp3ppp/2n1pn2/3p4/3P4/2NB1N2/PP3PPP/R1BQ1RK1 w - - 0 10",
            options = listOf(
                "Cambiar todas las piezas menores y damas cuanto antes para llegar a un final puro.",
                "Mantener piezas activas, usar las casillas e5/c5 y buscar iniciativa o ruptura d4-d5.",
                "Retroceder con las torres a la primera fila y esperar.",
                "Doblar peones en la columna c voluntariamente."
            ),
            correctIndex = 1,
            explanation = "El peón aislado compensa su debilidad estática en el final con actividad de piezas y ataque en el medio juego."
        ),
        ExamQuestion(
            id = "ex_4",
            targetCode = "IC",
            topic = "Juego contra el peón aislado",
            question = "¿Cuál es el objetivo prioritario del bando que juega CONTRA un peón aislado en d4?",
            fen = null,
            options = listOf(
                "Permitir el avance d4-d5 para abrir la posición.",
                "Bloquear d5 con un caballo o pieza estable, cambiar piezas menores y presionar el peón.",
                "Lanzar los peones del enroque sin desarrollar las piezas.",
                "Entregar la pareja de alfiles para ganar un tiempo de dama."
            ),
            correctIndex = 1,
            explanation = "El bloqueo en d5 paraliza la ruptura liberadora y los cambios de piezas menores magnifican la debilidad estática de d4."
        ),
        ExamQuestion(
            id = "ex_5",
            targetCode = "IC",
            topic = "Cadenas de peones",
            question = "En una cadena de peones cerrada (ej. d4-e5 contra d5-e6), ¿dónde debe atacar normalmente el bando con el peón más atrasado?",
            fen = null,
            options = listOf(
                "En la cabeza de la cadena mediante avances frontales sin apoyo.",
                "En la base de la cadena enemiga mediante rupturas laterales (como ...c5 o f4-f5).",
                "Exclusivamente en las columnas a y h.",
                "Moviendo el rey hacia el centro en pleno medio juego."
            ),
            correctIndex = 1,
            explanation = "Minar la base de la cadena (como d4 con ...c5 en la Francesa) destruye el soporte de toda la estructura."
        ),
        ExamQuestion(
            id = "ex_6",
            targetCode = "IC",
            topic = "Mayorías de peones",
            question = "Al movilizar una mayoría sana de 3 contra 2 en el flanco de dama, ¿qué peón debe avanzar primero por norma general?",
            fen = null,
            options = listOf(
                "El peón que tiene un peón enemigo justo enfrente.",
                "El peón candidato (el que no tiene peón rival enfrente en su columna).",
                "Siempre el peón de la columna a.",
                "Ninguno; la mayoría solo sirve si se sacrifica."
            ),
            correctIndex = 1,
            explanation = "Avanzar primero el peón candidato impide que la minoría enemiga fije y bloquee la mayoría."
        ),
        ExamQuestion(
            id = "ex_7",
            targetCode = "CC",
            topic = "Columnas abiertas e invasión",
            question = "¿Qué error típico arruina el control de una columna abierta?",
            fen = null,
            options = listOf(
                "Doblar torres en la columna.",
                "Cambiar todas las torres en la columna sin tener acceso a casillas de invasión ni ventaja en el final.",
                "Apoyar la entrada en séptima fila con un alfil o caballo.",
                "Controlar las casillas de penetración c7/c8."
            ),
            correctIndex = 1,
            explanation = "Cambiar torres sin ganar una invasión o ventaja concreta regala el trabajo previo realizado para dominar la columna."
        ),
        ExamQuestion(
            id = "ex_8",
            targetCode = "CC",
            topic = "Método Steinitz contra la pareja de alfiles",
            question = "Según el método de Steinitz, ¿cómo debe jugar el bando que se enfrenta a la pareja de alfiles?",
            fen = null,
            options = listOf(
                "Abrir todas las diagonales y columnas centrales.",
                "Fijar o cerrar el centro, evitar nuevas debilidades y crear puestos avanzados para sus caballos.",
                "Cambiar sus propios caballos por peones laterales.",
                "Mantener el rey en el centro."
            ),
            correctIndex = 1,
            explanation = "Los alfiles pierden eficacia en estructuras bloqueadas donde los caballos disponen de casillas fuertes inexpugnables."
        ),
        ExamQuestion(
            id = "ex_9",
            targetCode = "CC",
            topic = "Profilaxis",
            question = "¿Cuál es la pregunta clave del pensamiento profiláctico antes de ejecutar nuestro propio plan?",
            fen = null,
            options = listOf(
                "«¿Cuántos puntos de material tengo de más?»",
                "«¿Cuál es la mejor idea o ruptura de mi rival si le tocara jugar ahora?»",
                "«¿Puedo dar un jaque aunque pierda una pieza?»",
                "«¿Qué apertura jugué en la jugada 1?»"
            ),
            correctIndex = 1,
            explanation = "La profilaxis anticipa los planes y recursos tácticos del adversario para neutralizarlos antes de actuar."
        ),
        ExamQuestion(
            id = "ex_10",
            targetCode = "CI",
            topic = "Ventaja de espacio",
            question = "Cuando posees una clara ventaja de espacio en el medio juego, ¿qué política de cambios debes aplicar?",
            fen = null,
            options = listOf(
                "Cambiar todas las piezas menores posibles para simplificar.",
                "Evitar cambios innecesarios para que las piezas rivales sigan estorbándose en poco territorio.",
                "Entregar la dama por dos piezas menores automáticamente.",
                "Retroceder tus peones avanzados."
            ),
            correctIndex = 1,
            explanation = "Con más piezas en el tablero, el bando restringido sufre congestión y no logra maniobrar."
        ),
        ExamQuestion(
            id = "ex_11",
            targetCode = "CI",
            topic = "Ataques contra el enroque",
            question = "¿Cuándo suele fracasar un ataque lateral contra el enroque enemigo?",
            fen = null,
            options = listOf(
                "Cuando el centro está completamente cerrado y estable.",
                "Cuando el centro está abierto o inestable y el defensor puede contraatacar en el centro.",
                "Cuando el atacante tiene más piezas en el flanco de rey.",
                "Cuando faltan defensores como el caballo de f6."
            ),
            correctIndex = 1,
            explanation = "Principio clásico de Steinitz: un ataque de flanco se refuta mediante un contragolpe central si el centro no está asegurado."
        ),
        ExamQuestion(
            id = "ex_12",
            targetCode = "CI",
            topic = "Ventajas estáticas vs dinámicas",
            question = "¿Qué característica distingue a una ventaja dinámica de una ventaja estática?",
            fen = null,
            options = listOf(
                "La ventaja dinámica es permanente y crece con los cambios de piezas.",
                "La ventaja dinámica (iniciativa, desarrollo, actividad) es temporal y debe aprovecharse con rapidez antes de que el rival consolide.",
                "La ventaja estática solo existe en los primeros 5 movimientos.",
                "No existe diferencia práctica entre ambas."
            ),
            correctIndex = 1,
            explanation = "Si no se convierte una ventaja dinámica a tiempo, el rival completa su desarrollo y queda con la ventaja estática (ej. peón extra o mejor estructura)."
        ),
        ExamQuestion(
            id = "ex_13",
            targetCode = "RG",
            topic = "Transformación de ventajas",
            question = "¿Por qué un maestro cambia voluntariamente su pareja de alfiles o entrega su iniciativa en el medio juego?",
            fen = null,
            options = listOf(
                "Para transformar esa ventaja en otra más concreta o duradera (como dañar la estructura rival o pasar a un final ganado).",
                "Porque nunca conviene conservar la pareja de alfiles.",
                "Para reducir la duración de la partida a menos de 20 jugadas.",
                "Para perder tiempos deliberadamente."
            ),
            correctIndex = 0,
            explanation = "La transformación de ventajas consiste en ceder una superioridad cuando se puede convertir en una ventaja superior o decisiva."
        ),
        ExamQuestion(
            id = "ex_14",
            targetCode = "RG",
            topic = "Sacrificios posicionales",
            question = "¿Qué compensación justifica un sacrificio posicional de calidad (torre por alfil/caballo)?",
            fen = null,
            options = listOf(
                "Control duradero de casillas clave, daño estructural irremediable e inactividad de las torres rivales.",
                "La mera esperanza de que el rival cometa un error grave de reloj.",
                "Tener las torres desconectadas en la primera fila.",
                "Estar por debajo en desarrollo."
            ),
            correctIndex = 0,
            explanation = "Un sacrificio posicional de calidad exige que las torres rivales carezcan de columnas abiertas y nuestras piezas menores dominen puestos clave."
        ),
        ExamQuestion(
            id = "ex_15",
            targetCode = "RG",
            topic = "Finales de torres — Lucena y Philidor",
            question = "En la posición defensiva de Philidor (rey defensor delante del peón pasado enemigo), ¿en qué fila debe esperar la torre defensora antes de que el peón alcance la 6.ª fila?",
            fen = "4k3/8/4P3/4K3/8/8/8/4R2r b - - 0 1",
            options = listOf(
                "En la primera fila dando jaques de inmediato.",
                "En la tercera fila defensiva (sexta fila del tablero desde la perspectiva blanca) cortando al rey atacante.",
                "Delante de su propio rey en séptima fila.",
                "En la esquina a1/h8."
            ),
            correctIndex = 1,
            explanation = "La torre impide que el rey enemigo cruce la sexta fila; cuando el peón avanza a la sexta fila, la torre baja atrás para dar jaques infinitos."
        ),
        ExamQuestion(
            id = "ex_16",
            targetCode = "II",
            topic = "Protocolo de cálculo táctico",
            question = "Antes de jugar una táctica que parece ganadora, ¿cuál es el orden correcto de verificación?",
            fen = null,
            options = listOf(
                "Mover inmediatamente la pieza y calcular después.",
                "Identificar amenazas rivales, listar candidatas, calcular variantes completas con respuestas forzadas del rival y evaluar la posición final.",
                "Mirar solo el primer jaque disponible.",
                "Elegir la jugada más vistosa descartando las jugadas defensivas del rival."
            ),
            correctIndex = 1,
            explanation = "El cálculo riguroso exige verificar las respuestas forzadas (jaques, capturas, contraataques) del adversario antes de ejecutar."
        ),
        ExamQuestion(
            id = "ex_17",
            targetCode = "IC",
            topic = "Peones pasados ligados vs alejados",
            question = "¿Por qué un peón pasado alejado es especialmente peligroso en finales?",
            fen = null,
            options = listOf(
                "Porque atrae y distrae al rey enemigo lejos del sector donde se encuentran el resto de los peones.",
                "Porque vale automáticamente lo mismo que una dama.",
                "Porque nunca puede ser detenido por un caballo.",
                "Porque permite enrocar dos veces."
            ),
            correctIndex = 0,
            explanation = "El rey defensor debe desviarse para detener el peón alejado, permitiendo que el rey atacante capture los peones del otro flanco."
        ),
        ExamQuestion(
            id = "ex_18",
            targetCode = "CC",
            topic = "Maniobras de mejora",
            question = "En posiciones cerradas sin tácticas directas, ¿qué principio guía la elección del plan?",
            fen = null,
            options = listOf(
                "Entregar un peón sin compensación para acelerar.",
                "Localizar tu peor pieza y diseñar una maniobra de 2–3 jugadas hacia una casilla óptima.",
                "Mover peones del enroque al azar.",
                "Repetir jugadas desde la jugada 12."
            ),
            correctIndex = 1,
            explanation = "Mejorar la peor pieza suele revelar automáticamente el siguiente objetivo estratégico de la posición."
        ),
        ExamQuestion(
            id = "ex_19",
            targetCode = "CI",
            topic = "Defensa estratégica",
            question = "En una posición inferior pero defendible, ¿qué actitud suele ofrecer mayores posibilidades de salvación?",
            fen = null,
            options = listOf(
                "Defensa totalmente pasiva sin buscar cambios ni contrajuego.",
                "Defensa activa: buscar cambios de piezas atacantes, crear contrajuego o construir una fortaleza.",
                "Sacrificar la dama en busca de trucos sin fundamento.",
                "Abandonar en cuanto se pierde un peón."
            ),
            correctIndex = 1,
            explanation = "La defensa activa obliga al atacante a calcular y evita que mejore sus piezas gratuitamente."
        ),
        ExamQuestion(
            id = "ex_20",
            targetCode = "RG",
            topic = "Posición Lucena — Puente",
            question = "En la posición Lucena, ¿por qué se coloca la torre atacante en la 4.ª fila (por ejemplo Tc4)?",
            fen = "1K1k4/1P6/8/8/8/8/r7/2R5 w - - 0 1",
            options = listOf(
                "Para construir el 'puente' e interponer la torre frente a los jaques de la torre rival cuando salga el rey.",
                "Para ahogar al rey contrario.",
                "Para sacrificar la torre por el rey.",
                "Para retroceder el peón a sexta fila."
            ),
            correctIndex = 0,
            explanation = "Sin la torre en 4.ª fila para cubrir los jaques verticales, el rey atacante no puede abandonar la casilla de coronación."
        ),
        ExamQuestion(
            id = "ex_21",
            targetCode = "II",
            topic = "Táctica y cálculo — Mate de Legal",
            question = "En 1. e4 e5 2. Cf3 d6 3. Ac4 Ag4 4. Cc3 Cc6 5. Cxe5?, ¿por qué falla capturar con el caballo antes que 5. Axf7+?",
            fen = "r2qkbnr/ppp2ppp/2np4/4N3/2B1P1b1/2N5/PPPP1PPP/R1BQK2R w KQkq - 0 5",
            options = listOf(
                "Porque 5... Cxe5 gana una pieza limpia al no estar obligado el negro a tomar la dama en d1.",
                "Porque es ilegal mover dos veces el caballo.",
                "Porque el rey blanco queda en jaque.",
                "Porque el alfil de c4 está clavado."
            ),
            correctIndex = 0,
            explanation = "Siempre hay que comprobar las capturas intermedias del rival: 5... Cxe5 refuta 5. Cxe5."
        ),
        ExamQuestion(
            id = "ex_22",
            targetCode = "CC",
            topic = "Estudio de Lucena y oposición",
            question = "En un final de rey y peón contra rey, ¿cuándo permite la 'triangulación' ganar la oposición?",
            fen = null,
            options = listOf(
                "Cuando el rey fuerte puede ceder el turno moviéndose en triángulo entre tres casillas mientras el rey defensor solo dispone de dos casillas válidas.",
                "Cuando quedan dos damas en el tablero.",
                "Cuando el peón está todavía en su casilla inicial y no hay reyes cerca.",
                "Únicamente en finales de alfiles de distinto color."
            ),
            correctIndex = 0,
            explanation = "La triangulación permite perder un tiempo para alcanzar la misma posición con el turno en manos del rival (zugzwang)."
        )
    )

    /**
     * Generates a varied 10-question exam for a given Phase or Cycle.
     * Prioritizes questions matching the target code, then fills to 10 from randomized shuffled bank
     * so repeated attempts vary questions and prevent memorization.
     */
    fun generateExam(targetCode: String, seedOffset: Int = 0): List<ExamQuestion> {
        val matching = examQuestionBank.filter { it.targetCode.equals(targetCode, ignoreCase = true) }
        val others = examQuestionBank.filter { !it.targetCode.equals(targetCode, ignoreCase = true) }
        val rng = java.util.Random(System.currentTimeMillis() + seedOffset * 997L)
        val combined = (matching.shuffled(rng) + others.shuffled(rng)).distinctBy { it.id }
        return combined.take(10)
    }
}
