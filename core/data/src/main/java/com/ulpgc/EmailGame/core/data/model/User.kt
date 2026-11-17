package com.ulpgc.EmailGame.core.data.model

/** Un usuario de la app. Se guarda en Firestore en users/{uid}. */
data class User(
    val uid: String,
    val name: String,
    val email: String,
)
