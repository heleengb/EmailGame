package com.ulpgc.EmailGame.model.repository

// Nombres de las colecciones de Firestore, en un solo sitio para no equivocarse.
internal const val USERS = "users"
internal const val FRIENDS = "friends"
internal const val LEADERBOARDS = "leaderboards" // leaderboards/{gameId}/players/{uid}
internal const val PLAYERS = "players"
internal const val FRIEND_REQUESTS = "friendRequests" // solicitudes de amistad pendientes
internal const val COUNTRY_PHOTOS = "countryPhotos" // retos del juego del email
internal const val RIDDLES = "riddles"
internal const val CHESS_PUZZLES = "chessPuzzles"
internal const val SONG_LYRICS = "songLyrics"
internal const val SERIES = "series"
internal const val TRIVIA_QUESTIONS = "triviaQuestions" // preguntas del Trivial (editables desde la consola)
