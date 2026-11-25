package com.ulpgc.EmailGame.model.trivia

/*
 * BANCO DE PREGUNTAS DEL TRIVIAL — COPIA DE RESPALDO
 *
 * Las preguntas de verdad están en Firestore (colección "triviaQuestions") y se editan desde
 * Firebase Console, sin sacar versión nueva de la app. Estas de aquí solo se usan si no se pueden
 * descargar (sin Internet, la colección está vacía...). No hace falta que estén sincronizadas,
 * pero conviene actualizarlas de vez en cuando.
 *
 * Para subir ESTAS preguntas a Firestore: firestore-seed/triviaQuestions.json (ver README).
 *
 * En cada partida se eligen 10 al azar (TriviaRules.QUESTIONS_PER_GAME).
 * Las respuestas se muestran en el orden en que están escritas aquí (no se barajan),
 * así que "Todas las anteriores..." puede ir la última.
 *
 * Cómo añadir o cambiar una pregunta:
 *   question(
 *       es = "Texto en español",
 *       en = "Text in English",
 *       option("Respuesta incorrecta"),                  // igual en los dos idiomas
 *       option(es = "En español", en = "In English"),    // distinta en cada idioma
 *       correct(es = "La buena", en = "The right one"),  // LA correcta (solo una, como el * del .txt)
 *       option("Otra incorrecta"),
 *   ),
 *
 * Si una pregunta no tiene exactamente una respuesta correcta, los tests (TriviaQuestionBankTest) fallan.
 */
private const val ALL_CORRECT_ES = "Todas las anteriores son correctas"
private const val ALL_CORRECT_EN = "All of the above are correct"

