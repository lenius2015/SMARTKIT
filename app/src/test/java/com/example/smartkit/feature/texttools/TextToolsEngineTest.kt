package com.example.smartkit.feature.texttools

import org.junit.Assert.assertEquals
import org.junit.Test

class TextToolsEngineTest {

    @Test
    fun testCountWords() {
        assertEquals(0, TextToolsEngine.countWords(""))
        assertEquals(0, TextToolsEngine.countWords("   "))
        assertEquals(1, TextToolsEngine.countWords("Hello"))
        assertEquals(4, TextToolsEngine.countWords("Hello world from SmartKit"))
        assertEquals(4, TextToolsEngine.countWords("   Hello   world   from   SmartKit   "))
    }

    @Test
    fun testCountCharacters() {
        assertEquals(0, TextToolsEngine.countCharacters(""))
        assertEquals(5, TextToolsEngine.countCharacters("Hello"))
        assertEquals(12, TextToolsEngine.countCharacters("Hello world!"))
    }

    @Test
    fun testCountCharactersNoSpaces() {
        assertEquals(0, TextToolsEngine.countCharactersNoSpaces(""))
        assertEquals(5, TextToolsEngine.countCharactersNoSpaces("Hello"))
        assertEquals(10, TextToolsEngine.countCharactersNoSpaces("Hello world"))
        assertEquals(5, TextToolsEngine.countCharactersNoSpaces("   Hello   "))
    }

    @Test
    fun testToUppercase() {
        assertEquals("", TextToolsEngine.toUppercase(""))
        assertEquals("HELLO WORLD!", TextToolsEngine.toUppercase("Hello World!"))
    }

    @Test
    fun testLowercase() {
        assertEquals("", TextToolsEngine.toLowercase(""))
        assertEquals("hello world!", TextToolsEngine.toLowercase("Hello World!"))
    }

    @Test
    fun testRemoveExtraSpaces() {
        assertEquals("", TextToolsEngine.removeExtraSpaces(""))
        assertEquals("", TextToolsEngine.removeExtraSpaces("   "))
        assertEquals("Hello world from SmartKit", TextToolsEngine.removeExtraSpaces("  Hello   world    from   SmartKit  "))
    }
}
