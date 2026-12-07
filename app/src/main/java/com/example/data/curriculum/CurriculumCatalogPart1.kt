package com.example.data.curriculum

object CurriculumCatalogPart1 {

    val blocks: List<TrainingBlock> = listOf(
        TrainingBlock(1, "CASILLAS FUERTES Y DÉBILES", "Identificar casillas débiles reales, puestos avanzados y rutas de ocupación."),
        TrainingBlock(2, "ESTRUCTURAS DE PEONES", "Evaluar peones aislados, retrasados, doblados, cadenas y rupturas."),
        TrainingBlock(3, "PIEZAS BUENAS Y MALAS", "Detectar la peor pieza, mejorar su ubicación y comparar piezas menores."),
        TrainingBlock(4, "COLUMNAS ABIERTAS Y SEMIABIERTAS", "Estudiar el control de columnas, doblaje de torres e invasión."),
        TrainingBlock(5, "MAYORÍAS DE PEONES", "Evaluar mayorías, minorías, peones pasados y creación de objetivos."),
        TrainingBlock(6, "PAREJA DE ALFILES Y ALFIL CONTRA CABALLO", "Comparar alfiles y caballos según estructura, espacio y actividad."),
        TrainingBlock(7, "PROFILAXIS", "Identificar el plan rival antes de jugar y aprender a limitarlo."),
        TrainingBlock(8, "RESTRICCIÓN DE PIEZAS", "Reducir la movilidad rival y crear objetivos explotables."),
        TrainingBlock(9, "MANIOBRAS ESTRATÉGICAS", "Construir rutas de mejora y coordinar piezas antes de actuar."),
        TrainingBlock(10, "RUPTURAS DE PEONES", "Calcular cuándo abrir el centro o cambiar la estructura."),
        TrainingBlock(11, "VENTAJA DE ESPACIO", "Utilizar el espacio para restringir, maniobrar y evitar sobreextenderse."),
        TrainingBlock(12, "ATAQUES CONTRA EL ENROQUE", "Relacionar estructura, piezas activas, líneas abiertas y seguridad del rey."),
        TrainingBlock(13, "VENTAJAS ESTÁTICAS Y DINÁMICAS", "Comparar estructura y casillas con actividad, iniciativa y tiempos."),
        TrainingBlock(14, "TRANSFORMACIÓN DE VENTAJAS", "Transformar una ventaja en otra más duradera o concreta."),
        TrainingBlock(15, "SACRIFICIOS POSICIONALES", "Evaluar compensación en actividad, estructura, casillas y coordinación."),
        TrainingBlock(16, "DEFENSA ESTRATÉGICA Y FINALES", "Buscar recursos defensivos, actividad del rey y técnica de conversión.")
    )