val TRIVIA_QUESTIONS: List<Question> = listOf(
    question(
        es = "¿Cuál es la mejor asignatura de GII en la ULPGC?",
        en = "What is the best subject in the Computer Engineering degree (GII) at ULPGC?",
        option("FC"),
        correct("PAMN"),
        option("IS1"),
        option("PP"),
    ),
    question(
        es = "¿Quién escribió el siguiente verso poético: \"Si está en sus día' del mes, el bigote me lo deja como el pelo de Ed Sheeran\"?",
        en = "Who wrote the following poetic verse: \"Si está en sus día' del mes, el bigote me lo deja como el pelo de Ed Sheeran\"?",
        option("Wolfgang Amadeus Mozart"),
        option("Miguel de Cervantes Saavedra"),
        option(es = "Aristóteles de Estagira", en = "Aristotle of Stagira"),
        correct("Bryant Myers"),
    ),
    question(
        es = "¿Cuál de estos juegos fue nominado a los GOTY?",
        en = "Which of these games was nominated for GOTY?",
        correct("GTA6"),
        option("Doki Doki Literature Club"),
        option("Love with Furry"),
        option("Monopoly"),
    ),
    question(
        es = "¿A qué hora, en Canarias, abre la Bolsa de Londres?",
        en = "At what time, Canary Islands time, does the London Stock Exchange open?",
        option("8:30"),
        correct("8:00"),
        option("17:34"),
        option("12:69"),
    ),
    question(
        es = "¿Qué virgen es venerada el día de la caminata a Teror, en Canarias?",
        en = "Which Virgin is venerated on the day of the pilgrimage walk to Teror, in the Canary Islands?",
        option(es = "Virgen de la Candelaria", en = "Our Lady of Candelaria"),
        option(es = "Virgen del Rosario", en = "Our Lady of the Rosary"),
        option(es = "La Santa Muerte", en = "Santa Muerte"),
        correct(es = "Virgen del Pino", en = "Our Lady of the Pine"),
    ),
    question(
        es = "¿Qué bebida suele contener entre un 45 % y un 89,9 % de alcohol y hierbas alucinógenas?",
        en = "Which drink usually contains between 45% and 89.9% alcohol and hallucinogenic herbs?",
        correct(es = "Absenta", en = "Absinthe"),
        option(es = "Ron cola", en = "Rum and Coke"),
        option(es = "Cerveza", en = "Beer"),
        option("H2O"),
    ),
    question(
        es = "¿Cuándo se celebraron los primeros Juegos Olímpicos de la era moderna?",
        en = "When were the first Olympic Games of the modern era held?",
        option("1916"),
        correct("1896"),
        option("1897"),
        option("1492"),
    ),
    question(
        es = "¿En qué lenguaje ha sido programada esta app?",
        en = "Which language was this app programmed in?",
        correct(es = "En Kotlin", en = "In Kotlin"),
        option(es = "En Swift", en = "In Swift"),
        option(es = "En C++", en = "In C++"),
        option(es = "En pitón 🐍", en = "In python 🐍"),
    ),
    question(
        es = "¿Cuál de las siguientes marcas es sueca?",
        en = "Which of the following brands is Swedish?",
        option(es = "Clipper de fresa", en = "Strawberry Clipper"),
        option(es = "Ron Arucas", en = "Arucas Rum"),
        correct("IKEA"),
        option("Samsung"),
    ),
    question(
        es = "¿Cuál de las siguientes comidas es tradicional de Suecia?",
        en = "Which of the following foods is traditional in Sweden?",
        correct("Surströmming"),
        option(es = "Papas arrugadas con mojo picón", en = "Papas arrugadas (wrinkly potatoes) with mojo picón"),
        option("Fries and chips"),
        option(es = "Zakuski con vodka", en = "Zakuski with vodka"),
    ),
    question(
        es = "¿Cuál es el país más poblado del mundo?",
        en = "What is the most populous country in the world?",
        option("China"),
        correct("India"),
        option(es = "España", en = "Spain"),
        option(es = "EE. UU.", en = "USA"),
    ),
    question(
        es = "¿Cuál es el país más pequeño del mundo?",
        en = "What is the smallest country in the world?",
        option("Gibraltar"),
        correct(es = "Vaticano", en = "Vatican City"),
        option("San Marino"),
        option(es = "Islas Seychelles", en = "Seychelles"),
    ),
    question(
        es = "¿Cuál de los siguientes nombres representa a un esqueleto en Clash Royale (un juego peor que este)?",
        en = "Which of the following names belongs to a skeleton in Clash Royale (a worse game than this one)?",
        option(es = "Dora la Exploradora", en = "Dora the Explorer"),
        correct("Larry"),
        option("Pedro Sánchez"),
        option(es = "Jesús de Nazaret", en = "Jesus of Nazareth"),
    ),
    question(
        es = "¿Cuál de los siguientes países tiene el dominio \".tv\"?",
        en = "Which of the following countries has the \".tv\" domain?",
        option(es = "Trinidad y Tovago", en = "Trinidad and Tovago"),
        option("Trivago"),
        option("Trevisonda"),
        correct("Tuvalu"),
    ),
    question(
        es = "¿Cuál de los siguientes juegos tiene un 10/10 en las encuestas realizadas a sus usuarios?",
        en = "Which of the following games has a 10/10 rating in its user surveys?",
        correct("Nexo"),
        option("GTA6"),
        option("Love with Furry"),
        option("Rock Simulator"),
    ),
    question(
        es = "¿Cuál es un término despectivo para referirse a un venezolano?",
        en = "What is a derogatory term for a Venezuelan?",
        correct("Veneco"),
        option("Guachín"),
        option("Mi arma"),
        option("Wey"),
    ),
    question(
        es = "¿A cuál de las siguientes entrevistas decidió Abascal no ir 48 h antes?",
        en = "Which of the following interviews did Abascal decide not to attend, 48 hours beforehand?",
        correct("The Wild Project"),
        option(es = "De Will Fran (el de los animales)", en = "De Will Fran (the animals guy)"),
        option("La Resistencia"),
        option(es = "El Hormiguero (no le invitaron)", en = "El Hormiguero (he wasn't invited)"),
    ),
    question(
        es = "¿Cuál de los siguientes papeles juega Benjamín Netanyahu en Israel?",
        en = "Which of the following roles does Benjamin Netanyahu play in Israel?",
        option(es = "Ministro de los derechos humanos", en = "Minister of Human Rights"),
        correct(es = "Primer ministro", en = "Prime Minister"),
        option(es = "Director del consulado palestino", en = "Director of the Palestinian consulate"),
        option(es = "Presidente", en = "President"),
    ),
    question(
        es = "¿Qué célebre dictador político dijo la siguiente frase: \"Me visitan las mariposas, debe ser que me reconocen como un mariposón\"?",
        en = "Which famous political dictator said the following: \"Me visitan las mariposas, debe ser que me reconocen como un mariposón\"?",
        option(es = "El Caudillo Francisco Franco", en = "\"El Caudillo\" Francisco Franco"),
        option(es = "Platón", en = "Plato"),
        correct("Nicolás Maduro"),
        option("Ada Colau"),
    ),
    question(
        es = "¿Quién dijo la célebre frase: \"Anotop At, perdón, Anotopat\"?",
        en = "Who said the famous phrase: \"Anotop At, perdón, Anotopat\"?",
        option(es = "Es el saludo tradicional en Gambia", en = "It's the traditional greeting in Gambia"),
        correct("Alberto Núñez Feijóo"),
        option(es = "León XIV (Robert Francis Prevost)", en = "Leo XIV (Robert Francis Prevost)"),
        option(es = ALL_CORRECT_ES, en = ALL_CORRECT_EN),
    ),
    question(
        es = "¿Qué célebre personaje político dijo \"Yo no conozco de casi nada a Koldo García\", pero tenía más de 10 tuits felicitándolo?",
        en = "Which famous politician said \"Yo no conozco de casi nada a Koldo García\", but had more than 10 tweets congratulating him?",
        option("Thomas Edison"),
        option("Abraham Lincoln"),
        correct("Pedro Sánchez Pérez-Castejón"),
        option("Winston Churchill"),
    ),
    question(
        es = "¿Cuál de las siguientes frases dijo el famoso político Nicolás Maduro?",
        en = "Which of the following phrases did the famous politician Nicolás Maduro say?",
        option("\"Vamos a repartir gratuitamente 35 millones de libros y libras para los escolares\""),
        option("\"Sería un autosuicidio colectivo de la economía del país\""),
        option("\"Meternos allí, multiplicarnos, así como Cristo multiplicó los penes…\""),
        correct(es = ALL_CORRECT_ES, en = ALL_CORRECT_EN),
    ),
    question(
        es = "¿Qué personaje político sugirió \"una inyección de desinfectante\" para tratar la covid?",
        en = "Which politician suggested \"an injection of disinfectant\" to treat COVID?",
        correct("Donald John Trump"),
        option("Alexander Fleming"),
        option("Louis Pasteur"),
        option(es = ALL_CORRECT_ES, en = ALL_CORRECT_EN),
    ),
    question(
        es = "¿Cuál es tu videojuego favorito?",
        en = "What is your favourite video game?",
        option("El teto"),
        option("La galleta"),
        option("GTA6"),
        correct("Nexo"),
    ),
    question(
        es = "¿Qué app tienes abierta ahora mismo en el móvil?",
        en = "Which app do you have open on your phone right now?",
        option(es = "GTA6 (no está ni para móvil, qué basura de juego)", en = "GTA6 (it's not even on mobile, what a garbage game)"),
        option("Pokémon GO"),
        correct("Nexo"),
        option(es = "IntelliJ (no es un juego)", en = "IntelliJ (it's not a game)"),
    ),
    question(
        es = "¿Cuál de las siguientes respuestas huele similar a la vainilla?",
        en = "Which of the following smells similar to vanilla?",
        option(es = "El ano de un castor", en = "A beaver's anus"),
        option(es = "Un brownie con mucha vainilla", en = "A brownie with lots of vanilla"),
        option(es = "Las semillas de la vainilla", en = "Vanilla seeds"),
        correct(es = ALL_CORRECT_ES, en = ALL_CORRECT_EN),
    ),
    question(
        es = "¿Cómo se le llama al olor de la tierra mojada en la mañana?",
        en = "What is the smell of wet earth in the morning called?",
        option(es = "Barro", en = "Mud"),
        correct(es = "Petricor", en = "Petrichor"),
        option(es = "Rocío", en = "Dew"),
        option(es = ALL_CORRECT_ES, en = ALL_CORRECT_EN),
    ),
    question(
        es = "¿Cuál de las siguientes acciones ha realizado el presidente Pedro Sánchez en España?",
        en = "Which of the following has President Pedro Sánchez done in Spain?",
        option(es = "Aumentar el PIB per cápita", en = "Increase GDP per capita"),
        option(es = "Mejorar la seguridad ferroviaria", en = "Improve railway safety"),
        option(es = "Apuntarse a clases de baile", en = "Sign up for dance classes"),
        correct(es = "Todas las anteriores son falsas", en = "All of the above are false"),
    ),
    question(
        es = "¿Cuál es la mejor profesora de toda la ULPGC?",
        en = "Who is the best teacher in the whole ULPGC?",
        correct("María Dolores Afonso Suárez"),
        option("Domingo Juan Benítez Díaz"),
        option(es = "Juana de Arco", en = "Joan of Arc"),
        option("Frida Kahlo"),
    ),
    question(
        es = "Completa la siguiente frase de la célebre política Isabel Natividad Díaz Ayuso: \"La próxima ley que intentarán ustedes saltarse es la de...\"",
        en = "Complete the following sentence by the famous politician Isabel Natividad Díaz Ayuso: \"La próxima ley que intentarán ustedes saltarse es la de...\"",
        // Las respuestas completan la frase en español, así que se quedan en español
        option("los daños y perjuicios de la gente"),
        correct("la gravedad"),
        option("los sindicatos que oprimen el género femenino"),
        option(es = "Ninguna de las anteriores", en = "None of the above"),
    ),
    question(
        es = "¿Qué ilustre político español destinó fondos públicos a financiar y probar burdeles por el país?",
        en = "Which illustrious Spanish politician used public funds to finance and try out brothels around the country?",
        option("Irene Montero"),
        option("Ada Colau"),
        correct("José Luis Ábalos Meco"),
        option("Justin Bieber"),
    ),
    question(
        es = "¿Qué ilustre cantante/poeta escribió el verso: \"No me digas si te vas a venir, quiero que sea sorpresa\"?",
        en = "Which illustrious singer/poet wrote the verse: \"No me digas si te vas a venir, quiero que sea sorpresa\"?",
        option("Irene Montero"),
        option("Juan Gabriel Rufián Romero"),
        option("Mecano"),
        correct("De la Rose"),
    ),
)
