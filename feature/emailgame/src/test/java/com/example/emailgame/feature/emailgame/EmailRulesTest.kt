package com.example.emailgame.feature.emailgame

import com.example.emailgame.feature.emailgame.rules.ALL_RULES
import com.example.emailgame.feature.emailgame.rules.RuleHasAt
import com.example.emailgame.feature.emailgame.rules.RuleMinLength
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests: pequeños programas que comprueban que las reglas funcionan.
// Se ejecutan con el botón verde ▶ que aparece junto a cada @Test.
class EmailRulesTest {

    @Test
    fun minLength_funciona() {
        assertFalse(RuleMinLength.isValid("abc"))
        assertTrue(RuleMinLength.isValid("abcdefgh"))
    }

    @Test
    fun hasAt_exigeUnaSolaArroba() {
        assertFalse(RuleHasAt.isValid("sinArroba"))
        assertTrue(RuleHasAt.isValid("hola@mail"))
        assertFalse(RuleHasAt.isValid("a@b@c"))
    }

    @Test
    fun noHayIdsRepetidos() {
        val ids = ALL_RULES.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }
}
