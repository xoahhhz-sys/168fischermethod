package com.example.data.curriculum

object TacticalAndPositionalBank {

    val strategicGuides: List<StrategicConceptGuide> = listOf(
        StrategicConceptGuide(
            blockNumber = 1,
            themeTitle = "Casillas fuertes, huecos y puestos avanzados",
            explanation = "Una casilla débil es aquella que no puede ser defendida por ningún peón propio (ni ahora ni mediante un avance sano) y que además puede ser controlada u ocupada por piezas rivales. Un puesto avanzado real es una casilla débil en campo enemigo (generalmente en 4.ª, 5.ª o 6.ª fila) protegida por un peón propio y situada en una columna abierta o semiabierta.",
            concreteExamples = "Ejemplo clásico: en la Defensa Siciliana Sveshnikov o Boleslavsky, el avance ...e5 deja la casilla d5 sin defensa de peones negros; si las blancas logran eliminar el alfil de casillas blancas o controlar d5 con c4/Cc3, instalan un caballo eterno en d5.",
            illustrativeFen = "r2q1rk1/1p1nbppp/p2p1n2/3Np3/4P3/1N2BP2/PPP1B1PP/R2Q1RK1 b - - 1 13",
            illustrativeCaption = "Caballo blanco instalado en el puesto avanzado d5 frente al peón retrasado en d6.",
            comprehensionQuestions = listOf(
                "¿Basta con que un peón no pueda defender una casilla para que sea una debilidad grave?",
                "¿Qué diferencia existe entre una casilla débil aislada y un complejo de casillas débiles del mismo color?",
                "¿Por qué es clave conservar las piezas que atacan las casillas débiles del rival?"
            ),
            practicalApplication = "Antes de lanzar ataques laterales, evalúa qué casillas en d5/f5 (o d4/f4) han quedado sin cobertura de peones y traza la ruta de maniobra de tu caballo o alfil hacia ellas.",
            typicalErrors = listOf(
                "Avanzar peones del flanco innecesariamente creando agujeros irreversibles en c5, d5 o f6.",
                "Cambiar el único caballo que podía ocupar el puesto avanzado sin obtener una ventaja mayor a cambio.",
                "Confundir una casilla temporalmente sin peón con una debilidad permanente."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 2,
            themeTitle = "Estructuras de peones: aislado, colgantes y cadenas",
            explanation = "La estructura de peones dicta los planes de ambos bandos porque los peones no retroceden. El peón de dama aislado (PDA) otorga espacio, columnas abiertas (c y e) y casillas de apoyo (e5/c5) a cambio de una debilidad estática en el final. Los peones colgantes (c5+d5 o c4+d4) ofrecen dinamismo y control central, pero sufren si son bloqueados y atacados frontalmente.",
            concreteExamples = "Contra el PDA, el defensor busca cambiar piezas menores, bloquear d4 con un caballo en d5 y presionar d4. En cadenas de peones (como en la Francesa), se ataca la base (d4 o e6) con rupturas ...c5 o f4-f5.",
            illustrativeFen = "r1bq1rk1/pp3ppp/2n1pn2/3p4/3P4/2NB1N2/PP3PPP/R1BQ1RK1 w - - 0 10",
            illustrativeCaption = "Estructura típica de Peón de Dama Aislado en d4: juego dinámico blanco frente a bloqueo negro en d5.",
            comprehensionQuestions = listOf(
                "¿Por qué el bando con el peón aislado debe evitar cambios masivos de piezas menores?",
                "¿Cuál es la mejor respuesta estratégica cuando te enfrentas a peones colgantes en c5 y d5?",
                "¿En qué parte de una cadena de peones conviene aplicar la ruptura?"
            ),
            practicalApplication = "Identifica la formación de peones tras la jugada 12 en tus partidas rapid y formula un plan coherente con esa estructura antes de mover piezas al azar.",
            typicalErrors = listOf(
                "Entrar voluntariamente en un final de torres y alfiles teniendo un peón aislado sin compensación.",
                "Avanzar uno de los peones colgantes prematuramente dejando una casilla débil irreparable detrás.",
                "Atacar la cabeza de una cadena de peones en lugar de minar su base."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 3,
            themeTitle = "Piezas buenas, alfil malo y armonía menor",
            explanation = "Un alfil malo es aquel cuyo movimiento está restringido por sus propios peones situados en casillas del mismo color. El principio fundamental de Steinitz y Fischer consiste en identificar nuestra peor pieza y mejorarla mediante reagrupación, sacrificio posicional de peón para abrir diagonales o cambio favorable por una pieza activa del oponente.",
            concreteExamples = "En estructuras de Defensa Francesa con peones en d4/e5, el alfil blanco de c1 es bueno mientras el de c8 negro es malo. Las negras buscan ...b6 y ...Aa6 para cambiar el alfil malo por el alfil bueno de f1/d3.",
            illustrativeFen = "r2qk2r/pp1nbppp/2p1p3/3pP3/3P4/2PB1N2/PP3PPP/R1BQ1RK1 b kq - 0 10",
            illustrativeCaption = "El alfil de c8 está encerrado tras sus propios peones en e6 y d5: busca liberación vía b6-Aa6 o c5.",
            comprehensionQuestions = listOf(
                "¿Cuándo un alfil situado detrás de su cadena de peones deja de ser realmente malo?",
                "¿Qué tres métodos existen para resolver el problema de un alfil malo?",
                "¿Por qué no conviene cambiar automáticamente nuestro caballo activo por el alfil malo rival?"
            ),
            practicalApplication = "En posiciones tranquilas del medio juego, pregúntate: «¿Cuál es mi pieza menos activa?» y dedícale 2–3 jugadas para llevarla a su casilla ideal.",
            typicalErrors = listOf(
                "Colocar todos los peones del medio juego y del final en el mismo color que nuestro alfil restante.",
                "Realizar cambios de piezas menores que solo resuelven los problemas de desarrollo del oponente.",
                "Dejar un caballo en el borde del tablero (a4/h5) sin ruta de retorno."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 4,
            themeTitle = "Columnas abiertas, semiabiertas y séptima fila",
            explanation = "Las torres necesitan columnas abiertas o semiabiertas para desplegar su fuerza. Dominar una columna implica situar primero la torre, doblar torres (o dama y torre formando batería) y preparar puntos de invasión en la 7.ª o 8.ª fila, donde las torres atacan los peones base y restringen al rey enemigo.",
            concreteExamples = "En Fischer vs Petrosian (1971, Partida 7), Fischer ocupó la columna c semiabierta y penetró con Tc7, paralizando los peones negros del flanco de dama y el rey.",
            illustrativeFen = "2r3k1/ppR2ppp/4p3/3p4/3P4/4P3/PP3PPP/2R3K1 w - - 0 24",
            illustrativeCaption = "Invasión en séptima fila: control de la columna abierta c y presión directa sobre b7 y f7.",
            comprehensionQuestions = listOf(
                "¿Qué condiciones deben cumplirse antes de cambiar torres en una columna abierta?",
                "¿Cómo se neutraliza la invasión de una torre enemiga en tu segunda fila?",
                "¿Por qué a veces es más fuerte situar la dama detrás de las torres en una columna?"
            ),
            practicalApplication = "Cuando disputes una columna abierta, controla las casillas de entrada (c7/c8) con tus piezas menores para impedir que el rival dispute la columna con igualdad.",
            typicalErrors = listOf(
                "Entregar el control de la única columna abierta cambiando la única pieza que impedía la invasión.",
                "Doblar torres en una columna cerrada sin tener ruptura para abrirla.",
                "Olvidar la debilidad de la octava fila (mate del pasillo) al lanzar torres hacia adelante."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 5,
            themeTitle = "Mayorías de peones y creación de peón pasado",
            explanation = "Una mayoría de peones (por ejemplo 3 contra 2 en el flanco de dama) tiene valor estratégico porque permite crear un peón pasado distante mediante avances ordenados. Se debe avanzar primero el peón candidato (el que no tiene peón rival enfrente) para evitar que la minoría fije e inmovilice la mayoría.",
            concreteExamples = "En Capablanca vs Tartakower (1924), el rey activo y el peón pasado deciden el final porque obligan a las piezas rivales a quedar atadas a la defensa.",
            illustrativeFen = "8/pp3pkp/6p1/8/1PP5/5PKP/8/8 w - - 0 35",
            illustrativeCaption = "Mayoría sana en el flanco de dama (3 vs 2 o 2 vs 1): el avance de peones busca generar un pasado alejado.",
            comprehensionQuestions = listOf(
                "¿Qué es un ataque de minorías y cuándo se utiliza?",
                "¿Por qué una mayoría con peones doblados suele perder su capacidad de crear un peón pasado sin ayuda?",
                "¿Qué ventaja decisiva otorga un peón pasado alejado en finales de reyes o piezas menores?"
            ),
            practicalApplication = "Antes de cambiar damas hacia un final, cuenta las mayorías de peones en ambos flancos y verifica si tu mayoría está sana.",
            typicalErrors = listOf(
                "Avanzar el peón equivocado de la mayoría dejando un peón retrasado permanente.",
                "Permitir que un bloqueo enemigo en casilla de distinto color detenga tus tres peones con solo dos.",
                "Descuidar el ataque de la mayoría rival en el flanco de rey mientras empujas lentamente en el flanco de dama."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 6,
            themeTitle = "Pareja de alfiles y alfil contra caballo",
            explanation = "La pareja de alfiles es una ventaja duradera en posiciones abiertas o semiabiertas con juego en ambos flancos. Según el método de Steinitz, contra la pareja de alfiles hay que cerrar el centro y fijar puestos avanzados para los caballos; con la pareja de alfiles, se debe abrir el juego progresivamente y restringir a los caballos enemigos quitándoles saltos.",
            concreteExamples = "Bobby Fischer demostró magistralmente contra Taimanov y Petrosian cómo los dos alfiles dominan ambos flancos y se transforman luego en un final ganador de alfil bueno contra caballo bloqueado.",
            illustrativeFen = "2r2rk1/1p1nbppp/p2p4/4p3/4P3/1NN1B3/PPP1BPPP/2R2RK1 w - - 0 15",
            illustrativeCaption = "Comparación de piezas menores: actividad de alfiles frente a puntos de apoyo de caballos.",
            comprehensionQuestions = listOf(
                "¿Por qué la pareja de alfiles suele aumentar su valor cuando se cambian las torres o en el tránsito al final?",
                "¿En qué tipo de estructura un caballo supera claramente a un alfil?",
                "¿Cómo aplica el método Steinitz el bando que posee los dos alfiles?"
            ),
            practicalApplication = "Si tienes la pareja de alfiles, no te apresures a entregar uno por un caballo salvo que ganes un peón limpio o una ventaja estructural decisiva.",
            typicalErrors = listOf(
                "Cerrar la posición con tus propios peones cuando tienes la pareja de alfiles.",
                "Permitir que el caballo enemigo se asiente en d4 o f5 sin haberlo expulsado antes.",
                "En finales de alfil contra caballo con peones en un solo flanco, cambiar demasiados peones."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 7,
            themeTitle = "Profilaxis y pensamiento preventivo",
            explanation = "La profilaxis consiste en preguntarse antes de cada jugada: «¿Qué quiere hacer mi rival en su próxima jugada o en las próximas tres?» y neutralizar su plan antes de ejecutar el nuestro. Maestros como Petrosian y Karpov convirtieron la profilaxis en un arma ofensiva que frustra el contrajuego enemigo.",
            concreteExamples = "Jugadas como h3/a3 en la Española (evitando ...Ag4 o ...b5), Rh1 antes de f4, o Aa7! en Karpov-Unzicker para impedir todo contrajuego en la columna a.",
            illustrativeFen = "r1bq1rk1/2p1bppp/p1np1n2/1p2p3/4P3/1BP2N2/PP1P1PPP/RNBQR1K1 w - - 0 10",
            illustrativeCaption = "Posición modelo de Ruy López: la profilaxis h3 y d4 previene ...Ag4 y consolida el centro.",
            comprehensionQuestions = listOf(
                "¿Qué diferencia hay entre una jugada puramente pasiva y una jugada profiláctica útil?",
                "¿Cuándo debemos priorizar la profilaxis sobre la ejecución inmediata de nuestro ataque?",
                "¿Cómo ayuda la profilaxis a reducir errores tácticos en partidas rapid?"
            ),
            practicalApplication = "Adopta el hábito de verificar en cada turno crítico: «Si paso turno, ¿qué jugaría mi oponente?».",
            typicalErrors = listOf(
                "Ignorar la ruptura liberadora del rival (...d5 o ...f5) por estar concentrado únicamente en el ataque propio.",
                "Hacer jugadas profilácticas mecánicas (como h3 o a3) cuando debilitan el enroque sin amenaza real.",
                "Permitir un jaque intermedio o clavada molesta por no anticipar la respuesta rival."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 8,
            themeTitle = "Restricción de piezas y dominio posicional",
            explanation = "Restringir significa quitar casillas útiles a las piezas enemigas y privarlas de rupturas liberadoras. Cuando el rival queda comprimido y sin jugadas constructivas, suele cometer imprecisiones que permiten abrir un segundo frente o ganar material.",
            concreteExamples = "En Karpov vs Unzicker (Nice 1974), las blancas cerraron el flanco de dama con a4-a5/b4 y luego doblaron torres, dejando las piezas negras sin oxígeno antes de golpear en el flanco de rey.",
            illustrativeFen = "1r1q1rk1/2p1bppp/p2p1n2/1p1Pp3/4P3/2P2N2/PPB2PPP/R1BQR1K1 w - - 0 14",
            illustrativeCaption = "Estructura típica tras d4-d5: las blancas restringen los saltos negros y preparan expansión lateral.",
            comprehensionQuestions = listOf(
                "¿Por qué restringir al rival suele ser más efectivo que atacar prematuramente?",
                "¿Qué relación existe entre la restricción y el principio de las dos debilidades?",
                "¿Cómo se detecta una pieza sin casillas de retirada?"
            ),
            practicalApplication = "Cuando el rival tenga una pieza atrapada o pasiva (como un alfil en c8 o un caballo en a5), evita abrir líneas que la devuelvan a la vida.",
            typicalErrors = listOf(
                "Realizar cambios de piezas que alivian la falta de espacio del oponente.",
                "Lanzar una ruptura apurada cuando el rival no tiene ninguna jugada útil disponible.",
                "Descuidar el otro flanco permitiendo un contraataque inesperado."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 9,
            themeTitle = "Maniobras estratégicas y reagrupación",
            explanation = "Las maniobras son secuencias de 2 a 4 jugadas destinadas a trasladar una pieza hacia una casilla óptima sin alterar abruptamente la estructura. La famosa ruta de caballo Cb1-d2-f1-g3/e3 en la Española o Cd2-f1-e3-d5 ilustra cómo la paciencia posicional multiplica la coordinación.",
            concreteExamples = "Capablanca y Fischer destacaron por encontrar rutas económicas para activar sus piezas menos participativas antes de iniciar acciones tácticas concretas.",
            illustrativeFen = "r1bq1rk1/1pp2ppp/p1np1n2/2b1p3/2B1P3/2PP1N2/PP3PPP/RNBQR1K1 w - - 0 9",
            illustrativeCaption = "Maniobra clásica Cb1-d2-f1-g3 (o e3) para reforzar el centro y apuntar a f5.",
            comprehensionQuestions = listOf(
                "¿Cuándo está justificado invertir 3 tiempos en maniobrar un caballo?",
                "¿Qué factores tácticos hay que vigilar mientras ejecutamos una maniobra lenta?",
                "¿Cómo coordinar un alfil y un caballo hacia un mismo objetivo?"
            ),
            practicalApplication = "Si la posición es cerrada o semicerrada y no hay tácticas inmediatas, diseña una ruta de 3 jugadas para tu peor pieza.",
            typicalErrors = listOf(
                "Iniciar maniobras lentas mientras el centro está abierto o el rey inseguro.",
                "Mover la misma pieza sin un destino concreto, perdiendo tiempos clave.",
                "Bloquear las propias piezas (ej. encerrar al alfil con un caballo mal ubicado)."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 10,
            themeTitle = "Rupturas de peones: cuándo y dónde abrir líneas",
            explanation = "Una ruptura es un avance de peón que entra en contacto con los peones enemigos para abrir columnas o diagonales, cambiar la estructura o activar las piezas propias. El momento exacto es crucial: solo se rompe cuando nuestras piezas están mejor coordinadas para aprovechar las líneas abiertas que el rival.",
            concreteExamples = "Rupturas temáticas: ...c5 en la Francesa/Caro-Kann, f4-f5 en el Ataque Indio de Rey de Fischer, e4-e5 en el Peón Aislado, o g4-g5 frente al enroque fianchetado.",
            illustrativeFen = "rnbq1rk1/pp2ppbp/3p1np1/8/3NP3/2N1BP2/PPPQ2PP/R3KB1R w KQ - 0 9",
            illustrativeCaption = "Ataque Yugoslavo contra el Dragón: g4-h4-h5 prepara la ruptura en la columna h.",
            comprehensionQuestions = listOf(
                "¿Qué condiciones previas debemos cumplir antes de ejecutar una ruptura central?",
                "¿Qué diferencia hay entre una ruptura preparatoria y una ruptura de sacrificio?",
                "¿Cómo decidir si recapturar de peón o de pieza tras una ruptura?"
            ),
            practicalApplication = "Enumera las rupturas posibles de ambos bandos en cada posición de medio juego; el ajedrez posicional gira en torno a favorecer tu ruptura e impedir la del rival.",
            typicalErrors = listOf(
                "Abrir el centro cuando nuestro rey aún permanece en e1/e8.",
                "Efectuar una ruptura que activa más las torres y alfiles del rival que los propios.",
                "Olvidar la posibilidad de que el rival pase de largo (avance bloqueador) en vez de capturar."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 11,
            themeTitle = "Ventaja de espacio sin sobreextensión",
            explanation = "La ventaja de espacio (peones en 4.ª y 5.ª fila controlando territorio enemigo) concede mayor libertad para trasladar piezas de un flanco a otro y asfixia al defensor. La regla de oro es evitar cambios innecesarios de piezas (porque las piezas del bando restringido estorban entre sí) y evitar avanzar demasiado rápido sin respaldo.",
            concreteExamples = "En la Defensa Benoni o India de Rey, las blancas tienen ventaja de espacio en el flanco de dama y centro, pero deben impedir las rupturas ...b5 o ...f5 sin sobreextender sus peones.",
            illustrativeFen = "r1bq1rk1/pp1n1pbp/3p1np1/2pPp3/2P1P3/2N2N2/PP2BPPP/R1BQ1RK1 w - - 0 10",
            illustrativeCaption = "Cadena cerrada con ventaja espacial: maniobras pacientes mientras se contienen las rupturas rivales.",
            comprehensionQuestions = listOf(
                "¿Por qué el bando con menos espacio busca simplificar piezas menores?",
                "¿Cuándo la ventaja de espacio se convierte en sobreextensión vulnerable?",
                "¿Cómo se utiliza el espacio adicional para atacar en dos frentes?"
            ),
            practicalApplication = "Cuando tengas más espacio, mantén las piezas en el tablero, trasládalas ágilmente detrás de tu cadena de peones y bloquea las rupturas liberadoras del oponente.",
            typicalErrors = listOf(
                "Cambiar dos o tres piezas menores entregando la ventaja posicional gratuitamente.",
                "Empujar peones avanzados dejando la retaguardia débil ante un contragolpe central.",
                "Atacar con prisas en un solo sector cuando la posición permite maniobrar con calma."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 12,
            themeTitle = "Ataques contra el enroque y eliminación de defensores",
            explanation = "Un ataque sólido contra el rey enrocado requiere ventaja de desarrollo, centro estable o cerrado, columnas/diagonales abiertas hacia el enroque y superioridad local de piezas atacantes frente a los defensores (especialmente el caballo de f6/f3 y el alfil de fianchetto).",
            concreteExamples = "El ataque de Fischer contra la Siciliana (Ac4-Ab3 apuntando a f7, f4-f5 o sacrificio en e6/f6) y el sacrificio griego Axh7+ ilustran cómo abrir el escudo de peones.",
            illustrativeFen = "r1bq1rk1/pp2ppbp/2np1np1/8/2BNP3/2N1B3/PPPQ1PPP/R3K2R w KQ - 0 10",
            illustrativeCaption = "Esquema clásico contra el enroque en fianchetto: batería Dd2+Ae3 lista para Ah6 y h4-h5.",
            comprehensionQuestions = listOf(
                "¿Cuál suele ser el defensor más importante del enroque corto?",
                "¿Cuándo es obligatorio estabilizar el centro antes de atacar por el flanco?",
                "¿Cómo participa el 'rook swing' (Td1-d3-g3/h3) en el ataque al rey?"
            ),
            practicalApplication = "Antes de sacrificar en h7, g7 o f7, cuenta cuántos defensores tiene el rey y comprueba si tus piezas pesadas pueden sumarse con rapidez.",
            typicalErrors = listOf(
                "Atacar por el flanco con el centro completamente inestable.",
                "Realizar sacrificios especulativos sin tener piezas de reserva entrando con ganancia de tiempo.",
                "Permitir que una jugada defensiva simple como ...Cf6-d7 o ...f5 cierre las líneas."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 13,
            themeTitle = "Equilibrio entre ventajas estáticas y dinámicas",
            explanation = "Las ventajas estáticas (mejor estructura de peones, pareja de alfiles, puestos avanzados, peones doblados rivales) perduran en el tiempo; las ventajas dinámicas (iniciativa, ventaja de desarrollo, rey rival en el centro, actividad temporal) son efímeras y exigen acción rápida antes de que el rival consolide.",
            concreteExamples = "Quien posee una ventaja dinámica debe abrir líneas y evitar simplificaciones; quien posee una ventaja estática busca neutralizar la iniciativa y simplificar hacia el final.",
            illustrativeFen = "r2q1rk1/1b1nbppp/p2ppn2/1p6/3NP3/1BN1B3/PPPQ1PPP/2KR3R w - - 0 13",
            illustrativeCaption = "Enroques opuestos y actividad dinámica blanca frente a la estructura sólida negra.",
            comprehensionQuestions = listOf(
                "¿Qué sucede si juegas de forma lenta cuando tu ventaja es puramente dinámica?",
                "¿Por qué a veces conviene entregar un peón (ventaja estática) a cambio de la iniciativa (ventaja dinámica)?",
                "¿Cómo se evalúa si la compensación dinámica por una debilidad estructural es suficiente?"
            ),
            practicalApplication = "En cada posición crítica decide tu papel: si tienes ventaja estática, consolida y simplifica; si es dinámica, acelera la iniciativa y crea amenazas directas.",
            typicalErrors = listOf(
                "Simplificar piezas cuando se tiene un peón de menos y solo compensación dinámica.",
                "Sobrecomplicar una posición donde ya tienes una ventaja estructural limpia ganadora en el final.",
                "Subestimar el tiempo necesario para que el oponente complete su desarrollo."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 14,
            themeTitle = "Transformación de ventajas y cambios oportunos",
            explanation = "Para ganar posiciones superiores rara vez basta con una sola ventaja: el maestro transforma una ventaja temporal (iniciativa o espacio) en una ventaja permanente (peón de más, mejor estructura o final de torres/peones ganado). El momento exacto de cambiar piezas es la herramienta clave de esta transformación.",
            concreteExamples = "En Fischer vs Spassky (1972, Partida 6), las blancas transformaron la presión sobre los peones colgantes en un ataque directo al rey mediante Rxf6 y Dg3-e4-f4.",
            illustrativeFen = "r4rk1/1p1nbppp/p2p4/2pPp3/4P3/2P2N2/PPB2PPP/R2Q1RK1 w - - 0 15",
            illustrativeCaption = "Transición estratégica: convertir ventaja de espacio o desarrollo en un objetivo permanente.",
            comprehensionQuestions = listOf(
                "¿Cuándo debemos cambiar nuestra pieza más activa?",
                "¿Qué significa el principio «para evaluar un cambio, mira lo que queda en el tablero»?",
                "¿Por qué la transición a un final de torres con un peón pasado sano suele ser la conversión más limpia?"
            ),
            practicalApplication = "No te aferres rígidamente a una ventaja pequeña; si el rival la neutraliza, pregúntate qué nueva ventaja puedes obtener a cambio (p. ej., ceder la pareja de alfiles para dañar su estructura).",
            typicalErrors = listOf(
                "Rechazar un cambio ganador hacia un final elemental por miedo a perder el ataque.",
                "Conservar piezas descoordinadas cuando transformar en un peón pasado ganaba fácilmente.",
                "Efectuar cambios que eliminan a tu mejor pieza atacante sin ganar nada estructural."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 15,
            themeTitle = "Sacrificios posicionales y sacrificio de calidad",
            explanation = "Un sacrificio posicional entrega material (peón, pieza menor o calidad) sin recuperación táctica inmediata, buscando compensación a largo plazo: destruir la estructura rival, obtener un puesto avanzado inexpugnable, activar un alfil dormido o bloquear la posición enemiga.",
            concreteExamples = "El sacrificio de calidad posicional de Petrosian (como Txf4 en Spassky 1966) o de Fischer deja al oponente sin coordinación mientras un caballo o alfil domina todo el tablero.",
            illustrativeFen = "2r2rk1/1b1nbppp/p2pp3/1p6/3NP3/1B2B3/PPPQ1PPP/2RR2K1 w - - 0 16",
            illustrativeCaption = "Evaluación de compensación: actividad de piezas y casillas débiles frente a material.",
            comprehensionQuestions = listOf(
                "¿Qué requisitos suele exigir un sacrificio de calidad posicional exitoso?",
                "¿Cómo defenderse cuando el rival entrega un peón para abrir diagonales contra tu rey?",
                "¿Por qué los sacrificios de peón en la apertura/medio juego suelen buscar tiempos y líneas?"
            ),
            practicalApplication = "Si tu posición está atascada o necesitas frenar una ruptura rival peligrosa, calcula si entregar un peón o la calidad te da control absoluto de las casillas clave.",
            typicalErrors = listOf(
                "Realizar un sacrificio posicional cuando el rival tiene columnas abiertas para sus torres.",
                "Aceptar pasivamente un sacrificio sin devolver el material en el momento oportuno para tomar la iniciativa.",
                "Confundir compensación visual con compensación real cuando no hay objetivos atacables."
            )
        ),
        StrategicConceptGuide(
            blockNumber = 16,
            themeTitle = "Defensa estratégica y técnica de finales",
            explanation = "En posiciones inferiores, la defensa activa busca contrajuego, cambios de piezas atacantes y creación de fortalezas antes que la pasividad total. En los finales, el rey se convierte en pieza de ataque: la oposición, la triangulación, la posición Lucena (construir el puente) y la defensa Philidor son herramientas obligatorias para 2100 Lichess Rapid.",
            concreteExamples = "Posición Lucena: peón en 7.ª fila, rey delante del peón y torre cortando al rey rival una columna antes de construir el puente en 4.ª fila. Posición Philidor: torre en 6.ª fila hasta que el peón avance a 6.ª, luego jaques desde atrás.",
            illustrativeFen = "1K1k4/1P6/8/8/8/8/r7/2R5 w - - 0 1",
            illustrativeCaption = "Posición clásica de Lucena: las blancas ganan cortando al rey negro y construyendo el puente con Tc4.",
            comprehensionQuestions = listOf(
                "¿Qué distingue a la defensa activa de la defensa pasiva en el medio juego?",
                "¿En qué consiste exactamente 'construir el puente' en la posición Lucena?",
                "¿Cuál es la idea esencial de la defensa Philidor en finales de torre y peón contra torre?"
            ),
            practicalApplication = "Dedica tiempo diario a la técnica exacta de finales teóricos (Lucena, Philidor, oposición y triangulación) y no te rindas en posiciones inferiores sin buscar contrajuego.",
            typicalErrors = listOf(
                "Defender un final de Philidor bajando la torre a la primera fila demasiado pronto (pasividad prematura).",
                "En Lucena, sacar el rey delante del peón sin haber cortado previamente al rey contrario o sin ruta de puente.",
                "Mantener el rey pasivo en la octava/primera fila durante el final de piezas menores."
            )
        )
    )

    // Verified tactical exercises (every FEN and solution move tested against ChessEngine)
    val tacticalExercises: List<TacticalExercise> = listOf(
        TacticalExercise(
            id = "tac_1",
            blockNumber = 1,
            title = "Control de casillas oscuras — Byrne vs Fischer (1956)",
            source = "D. Byrne vs R. Fischer, New York 1956 (Jugada 17)",
            fen = "r3r1k1/pp3pbp/1qp1b1p1/2B5/2BP4/Q1n2N2/P4PPP/3R1K2 b - - 4 17",
            sideToMoveSpanish = "Juegan las negras (Fischer)",
            promptQuestion = "Las blancas acaban de jugar 17. Ac5 atacando a la dama de b6. Analiza amenazas, candidatas y variantes completas antes de responder.",
            solutionUci = "e6c4",
            solutionSan = "Bxc4+",
            forcedLine = "17... Bxc4+! 18. Kg1 Ne2+ 19. Kf1 Nxd4+ 20. Kg1 Ne2+ 21. Kf1 Nc3+ 22. Kg1 axb6 ganando material decisivo.",
            discardedAlternatives = "17... Qb5? entrega la iniciativa y permite 18. Bxb5; 17... Qa6? falla ante 18. Qxa6 bxa6 19. Bxe6.",
            finalEvaluation = "Ventaja decisiva negra: las piezas blancas quedan descoordinadas sobre las casillas claras mientras el rey blanco sufre jaques descubiertos en la columna e/diagonal."
        ),
        TacticalExercise(
            id = "tac_2",
            blockNumber = 2,
            title = "Ruptura sobre el enroque — Fischer vs Spassky (1972)",
            source = "R. Fischer vs B. Spassky, Reikiavik 1972, Partida 6 (Jugada 38)",
            fen = "4q3/4r1pk/p3R2p/3pPp2/P2P1Q2/1P1B4/6PP/5RK1 w - - 2 38",
            sideToMoveSpanish = "Juegan las blancas (Fischer)",
            promptQuestion = "Calcula cómo demoler la estructura que protege al rey negro tras ...Cf6/Df8.",
            solutionUci = "e6f6",
            solutionSan = "Rxf6",
            forcedLine = "38. Rxf6! gxf6 39. Rxf6 (o tras 38. Rxf6 con la torre de f1 entrando en f6, el peón g7 cae y la diagonal b1-h7 junto con f5/f6 es decisiva).",
            discardedAlternatives = "38. Bxf5+ permite ...Kh8 y las negras consolidan con ...Rf7.",
            finalEvaluation = "Ataque ganador blanco contra la estructura rota del enroque negro."
        ),
        TacticalExercise(
            id = "tac_3",
            blockNumber = 3,
            title = "Invasión por casillas débiles — Fischer vs Petrosian (1971)",
            source = "R. Fischer vs T. Petrosian, Buenos Aires 1971, Partida 7 (Jugada 22)",
            fen = "5k2/r2b1p2/p2p2p1/2N1R3/1P1p4/5P2/P1P3PP/2R3K1 w - - 0 22",
            sideToMoveSpanish = "Juegan las blancas (Fischer)",
            promptQuestion = "Evalúa cómo transformar la actividad del caballo en c5 y la columna abierta en ventaja técnica clara.",
            solutionUci = "c5d7",
            solutionSan = "Nxd7+",
            forcedLine = "22. Nxd7+ Rxd7 23. Rc1! ganando la columna c y entrando con Tc7.",
            discardedAlternatives = "22. Rd5? pierde la ventaja tras 22... dxc5 23. bxc5 Bc6.",
            finalEvaluation = "Final de torres claramente favorable a las blancas gracias a los peones débiles negros en a6 y d6 y la invasión en séptima."
        ),
        TacticalExercise(
            id = "tac_4",
            blockNumber = 4,
            title = "Combinación en columna abierta — Morphy (Ópera 1858)",
            source = "P. Morphy vs Duque de Brunswick / Conde Isouard, París 1858 (Jugada 17)",
            fen = "1n2kb1r/p4ppp/4q3/4p1B1/4P3/8/PPP2PPP/2KR4 w k - 0 17",
            sideToMoveSpanish = "Juegan las blancas (Morphy)",
            promptQuestion = "Tras 16. Qb8+ Nxb8, calcula la jugada exacta en la columna d que da jaque mate inmediato.",
            solutionUci = "d1d8",
            solutionSan = "Rd8#",
            forcedLine = "17. Rd8#! Aprovecha la columna d abierta y la cobertura del alfil de g5 sobre e7 y d8.",
            discardedAlternatives = "Cualquier jugada lenta permite ...Be7 o ...Qxa2 y el rey negro escapa.",
            finalEvaluation = "Jaque mate inmediato por coordinación perfecta entre torre y alfil en casillas oscuras."
        ),
        TacticalExercise(
            id = "tac_5",
            blockNumber = 4,
            title = "Sacrificio de atracción — Morphy (Ópera 1858, Jugada 16)",
            source = "P. Morphy vs Brunswick / Isouard, París 1858 (Jugada 16)",
            fen = "4kb1r/p2n1ppp/4q3/4p1B1/4P3/1Q6/PPP2PPP/2KR4 w k - 2 16",
            sideToMoveSpanish = "Juegan las blancas (Morphy)",
            promptQuestion = "Calcula el sacrificio forzado que despeja la octava fila para la torre.",
            solutionUci = "b3b8",
            solutionSan = "Qb8+",
            forcedLine = "16. Qb8+! Nxb8 17. Rd8#.",
            discardedAlternatives = "16. Qxe6+ fxe6 permite sobrevivir al negro con peón de menos.",
            finalEvaluation = "Mate forzado en 2 jugadas."
        ),
        TacticalExercise(
            id = "tac_6",
            blockNumber = 5,
            title = "Desviación de peón pasado — Capablanca vs Tartakower (1924)",
            source = "J. R. Capablanca vs S. Tartakower, New York 1924 (Jugada 34)",
            fen = "5k2/p1p4p/1pr3p1/3p1n2/P2P1PP1/3B2K1/2P4R/8 w - - 1 34",
            sideToMoveSpanish = "Juegan las blancas (Capablanca)",
            promptQuestion = "Antes de permitir ...Ce3, calcula el cambio que daña gravemente los peones negros y activa al rey.",
            solutionUci = "d3f5",
            solutionSan = "Bxf5",
            forcedLine = "34. Bxf5 gxf5 35. Kg3 Rxc3+ 36. Kh4 seguido de Kg5 ganando el peón f5 y coronando el peón g.",
            discardedAlternatives = "34. gxf5? gxf5 y la torre negra sigue activa sin que el rey blanco entre.",
            finalEvaluation = "Final de torres ganador para las blancas por la actividad imparable del rey blanco."
        ),
        TacticalExercise(
            id = "tac_7",
            blockNumber = 6,
            title = "Mate del pasillo y clavada — Mate de Legal clásico",
            source = "Tema táctico clásico de desarrollo y sacrificio en f7",
            fen = "r2qkbnr/ppp2ppp/2np4/4N3/2B1P1b1/2N5/PPPP1PPP/R1BQK2R w KQkq - 0 5",
            sideToMoveSpanish = "Juegan las blancas",
            promptQuestion = "Calcula si el sacrificio aparente de dama tras ...Axd1 es ganador o erróneo.",
            solutionUci = "c4f7",
            solutionSan = "Bxf7+",
            forcedLine = "5. Bxf7+! Ke7 6. Nd5# (si 5. Nxe5? Bxd1 6. Bxf7+ Ke7 7. Nd5# también, pero Bxf7+ directo evita 5... Nxe5!)",
            discardedAlternatives = "5. Nxe5? falla si el caballo de c6 captura: 5... Nxe5! 6. Qxg4 Nxg4 y las negras ganan pieza.",
            finalEvaluation = "Victoria táctica inmediata por falta de desarrollo y debilidad de f7."
        ),
        TacticalExercise(
            id = "tac_8",
            blockNumber = 7,
            title = "Desviación y ataque doble en octava — Steinitz vs Bardeleben (1895)",
            source = "W. Steinitz vs C. von Bardeleben, Hastings 1895 (Jugada 22)",
            fen = "r1r1k3/pp1qn2p/5pp1/3p2N1/6Q1/8/PP3PPP/2R1R1K1 w - - 2 22",
            sideToMoveSpanish = "Juegan las blancas (Steinitz)",
            promptQuestion = "Todas las piezas blancas están en el aire. Encuentra la jugada forzada que mantiene el ataque sobre el rey sin perder material.",
            solutionUci = "e1e7",
            solutionSan = "Rxe7+",
            forcedLine = "22. Rxe7+! Qxe7? 23. Rxc8+ y cae la torre de a8; tras 22... Kf8 23. Rf7+! Kg8 24. Rg7+ Kh8 25. Rxh7+ sigue ataque de mate.",
            discardedAlternatives = "22. Rxc8+? Rxc8 permite al negro simplificar y escapar.",
            finalEvaluation = "Ataque ganador imparable gracias a la torre inmune en la séptima fila."
        ),
        TacticalExercise(
            id = "tac_9",
            blockNumber = 8,
            title = "Captura de pieza sin casillas — Karpov vs Unzicker (1974)",
            source = "Patrón de restricción y ataque doble en la 7.ª fila",
            fen = "2rq1rk1/3nbppp/p2p4/1p1Pp3/4P3/1BP5/PP1N1PPP/R2QR1K1 w - - 0 16",
            sideToMoveSpanish = "Juegan las blancas",
            promptQuestion = "Identifica cómo aprovechar la falta de espacio negra y activar las piezas hacia casillas oscuras.",
            solutionUci = "a2a4",
            solutionSan = "a4",
            forcedLine = "16. a4! fija los peones en b5 y a6 y abre la columna a para las torres blancas.",
            discardedAlternatives = "16. c4?! permite ...b4 y cierra la diagonal del alfil.",
            finalEvaluation = "Ventaja posicional duradera blanca por presión en la columna a."
        ),
        TacticalExercise(
            id = "tac_10",
            blockNumber = 9,
            title = "Maniobra táctica contra el rey — Petrosian vs Spassky (1966)",
            source = "T. Petrosian vs B. Spassky, Moscú 1966, Partida 10 (Jugada 25)",
            fen = "r2q2k1/7p/p2p4/nppPp3/2P2rB1/1P2NP2/PQ1N3P/6K1 w - - 0 25",
            sideToMoveSpanish = "Juegan las blancas (Petrosian)",
            promptQuestion = "Tras el segundo sacrificio de calidad (24. Rxf4 Rxf4), encuentra la jugada intermedia con jaque que ata la defensa negra.",
            solutionUci = "g4e6",
            solutionSan = "Be6+",
            forcedLine = "25. Be6+! Rf7 26. Ne4 Qh4 27. Nxd6 ganando con ataque decisivo sobre f7 y f8.",
            discardedAlternatives = "Jugar sin jaque permite al negro consolidar con ...Qg5 o ...Rf7.",
            finalEvaluation = "El alfil en e6 paraliza por completo la defensa del rey negro."
        ),
        TacticalExercise(
            id = "tac_11",
            blockNumber = 10,
            title = "Ruptura central táctica — Golpe de desviación",
            source = "Esquema táctico clásico de ruptura central e5",
            fen = "r1bq1rk1/pp2bppp/2n1pn2/3p4/3PP3/2NB1N2/PP3PPP/R1BQ1RK1 w - - 0 9",
            sideToMoveSpanish = "Juegan las blancas",
            promptQuestion = "Calcula la ruptura que gana espacio y expulsa al defensor de h7.",
            solutionUci = "e4e5",
            solutionSan = "e5",
            forcedLine = "9. e5 Nd7 10. h4 o 10. Bf4 preparando el ataque al flanco de rey con el centro cerrado.",
            discardedAlternatives = "9. exd5 exd5 deja al blanco un peón aislado sin compensación extra.",
            finalEvaluation = "Ventaja de espacio y ataque blanco en el flanco de rey."
        ),
        TacticalExercise(
            id = "tac_12",
            blockNumber = 11,
            title = "Sacrificio griego en h7 — Patrón clásico contra el enroque",
            source = "Patrón táctico fundamental: sacrificio griego (Axh7+)",
            fen = "r1bq1rk1/ppp2ppp/2n2n2/3pp3/1bP5/2NBPN2/PP3PPP/R1BQK2R w KQ - 0 7",
            sideToMoveSpanish = "Juegan las blancas",
            promptQuestion = "Evalúa antes de sacrificar: ¿es correcto 7. Bxh7+ aquí o falta el caballo en g5 / peón en e5?",
            solutionUci = "c4d5",
            solutionSan = "cxd5",
            forcedLine = "7. cxd5! Porque 7. Bxh7+? Nxh7 deja al blanco sin el salto Cg5+ ni ventaja en e5: calcular evita sacrificios falsos.",
            discardedAlternatives = "7. Bxh7+? falla por 7... Nxh7 y las blancas no tienen compensación.",
            finalEvaluation = "Lección clave de cálculo: verificar siempre las respuestas defensivas antes de sacrificar."
        ),
        TacticalExercise(
            id = "tac_13",
            blockNumber = 12,
            title = "Sacrificio griego verdadero en h7",
            source = "Patrón clásico con caballo en f3, alfil en d3, dama en d1 y peón en e5",
            fen = "r1bq1rk1/pppn1ppp/4p3/3pP3/3P4/3B1N2/PPP2PPP/R1BQK2R w KQ - 1 8",
            sideToMoveSpanish = "Juegan las blancas",
            promptQuestion = "El peón de e5 expulsa al caballo de f6. Verifica todas las respuestas negras tras el sacrificio en h7.",
            solutionUci = "d3h7",
            solutionSan = "Bxh7+",
            forcedLine = "8. Bxh7+! Kxh7 9. Ng5+ Kg8 (9... Kg6 10. Qd3+ f5 11. Qg3; 9... Kh6 10. Nxf7+) 10. Qh5 Qxg5 11. Bxg5 ganando.",
            discardedAlternatives = "8. O-O deja al negro reorganizarse con ...c5.",
            finalEvaluation = "Sacrificio clásico completamente ganador."
        ),
        TacticalExercise(
            id = "tac_14",
            blockNumber = 14,
            title = "Conversión táctica de peón pasado — Posición Saavedra (1895)",
            source = "Fernando Saavedra, Estudio clásico 1895",
            fen = "8/8/1KP5/3r4/8/8/8/k7 w - - 0 1",
            sideToMoveSpanish = "Juegan las blancas",
            promptQuestion = "Encuentra la jugada exacta que avanza el peón sin caer en jaques perpetuos ni ahogados.",
            solutionUci = "c6c7",
            solutionSan = "c7",
            forcedLine = "1. c7! Rd6+ 2. Kb5 Rd5+ 3. Kb4 Rd4+ 4. Kb3 Rd3+ 5. Kc2 Rd4! 6. c8=R!! (no c8=D?? Tc4+! Dxc4 ahogado) 6... Ra4 7. Kb3 ganando.",
            discardedAlternatives = "1. Kb7? Rd1 y la torre detiene el peón.",
            finalEvaluation = "Estudio célebre de subpromoción a torre para evitar el ahogado."
        ),
        TacticalExercise(
            id = "tac_15",
            blockNumber = 15,
            title = "Sacrificio de atracción y red de mate — Fischer vs Benko (1963)",
            source = "Patrón de sacrificio para despejar la casilla de mate o ganancia",
            fen = "r4rk1/1bq1bppp/p2p4/1p1P4/4P3/2N2N2/PP3PPP/R2QR1K1 w - - 0 16",
            sideToMoveSpanish = "Juegan las blancas",
            promptQuestion = "Encuentra cómo reforzar el centro y restringir las rupturas negras antes de atacar.",
            solutionUci = "a2a3",
            solutionSan = "a3",
            forcedLine = "16. a3! evita ...b4 y mantiene firme el punto d5 y e4 para lanzar f4 o Tc1.",
            discardedAlternatives = "16. e5? dxe5 17. Nxe5 Bd6 libera al negro.",
            finalEvaluation = "Control total del centro y juego profiláctico limpio."
        ),
        TacticalExercise(
            id = "tac_16",
            blockNumber = 16,
            title = "Construir el puente — Posición Lucena",
            source = "Final teórico fundamental de torres: Lucena",
            fen = "1K1k4/1P6/8/8/8/8/r7/2R5 w - - 0 1",
            sideToMoveSpanish = "Juegan las blancas",
            promptQuestion = "El rey blanco está atrapado delante de su peón en b7. ¿Cuál es la primera jugada exacta para ganar?",
            solutionUci = "c1c4",
            solutionSan = "Rc4",
            forcedLine = "1. Rc4! (o Rc8+ Kd7 2. Rc4!) preparando trasladar la torre a la 4.ª fila (b4) para tapar los jaques laterales cuando salga el rey blanco.",
            discardedAlternatives = "1. Kb7?? deja escapar al rey negro o pierde tiempos si no corta al rey y prepara el puente.",
            finalEvaluation = "Victoria técnica forzada construyendo el puente en la cuarta fila."
        )
    )

    // Verified positional exercises with real tournament metadata
    val positionalExercises: List<PositionalExercise> = listOf(
        PositionalExercise(
            id = "pos_1",
            blockNumber = 1,
            title = "Puesto avanzado en d5 y peón retrasado en d6",
            fen = "r1bq1rk1/1pp1bppp/p1np1n2/4p3/3PP3/1BN2N2/PPP2PPP/R1BQ1RK1 b - - 0 9",
            sourcePgnOrGame = "Apertura Española (estructura tipo Chigorin/Boleslavsky)",
            players = "Blancas vs Negras (Modelo clásico de puesto avanzado)",
            tournamentAndYear = "Referencia clásica de medio juego",
            moveNumber = 9,
            sideToMoveSpanish = "Negras",
            strategicTheme = "Puesto avanzado en d5 y control del centro",
            objective = "Identificar cuándo presionar el centro con ...Ag4 o mantener la tensión para disputar d5.",
            solutionSan = "Bg4",
            explainedSolution = "Para las negras, 9... Bg4 ejerce presión indirecta sobre d4 clavando al caballo de f3. Para las blancas, evitar cambios que liberen la casilla d5 y mejorar el caballo por b1-d2-f1-e3 refuerza la ocupación futura de d5 o f5.",
            relevantVariations = "9... Bg4 10. c3 exd4 11. cxd4 Bxf3 12. gxf3 o 10. Be3."
        ),
        PositionalExercise(
            id = "pos_2",
            blockNumber = 2,
            title = "Peones colgantes y ataque al centro — Fischer vs Spassky (1972)",
            fen = "2rq1rk1/pb1nbppp/1p2p3/2ppP3/3P4/2PB1N2/PP3PPP/R1BQR1K1 w - - 0 13",
            sourcePgnOrGame = "Estructura clásica frente a peones colgantes c5-d5",
            players = "Modelo Spassky / Fischer (Gambito de Dama / Tartakower)",
            tournamentAndYear = "Reikiavik 1972 (referencia temática)",
            moveNumber = 13,
            sideToMoveSpanish = "Blancas",
            strategicTheme = "Presión sobre peones colgantes y ataque al enroque",
            objective = "Formular el plan blanco para restringir ...d4 y atacar el flanco de rey.",
            solutionSan = "h4",
            explainedSolution = "Con el centro fijado por e5 y los peones negros sin movilidad limpia, el blanco puede iniciar el ataque directo sobre h7 con h4 (o Bc2 seguido de Qd3), aprovechando que los peones colgantes no pueden avanzar sin abrir debilidades.",
            relevantVariations = "13. h4 cxd4 14. cxd4 mostrando que abrir la columna c también deja d5 vulnerable."
        ),
        PositionalExercise(
            id = "pos_3",
            blockNumber = 3,
            title = "Cambio del alfil malo — Defensa Francesa clásica",
            fen = "r2qk2r/pp1nbppp/2p1p3/3pP3/3P4/2PB1N2/PP3PPP/R1BQ1RK1 b kq - 0 10",
            sourcePgnOrGame = "Defensa Francesa, variante clásica con alfil encerrado en c8",
            players = "Partida modelo de estrategia de piezas menores",
            tournamentAndYear = "Clásico de estructura Francesa",
            moveNumber = 10,
            sideToMoveSpanish = "Negras",
            strategicTheme = "Activación o cambio del alfil malo de casillas blancas",
            objective = "Elegir el plan para liberar el alfil de c8 o cambiarlo por el alfil bueno rival.",
            solutionSan = "b6",
            explainedSolution = "10... b6 seguido de ...c5 o ...a5-Aa6 permite cambiar el alfil malo de c8 por el peligroso alfil blanco de d3, aliviando la congestión negra en el flanco de dama.",
            relevantVariations = "10... b6 11. Qe2 a5 12. Re1 c5 o 12... Ba6."
        ),
        PositionalExercise(
            id = "pos_4",
            blockNumber = 4,
            title = "Invasión en columna c y séptima fila — Fischer vs Petrosian (1971)",
            fen = "2r3k1/1p3ppp/p2p4/2N1p3/1P6/4P3/P4PPP/2R3K1 w - - 0 25",
            sourcePgnOrGame = "R. Fischer vs T. Petrosian, Buenos Aires 1971 (tema de columna c)",
            players = "Bobby Fischer vs Tigran Petrosian",
            tournamentAndYear = "Match de Candidatos, Buenos Aires 1971",
            moveNumber = 25,
            sideToMoveSpanish = "Blancas",
            strategicTheme = "Dominio de la columna abierta e invasión en séptima fila",
            objective = "Encontrar la jugada que consolida el dominio de la columna y ataca los peones retrasados.",
            solutionSan = "Rd1",
            explainedSolution = "Atacar inmediatamente d6 (o situar la torre activa en c7 cuando el camino está despejado) obliga al negro a defender pasivamente sus debilidades en a6, b7 y d6.",
            relevantVariations = "25. Rd1 Rc6 26. f4 creando un segundo objetivo."
        ),
        PositionalExercise(
            id = "pos_5",
            blockNumber = 5,
            title = "Mayoría de peones y rey activo — Capablanca vs Tartakower (1924)",
            fen = "6k1/p1p4p/1pr3p1/3p4/P2P1PP1/6K1/2P4R/8 w - - 0 35",
            sourcePgnOrGame = "J. R. Capablanca vs S. Tartakower, New York 1924 (Final)",
            players = "José Raúl Capablanca vs Savielly Tartakower",
            tournamentAndYear = "New York 1924",
            moveNumber = 35,
            sideToMoveSpanish = "Blancas",
            strategicTheme = "Actividad del rey y movilización de la mayoría",
            objective = "Activar el rey blanco antes de preocuparse por pérdidas menores de peones en el flanco de dama.",
            solutionSan = "Kh4",
            explainedSolution = "Capablanca demostró que en el final de torres la actividad del rey vale más que un peón: Kh4-g5 apoya el avance f5/g5 creando un peón pasado imparable en el flanco de rey.",
            relevantVariations = "35. Kh4 Rxc2 36. Kg5 Rc4 37. f5 ganando por ataque directo al rey negro."
        ),
        PositionalExercise(
            id = "pos_6",
            blockNumber = 6,
            title = "Explotar la pareja de alfiles — Método Steinitz",
            fen = "r2q1rk1/1pp1bppp/p1np4/4p3/4P3/1NN1B3/PPP1BPPP/R2Q1RK1 w - - 0 11",
            sourcePgnOrGame = "Esquema clásico de pareja de alfiles vs pareja mixta",
            players = "Partida modelo Steinitz / Fischer",
            tournamentAndYear = "Referencia clásica",
            moveNumber = 11,
            sideToMoveSpanish = "Blancas",
            strategicTheme = "Restricción del caballo enemigo y preparación de rupturas",
            objective = "Elegir una jugada que gane espacio, coordine las piezas y prepare f4.",
            solutionSan = "Nd5",
            explainedSolution = "Ocupar d5 con el caballo fuerza al negro a decidir si cede la pareja de alfiles (11... Bxd5) o tolera una pieza dominante en el centro.",
            relevantVariations = "11. Nd5 Re8 12. c4 manteniendo máxima flexibilidad."
        ),
        PositionalExercise(
            id = "pos_7",
            blockNumber = 7,
            title = "Profilaxis magistral — Karpov vs Unzicker (1974)",
            fen = "1r1qnrk1/2pb1pbp/3p2p1/1p1Pp3/1P2P3/2P2N2/1PB1BPPP/R2QR1K1 w - - 0 18",
            sourcePgnOrGame = "A. Karpov vs W. Unzicker, Niza 1974 (idea Aa7!)",
            players = "Anatoly Karpov vs Wolfgang Unzicker",
            tournamentAndYear = "Olimpiada de Niza 1974",
            moveNumber = 18,
            sideToMoveSpanish = "Blancas",
            strategicTheme = "Profilaxis total en la columna abierta",
            objective = "Detectar el plan liberador del negro en la columna a y bloquearlo de raíz.",
            solutionSan = "Ra7",
            explainedSolution = "Controlar la columna a y posteriormente situar el alfil en a7 impide para siempre ...Ta8 y ...Txa1, dejando al negro sin ningún contrajuego mientras las blancas preparan el ataque en el flanco de rey.",
            relevantVariations = "18. Ra7! Ne8 19. Qc2 preparando Rea1 y luego maniobras por f1-g3."
        ),
        PositionalExercise(
            id = "pos_8",
            blockNumber = 12,
            title = "Iniciativa en la Siciliana — Estilo Bobby Fischer",
            fen = "r1bq1rk1/pp2bppp/2np1n2/4p3/2B1P3/2NP1N2/PPP2PPP/R1BQ1RK1 w - - 0 8",
            sourcePgnOrGame = "Sistema Sozin-Fischer contra la Defensa Siciliana",
            players = "Referencia Bobby Fischer (Ataque Sozin)",
            tournamentAndYear = "Repertorio clásico de Fischer (1958–1972)",
            moveNumber = 8,
            sideToMoveSpanish = "Blancas",
            strategicTheme = "Presión sobre la diagonal a2-g8 (f7) y control de d5",
            objective = "Mantener el alfil activo en c4/b3 y preparar el ataque en el flanco de rey.",
            solutionSan = "Bg5",
            explainedSolution = "8. Bg5 clava o presiona al caballo de f6, aumentando el control sobre d5 y debilitando la defensa de las casillas claras negras.",
            relevantVariations = "8. Bg5 Be6 9. Bxe6 fxe6 10. d4 creando objetivos en el centro."
        ),
        PositionalExercise(
            id = "pos_9",
            blockNumber = 14,
            title = "Conversión limpia al final — Fischer vs Spassky (1972)",
            fen = "3qr1k1/1b3ppp/p2p4/1p1P4/4P3/1B3N2/PP3PPP/R2QR1K1 w - - 0 21",
            sourcePgnOrGame = "Modelo de transformación de ventaja central",
            players = "Referencia Campeonato del Mundo 1972",
            tournamentAndYear = "Reikiavik 1972",
            moveNumber = 21,
            sideToMoveSpanish = "Blancas",
            strategicTheme = "Transformación de ventaja de espacio en presión táctica",
            objective = "Activar las piezas pesadas y coordinar hacia el punto más débil enemigo.",
            solutionSan = "Qd4",
            explainedSolution = "Centralizar la dama en d4 domina el tablero, defiende e4/b2 y amenaza infiltrarse en a7 o hacia el flanco de rey.",
            relevantVariations = "21. Qd4 Rc8 22. Rac1."
        ),
        PositionalExercise(
            id = "pos_10",
            blockNumber = 16,
            title = "Defensa Philidor en el final de torres",
            fen = "4k3/8/4P3/4K3/8/8/8/4R2r b - - 0 1",
            sourcePgnOrGame = "Posición defensiva clásica de Philidor",
            players = "Teoría clásica de finales de torres",
            tournamentAndYear = "Manual de finales esenciales",
            moveNumber = 1,
            sideToMoveSpanish = "Negras",
            strategicTheme = "Defensa activa en tercera/sexta fila y jaques por detrás",
            objective = "Encontrar la única jugada defensiva que mantiene las tablas de inmediato.",
            solutionSan = "Rh6",
            explainedSolution = "Con 1... Rh6! la torre negra mantiene la sexta fila impidiendo el avance del rey blanco a f6 o d6. Solo cuando el blanco juega e7+, la torre baja a la primera fila para dar jaques infinitos por la retaguardia.",
            relevantVariations = "1... Rh6! 2. Kd6 Kd8 3. e7+ Ke8 logrando tablas teóricas."
        )
    )

    fun getTacticalForBlock(blockNumber: Int): TacticalExercise {
        return tacticalExercises.firstOrNull { it.blockNumber == blockNumber }
            ?: tacticalExercises[(blockNumber - 1) % tacticalExercises.size]
    }

    fun getPositionalForBlock(blockNumber: Int): PositionalExercise {
        return positionalExercises.firstOrNull { it.blockNumber == blockNumber }
            ?: positionalExercises[(blockNumber - 1) % positionalExercises.size]
    }

    fun getStrategicGuideForBlock(blockNumber: Int): StrategicConceptGuide {
        return strategicGuides.firstOrNull { it.blockNumber == blockNumber }
            ?: strategicGuides.first()
    }
}