    internal val rawSessionsPart1: List<RawSessionEntry> = listOf(
        // BLOQUE 1 — CASILLAS FUERTES Y DÉBILES
        RawSessionEntry(1, "01/12/2026", "2026-12-01", 1, "Complejo de casillas débiles", "https://www.youtube.com/watch?v=i5lAjzh_SVI"),
        RawSessionEntry(2, "02/12/2026", "2026-12-02", 1, "Creación de debilidades y puestos avanzados", "https://www.youtube.com/watch?v=iBvkVwz9Y7I"),
        RawSessionEntry(3, "03/12/2026", "2026-12-03", 1, "Explotación de huecos en la posición rival", "https://www.youtube.com/watch?v=GjB0FeceRE4"),
        RawSessionEntry(4, "04/12/2026", "2026-12-04", 1, "Concepto y detección de casillas débiles", "https://www.youtube.com/watch?v=htOH_tIZYu4"),
        RawSessionEntry(5, "05/12/2026", "2026-12-05", 1, "Ajedrez posicional e invasión de casillas", "https://www.youtube.com/watch?v=6pXotHeROc4"),
        RawSessionEntry(6, "06/12/2026", "2026-12-06", 1, "Puestos avanzados en columnas abiertas", "https://www.youtube.com/watch?v=gXoMiLVPQtM"),
        RawSessionEntry(7, "07/12/2026", "2026-12-07", 1, "El puesto avanzado como base de operaciones", "https://www.youtube.com/watch?v=32uIyTC3tig"),
        RawSessionEntry(8, "08/12/2026", "2026-12-08", 1, "Diferencia entre casillas débiles y puestos avanzados", "https://www.youtube.com/watch?v=-jH7C636jK8"),
        RawSessionEntry(9, "09/12/2026", "2026-12-09", 1, "Puestos avanzados y seguridad del rey", "https://www.youtube.com/watch?v=_mpljjbIgfs"),
        RawSessionEntry(10, "10/12/2026", "2026-12-10", 1, "Maniobras para ocupar casillas clave en el medio juego", "https://www.youtube.com/watch?v=jEehFvnO3ZA"),

        // BLOQUE 2 — ESTRUCTURAS DE PEONES
        RawSessionEntry(11, "11/12/2026", "2026-12-11", 2, "Planes según la estructura de peones", "https://www.youtube.com/watch?v=djdvkIaJnwA"),
        RawSessionEntry(12, "12/12/2026", "2026-12-12", 2, "Estructuras estáticas: muro de piedra y planes", "https://www.youtube.com/watch?v=1YVHguqVt0I"),
        RawSessionEntry(13, "13/12/2026", "2026-12-13", 2, "Peón de dama aislado: definición y planes", "https://www.youtube.com/watch?v=xoFY0am1Exg"),
        RawSessionEntry(14, "14/12/2026", "2026-12-14", 2, "Peón aislado como ventaja dinámica y ataque", "https://www.youtube.com/watch?v=Z0OLORLKdlM"),
        RawSessionEntry(15, "15/12/2026", "2026-12-15", 2, "Cómo jugar contra el peón aislado: bloqueo y presión", "https://www.youtube.com/watch?v=0s1qFLJFfgw"),
        RawSessionEntry(16, "16/12/2026", "2026-12-16", 2, "Peón aislado en estructuras de Defensa Francesa", "https://www.youtube.com/watch?v=KnkJzpwpopc"),
        RawSessionEntry(17, "17/12/2026", "2026-12-17", 2, "Peones colgantes: planes para cada bando", "https://www.youtube.com/watch?v=IeJRsreyFto"),
        RawSessionEntry(18, "18/12/2026", "2026-12-18", 2, "Estrategia contra peones colgantes", "https://www.youtube.com/watch?v=TPkG4ObvS4M"),
        RawSessionEntry(19, "19/12/2026", "2026-12-19", 2, "Transición del peón aislado a peones colgantes", "https://www.youtube.com/watch?v=aybb0IqSvQc"),
        RawSessionEntry(20, "20/12/2026", "2026-12-20", 2, "Cadenas de peones y ataque a su base", "https://www.youtube.com/watch?v=muzVeeEvnZs"),

        // BLOQUE 3 — PIEZAS BUENAS Y MALAS
        RawSessionEntry(21, "21/12/2026", "2026-12-21", 3, "Evaluación de piezas buenas y malas", "https://www.youtube.com/watch?v=k8Gfre6UwOw"),
        RawSessionEntry(22, "22/12/2026", "2026-12-22", 3, "Qué es un alfil malo e ideas para manejarlo", "https://www.youtube.com/watch?v=wYe8PsXOVVg"),
        RawSessionEntry(23, "23/12/2026", "2026-12-23", 3, "Cómo activar o liberar un alfil malo", "https://www.youtube.com/watch?v=p6TanusLhMw"),
        RawSessionEntry(24, "24/12/2026", "2026-12-24", 3, "Alfil bueno contra alfil malo", "https://www.youtube.com/watch?v=phI82EetT_w"),
        RawSessionEntry(25, "25/12/2026", "2026-12-25", 3, "Cambio favorable de alfiles en el medio juego", "https://www.youtube.com/watch?v=mgapuLdKDH0"),
        RawSessionEntry(26, "26/12/2026", "2026-12-26", 3, "Momento estratégico para cambiar piezas menores", "https://www.youtube.com/watch?v=conbJBzPkr8"),
        RawSessionEntry(27, "27/12/2026", "2026-12-27", 3, "Maniobras de reagrupación de piezas menores", "https://www.youtube.com/watch?v=TBSLn5Q6FFA"),
        RawSessionEntry(28, "28/12/2026", "2026-12-28", 3, "Coordinación de piezas según la estructura de peones", "https://www.youtube.com/watch?v=OrTnY4ySWbg"),
        RawSessionEntry(29, "29/12/2026", "2026-12-29", 3, "Control de casillas y armonía entre piezas menores", "https://www.youtube.com/watch?v=3ywo_Nq18d4"),
        RawSessionEntry(30, "30/12/2026", "2026-12-30", 3, "Coordinación de piezas hacia un objetivo común", "https://www.youtube.com/watch?v=lUGCcUB-0oY"),

        // BLOQUE 4 — COLUMNAS ABIERTAS Y SEMIABIERTAS
        RawSessionEntry(31, "31/12/2026", "2026-12-31", 4, "Explotar columnas abiertas y semiabiertas con torres", "https://www.youtube.com/watch?v=t0MbdREV5ls"),
        RawSessionEntry(32, "01/01/2027", "2027-01-01", 4, "Ubicación óptima y activación de torres en columnas", "https://www.youtube.com/watch?v=Zm3gCIzy0Pw"),
        RawSessionEntry(33, "02/01/2027", "2027-01-02", 4, "Uso estratégico de columnas semiabiertas y presión", "https://www.youtube.com/watch?v=jKQftYyEEi0"),
        RawSessionEntry(34, "03/01/2027", "2027-01-03", 4, "Creación de columnas y penetración en la posición rival", "https://www.youtube.com/watch?v=phWjzzZJr1w"),
        RawSessionEntry(35, "04/01/2027", "2027-01-04", 4, "Ataques y simplificación mediante columnas abiertas", "https://www.youtube.com/watch?v=WnGEta1B0Gk"),
        RawSessionEntry(36, "05/01/2027", "2027-01-05", 4, "Dominio de una columna abierta paso a paso", "https://www.youtube.com/watch?v=eN33tStEP-A"),
        RawSessionEntry(37, "06/01/2027", "2027-01-06", 4, "Plan para controlar la columna central", "https://www.youtube.com/watch?v=bWX0CiQau_s"),
        RawSessionEntry(38, "07/01/2027", "2027-01-07", 4, "Invasión de torres en la séptima fila", "https://www.youtube.com/watch?v=Fk6v59k48KE"),
        RawSessionEntry(39, "08/01/2027", "2027-01-08", 4, "Técnica y recursos tácticos con torres en séptima", "https://www.youtube.com/watch?v=qj59m4Lpl2E"),
        RawSessionEntry(40, "09/01/2027", "2027-01-09", 4, "Maniobras ganadoras y redes de mate en séptima fila", "https://www.youtube.com/watch?v=Gy68QFCXKtQ"),

        // BLOQUE 5 — MAYORÍAS DE PEONES
        RawSessionEntry(41, "10/01/2027", "2027-01-10", 5, "Movilizar mayorías y crear un peón pasado", "https://www.youtube.com/watch?v=fi2gCR28dWU"),
        RawSessionEntry(42, "11/01/2027", "2027-01-11", 5, "Mayoría sana frente a mayoría deteriorada en el final", "https://www.youtube.com/watch?v=qg0JLRBWG8c"),
        RawSessionEntry(43, "12/01/2027", "2027-01-12", 5, "Avance de mayoría de peones: 3 contra 2", "https://www.youtube.com/watch?v=PP3873w-w_U"),
        RawSessionEntry(44, "13/01/2027", "2027-01-13", 5, "Mayoría en el flanco de rey para atacar", "https://www.youtube.com/watch?v=0jZsGCdM1sE"),
        RawSessionEntry(45, "14/01/2027", "2027-01-14", 5, "Jugar con y contra mayoría en el flanco de dama", "https://www.youtube.com/watch?v=VHgRF5BlnEE"),
        RawSessionEntry(46, "15/01/2027", "2027-01-15", 5, "Peón pasado como arma de ataque y bloqueo", "https://www.youtube.com/watch?v=oANade4wvAs"),
        RawSessionEntry(47, "16/01/2027", "2027-01-16", 5, "Plan ganador y simplificación con un peón pasado", "https://www.youtube.com/watch?v=yGAUKl4RQt4"),
        RawSessionEntry(48, "17/01/2027", "2027-01-17", 5, "Fuerza y flexibilidad de peones pasados ligados", "https://www.youtube.com/watch?v=_Fyrd0awxLE"),
        RawSessionEntry(49, "18/01/2027", "2027-01-18", 5, "Peón pasado alejado como distracción decisiva", "https://www.youtube.com/watch?v=2je4VBzRT_g"),
        RawSessionEntry(50, "19/01/2027", "2027-01-19", 5, "Finales de peones: ligados, rupturas y triangulación", "https://www.youtube.com/watch?v=M6wJi3ydDnE"),

        // BLOQUE 6 — PAREJA DE ALFILES Y ALFIL CONTRA CABALLO
        RawSessionEntry(51, "20/01/2027", "2027-01-20", 6, "Ganar con la pareja de alfiles", "https://www.youtube.com/watch?v=JqzDz3EFbjM"),
        RawSessionEntry(52, "21/01/2027", "2027-01-21", 6, "Ventaja de los dos alfiles en posiciones simétricas", "https://www.youtube.com/watch?v=DKGywVXqRA8"),
        RawSessionEntry(53, "22/01/2027", "2027-01-22", 6, "Dominar diagonales abiertas con alfiles", "https://www.youtube.com/watch?v=DzIBQg-MnbI"),
        RawSessionEntry(54, "23/01/2027", "2027-01-23", 6, "Método Steinitz para explotar la pareja de alfiles", "https://www.youtube.com/watch?v=cVmZwMKUrvc"),
        RawSessionEntry(55, "24/01/2027", "2027-01-24", 6, "Pareja de alfiles en el final y restricción de piezas", "https://www.youtube.com/watch?v=wKr45g-cntM"),
        RawSessionEntry(56, "25/01/2027", "2027-01-25", 6, "Dos alfiles frente a alfil y caballo", "https://www.youtube.com/watch?v=lLO0nmG-mnk"),
        RawSessionEntry(57, "26/01/2027", "2027-01-26", 6, "Jugar con o contra la pareja de alfiles", "https://www.youtube.com/watch?v=uMYpMXFBqsA"),
        RawSessionEntry(58, "27/01/2027", "2027-01-27", 6, "Cuándo el alfil supera al caballo", "https://www.youtube.com/watch?v=2t_l_zBqqu8"),
        RawSessionEntry(59, "28/01/2027", "2027-01-28", 6, "Caballo contra alfil: fijar la estructura", "https://www.youtube.com/watch?v=-gDnaQeH9jY"),
        RawSessionEntry(60, "29/01/2027", "2027-01-29", 6, "Finales de alfil contra caballo: ideas y barreras", "https://www.youtube.com/watch?v=thTAGG8olnE"),

        // BLOQUE 7 — PROFILAXIS
        RawSessionEntry(61, "30/01/2027", "2027-01-30", 7, "Introducción a la profilaxis en ajedrez", "https://www.youtube.com/watch?v=oEpcxJLm_24"),
        RawSessionEntry(62, "31/01/2027", "2027-01-31", 7, "Cómo calcular y pensar con profilaxis", "https://www.youtube.com/watch?v=Lrf0iWbfkB8"),
        RawSessionEntry(63, "01/02/2027", "2027-02-01", 7, "La profilaxis explicada por Johan Hellsten", "https://www.youtube.com/watch?v=LFwAFd0HN18"),
        RawSessionEntry(64, "02/02/2027", "2027-02-02", 7, "Jugadas profilácticas en apertura y medio juego", "https://www.youtube.com/watch?v=caYjV4vJFhY"),
        RawSessionEntry(65, "03/02/2027", "2027-02-03", 7, "Jugar contra las ideas del rival por anticipado", "https://www.youtube.com/watch?v=qb7XGwuhOjg"),
        RawSessionEntry(66, "04/02/2027", "2027-02-04", 7, "Profilaxis en el medio juego", "https://www.youtube.com/watch?v=NvYMISVqCUU"),
        RawSessionEntry(67, "05/02/2027", "2027-02-05", 7, "Petrosian contra Keres: arte de la profilaxis", "https://www.youtube.com/watch?v=k0DQ3hWRMN0"),
        RawSessionEntry(68, "06/02/2027", "2027-02-06", 7, "Tigran Petrosian, maestro de la profilaxis", "https://www.youtube.com/watch?v=LiJffNNCtfw"),
        RawSessionEntry(69, "07/02/2027", "2027-02-07", 7, "Método Karpov: pensamiento profiláctico", "https://www.youtube.com/watch?v=OKuRUa56zPg"),
        RawSessionEntry(70, "08/02/2027", "2027-02-08", 7, "Karpov contra Timman: restricción y profilaxis", "https://www.youtube.com/watch?v=_3A_7_qPbyY"),

        // BLOQUE 8 — RESTRICCIÓN DE PIEZAS
        RawSessionEntry(71, "09/02/2027", "2027-02-09", 8, "Estrategias para restringir piezas: Miguel Illescas", "https://www.youtube.com/watch?v=MBGw7fccKZ0"),
        RawSessionEntry(72, "10/02/2027", "2027-02-10", 8, "Restringir al rival y claves de desarrollo", "https://www.youtube.com/watch?v=2DaQ10VvNQY"),
        RawSessionEntry(73, "11/02/2027", "2027-02-11", 8, "El bloqueo como estrategia clave", "https://www.youtube.com/watch?v=hzdynZB_Ozo"),
        RawSessionEntry(74, "12/02/2027", "2027-02-12", 8, "Dominar y limitar la movilidad rival", "https://www.youtube.com/watch?v=Ebq35gWYaos"),
        RawSessionEntry(75, "13/02/2027", "2027-02-13", 8, "Neutralizar y expulsar piezas rivales", "https://www.youtube.com/watch?v=TAzOBaL1MAE"),
        RawSessionEntry(76, "14/02/2027", "2027-02-14", 8, "La pieza atrapada y sin casillas", "https://www.youtube.com/watch?v=2YCkx8en-D4"),
        RawSessionEntry(77, "15/02/2027", "2027-02-15", 8, "Presión hacia adelante y restricción del rey enemigo", "https://www.youtube.com/watch?v=7WqyYGVujXo"),
        RawSessionEntry(78, "16/02/2027", "2027-02-16", 8, "Cómo restringir las piezas del oponente", "https://www.youtube.com/watch?v=34MltBGHoiU"),
        RawSessionEntry(79, "17/02/2027", "2027-02-17", 8, "Dominar piezas y evitar contrajuego", "https://www.youtube.com/watch?v=0wHm0eVAVEk"),
        RawSessionEntry(80, "18/02/2027", "2027-02-18", 8, "Iniciativa y control de casillas para dominar al rival", "https://www.youtube.com/watch?v=u_DL8Uv3r2Y")
    )
}

internal data class RawSessionEntry(
    val dayNumber: Int,
    val dateDisplay: String,
    val isoDate: String,
    val blockNumber: Int,
    val title: String,
    val youtubeUrl: String
)
