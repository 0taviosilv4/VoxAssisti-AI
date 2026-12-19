package br.voxassist.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TextUtilsTest {

    @Test
    void prefixOfLastWord() {
        assertEquals("mundo", TextUtils.currentWordPrefix("olá mundo", 9));
    }

    @Test
    void emptyPrefixAfterSpace() {
        assertEquals("", TextUtils.currentWordPrefix("olá ", 4));
    }

    @Test
    void prefixInMiddleOfText() {
        assertEquals("bom", TextUtils.currentWordPrefix("bom dia", 3));
        assertEquals(0, TextUtils.currentWordStart("bom dia", 3));
        assertEquals(4, TextUtils.currentWordStart("bom dia", 7));
    }

    @Test
    void accentedLettersCountAsLetters() {
        assertEquals("coração", TextUtils.currentWordPrefix("meu coração", 11));
    }

    @Test
    void caretOutOfRangeIsSafe() {
        assertEquals("oi", TextUtils.currentWordPrefix("oi", 99));
        assertEquals("", TextUtils.currentWordPrefix("oi", -5));
    }

    @Test
    void abbreviateShortensLongText() {
        assertEquals("abc", TextUtils.abbreviate("  abc ", 10));
        assertEquals("abcd…", TextUtils.abbreviate("abcdefghij", 5));
    }
}
