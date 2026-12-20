package org.tauasa.apps.morse

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

// The cases from the Java version's MorseConverterTest, then a few more.
class MorseConverterTest {

    private fun encodeError(text: String) = assertFailsWith<MorseException> { MorseConverter.encode(text) }.message
    private fun decodeError(morse: String) = assertFailsWith<MorseException> { MorseConverter.decode(morse) }.message

    @Test fun encodesSingleLetter() = assertEquals(".-", MorseConverter.encode("A"))
    @Test fun encodesWord() = assertEquals("... --- ...", MorseConverter.encode("SOS"))
    @Test fun encodesMultipleWords() = assertEquals(".... .. / - .... . .-. .", MorseConverter.encode("HI THERE"))
    @Test fun encodesLowerCase() = assertEquals(".-", MorseConverter.encode("a"))
    @Test fun encodesDigits() = assertEquals(".---- ..--- ...--", MorseConverter.encode("123"))
    @Test fun encodesPunctuation() = assertEquals(".-.-.-", MorseConverter.encode("."))

    @Test fun refusesAnUnsupportedCharacterNamingWhereItIs() =
        assertEquals("Unsupported character: '#' (position 1 in word \"#WORLD\").", encodeError("Hello #World"))

    @Test fun refusesBlankText() = assertEquals("Input text must not be empty.", encodeError("   "))

    @Test fun decodesSingleCode() = assertEquals("A", MorseConverter.decode(".-"))
    @Test fun decodesWord() = assertEquals("SOS", MorseConverter.decode("... --- ..."))
    @Test fun decodesMultipleWords() = assertEquals("HI THERE", MorseConverter.decode(".... .. / - .... . .-. ."))
    @Test fun decodesDigits() = assertEquals("123", MorseConverter.decode(".---- ..--- ...--"))
    @Test fun refusesAnUnknownCode() = assertEquals("Unknown Morse sequence: '..---.'.", decodeError("..---."))
    @Test fun refusesBlankMorse() = assertEquals("Input Morse code must not be empty.", decodeError(""))

    @Test fun roundTripSimple() = assertEquals("HELLO WORLD", MorseConverter.decode(MorseConverter.encode("HELLO WORLD")))

    @Test fun roundTripWithDigits() =
        assertEquals("MEETING AT 3PM", MorseConverter.decode(MorseConverter.encode("MEETING AT 3PM")))

    @Test fun treatsAnyWhitespaceBetweenWordsAsOneBreak() =
        assertEquals("- .-- --- / .-- --- .-. -.. ...", MorseConverter.encode("  two\t\n words  "))

    @Test fun ignoresExtraSpacesInMorse() = assertEquals("SOS I", MorseConverter.decode("  ...   ---   ...  /  ..  "))

    @Test fun namesALetterOutsideTheTable() =
        assertEquals("Unsupported character: 'Ñ' (position 1 in word \"Ñ\").", encodeError("ñ"))

    @Test fun countsACharacterOutsideSixteenBitsAsOne() =
        assertEquals("Unsupported character: '\uD83D\uDCE1' (position 2 in word \"A\uD83D\uDCE1\").", encodeError("a\uD83D\uDCE1"))

    @Test fun hasFortyFiveCharactersEachWithItsOwnCode() {
        val map = MorseConverter.encodeMap
        assertEquals(45, map.size)
        assertEquals(45, map.values.toSet().size)
        map.forEach { (character, code) -> assertEquals(character, MorseConverter.decode(code)) }
    }
}
