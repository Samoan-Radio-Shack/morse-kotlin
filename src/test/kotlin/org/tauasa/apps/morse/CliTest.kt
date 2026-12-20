package org.tauasa.apps.morse

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CliTest {

    private data class Result(val code: Int, val out: String, val err: String, val played: List<String>)

    private fun run(vararg args: String): Result {
        val out = ByteArrayOutputStream()
        val err = ByteArrayOutputStream()
        val played = mutableListOf<String>()
        val code = Cli.run(args.toList(), PrintStream(out, true, Charsets.UTF_8), PrintStream(err, true, Charsets.UTF_8)) {
            played += it
        }
        return Result(code, out.toString(Charsets.UTF_8), err.toString(Charsets.UTF_8), played)
    }

    @Test fun encodePrintsTheJavaVersionsFrameWithTheWordsJoined() {
        val result = run("encode", "Hello", "World")
        assertEquals(0, result.code)
        assertEquals(
            """
            ┌─ Input (Text) ────────────────────────────────────────
            │  Hello World
            ├─ Output (Morse) ──────────────────────────────────────
            │  .... . .-.. .-.. --- / .-- --- .-. .-.. -..
            └────────────────────────────────────────────────────────

            """.trimIndent(),
            result.out,
        )
        assertEquals("", result.err)
    }

    @Test fun decodeIsNotCaseSensitiveAndPlaysTheInputAsTyped() {
        val result = run("DECODE", "-- --- .-. ... .", "--play")
        assertEquals(0, result.code)
        assertEquals(
            """
            ┌─ Input (Morse) ───────────────────────────────────────
            │  -- --- .-. ... .
            ├─ Output (Text) ───────────────────────────────────────
            │  MORSE
            └────────────────────────────────────────────────────────

            ♪ Playing Morse tones...
            ♪ Done.

            """.trimIndent(),
            result.out,
        )
        assertEquals(listOf("-- --- .-. ... ."), result.played)
    }

    @Test fun encodePlaysTheMorse() = assertEquals(listOf("... --- ..."), run("encode", "--play", "sos").played)
    @Test fun withoutPlayNothingPlays() = assertEquals(emptyList(), run("encode", "sos").played)

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        quoteCharacter = '`',
        textBlock = """
        decode;..---.     | ERROR: Unknown Morse sequence: '..---.'.
        encode;ab#        | ERROR: Unsupported character: '#' (position 3 in word "AB#").
        translate;x       | ERROR: Unknown command: 'translate'. Expected 'encode' or 'decode'.
        gui               | ERROR: morse-kotlin has no GUI. Use 'encode' or 'decode'.
        encode;--play     | ERROR: No input provided.""",
    )
    fun failuresPrintOnlyTheErrorAndExit1(args: String, message: String) {
        val result = run(*args.split(';').toTypedArray())
        assertEquals(1, result.code)
        assertEquals("", result.out)
        assertEquals("$message\n", result.err)
        assertEquals(emptyList(), result.played)
    }

    @Test fun noCommandPointsAtHelp() {
        val result = run()
        assertEquals(1, result.code)
        assertEquals("ERROR: No command specified.\n", result.err)
        assertEquals("Run with --help for usage information.\n", result.out)
    }

    @ParameterizedTest
    @ValueSource(strings = ["--help", "-h", "encode;--help;x"])
    fun helpPrintsTheUsage(args: String) {
        val result = run(*args.split(';').toTypedArray())
        assertEquals(0, result.code)
        assertTrue("USAGE:\n  morse <command> [options] <input>\n" in result.out)
    }
}
