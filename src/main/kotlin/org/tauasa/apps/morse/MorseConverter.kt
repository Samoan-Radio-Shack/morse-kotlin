package org.tauasa.apps.morse

/** Input that can't be encoded or decoded. The message is what the user sees. */
class MorseException(message: String) : IllegalArgumentException(message)

/**
 * Converts text to Morse code and back. Letters are separated by one space, words by " / ".
 * A port of org.tauasa.apps.morse.MorseConverter.
 */
object MorseConverter {

    private val table = listOf(
        // Letters
        "A" to ".-", "B" to "-...", "C" to "-.-.", "D" to "-..",
        "E" to ".", "F" to "..-.", "G" to "--.", "H" to "....",
        "I" to "..", "J" to ".---", "K" to "-.-", "L" to ".-..",
        "M" to "--", "N" to "-.", "O" to "---", "P" to ".--.",
        "Q" to "--.-", "R" to ".-.", "S" to "...", "T" to "-",
        "U" to "..-", "V" to "...-", "W" to ".--", "X" to "-..-",
        "Y" to "-.--", "Z" to "--..",
        // Digits
        "0" to "-----", "1" to ".----", "2" to "..---", "3" to "...--",
        "4" to "....-", "5" to ".....", "6" to "-....", "7" to "--...",
        "8" to "---..", "9" to "----.",
        // Punctuation
        "." to ".-.-.-", "," to "--..--", "?" to "..--..",
        "!" to "-.-.--", "-" to "-....-", "/" to "-..-.",
        "@" to ".--.-.", "(" to "-.--.", ")" to "-.--.-",
    )

    private val encoding = table.toMap()
    private val decoding = table.associate { (character, code) -> code to character }
    private val whitespace = Regex("\\s+")
    private val spaces = Regex(" {2,}")

    /** A copy of the table, character to code. */
    val encodeMap: Map<String, String> get() = encoding.toMap()

    /**
     * Encodes plain text. Case doesn't matter, and any run of whitespace is one word break.
     *
     * @throws MorseException for blank text, or a character with no code
     */
    fun encode(text: String?): String {
        if (text.isNullOrBlank()) throw MorseException("Input text must not be empty.")

        return text.trim().uppercase().split(whitespace).joinToString(" / ") { word ->
            // A code point at a time, so a character outside the 16-bit range is one character.
            val characters = word.codePoints().toArray().map { String(Character.toChars(it)) }
            characters.mapIndexed { index, character ->
                encoding[character] ?: throw MorseException(
                    "Unsupported character: '$character' (position ${index + 1} in word \"$word\")."
                )
            }.joinToString(" ")
        }
    }

    /**
     * Decodes Morse code: '.' and '-', one space between letters, " / " between words.
     *
     * @throws MorseException for blank input, or a sequence with no character
     */
    fun decode(morse: String?): String {
        if (morse.isNullOrBlank()) throw MorseException("Input Morse code must not be empty.")

        return morse.trim().replace(spaces, " ").split(" / ").joinToString(" ") { word ->
            word.trim().split(" ").filter { it.isNotEmpty() }.joinToString("") { code ->
                decoding[code] ?: throw MorseException("Unknown Morse sequence: '$code'.")
            }
        }
    }
}
