package com.ulpgc.EmailGame.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UserTest {

    @Test
    fun cleanName_quitaEspaciosDeLosLados() {
        assertEquals("Luna", User.cleanName("  Luna  "))
    }

    @Test
    fun isValidName_aceptaEntre4y16Caracteres() {
        assertTrue(User.isValidName("Luna"))
        assertTrue(User.isValidName("a".repeat(16)))
    }

    @Test
    fun isValidName_rechazaDemasiadoCortoOLargo() {
        assertFalse(User.isValidName(""))
        assertFalse(User.isValidName("Leo"))
        assertFalse(User.isValidName("a".repeat(17)))
    }

    @Test
    fun publicId_usaLos8PrimerosCaracteresEnMayusculas() {
        assertEquals("EG-ABCD1234", User("abcd1234xyz", "Luna", "luna@test.com").publicId)
    }
}
