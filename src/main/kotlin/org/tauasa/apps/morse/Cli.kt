package org.tauasa.apps.morse

import java.io.PrintStream

/** The command line: reads the arguments, prints the frame or an error, and returns the exit code. */
object Cli {

    private const val WIDTH = 56

    private val HELP = """
        ╔══════════════════════════════════════════════════╗
        ║           Morse Code Converter v1.0.0            ║
        ╚══════════════════════════════════════════════════╝

        USAGE:
          morse <command> [options] <input>

        COMMANDS:
          encode    Convert plain text to Morse code
          decode    Convert Morse code to plain text

        OPTIONS:
          --play    Play audio tones while printing output
          --help    Show this help message

        MORSE FORMAT:
          . = dot      - = dash
          (space)  = letter separator
          /        = word separator

        EXAMPLES:
          morse encode "Hello World"
          morse encode --play "SOS"
          morse decode "... --- ..."
          morse decode --play ".... . .-.. .-.. --- / .-- --- .-. .-.. -.."

        SUPPORTED CHARACTERS:
          A-Z, 0-9, and punctuation: . , ? ! - / @ ( )

    """.trimIndent()

    /**
     * Runs the command with these arguments. [play] plays a Morse string; the tests pass one that plays
     * nothing.
     */
    fun run(
        args: List<String>,
        out: PrintStream,
        err: PrintStream,
        play: (String) -> Unit = { MorsePlayer.play(it) { warning -> err.print("$warning\n") } },
    ): Int {
        fun error(message: String): Int {
            out.flush()
            err.print("ERROR: $message\n")
            err.flush()
            return 1
        }

        if (args.isEmpty()) {
            val code = error("No command specified.")
            out.print("Run with --help for usage information.\n")
            return code
        }
        if (args[0] == "--help" || args[0] == "-h") {
            out.print(HELP)
            return 0
        }

        val command = args[0].lowercase()
        if (command == "gui") return error("morse-kotlin has no GUI. Use 'encode' or 'decode'.")
        if (command != "encode" && command != "decode") {
            return error("Unknown command: '${args[0]}'. Expected 'encode' or 'decode'.")
        }

        var wantsPlay = false
        val words = mutableListOf<String>()
        for (arg in args.drop(1)) {
            when (arg) {
                "--play" -> wantsPlay = true
                "--help" -> {
                    out.print(HELP)
                    return 0
                }
                else -> words += arg
            }
        }
        val input = words.joinToString(" ").trim()
        if (input.isEmpty()) return error("No input provided.")

        val encoding = command == "encode"
        val result = try {
            if (encoding) MorseConverter.encode(input) else MorseConverter.decode(input)
        } catch (e: MorseException) {
            return error(e.message!!)
        }

        rule(out, "┌─ Input (${if (encoding) "Text" else "Morse"}) ")
        out.print("│  $input\n")
        rule(out, "├─ Output (${if (encoding) "Morse" else "Text"}) ")
        out.print("│  $result\n")
        out.print("└" + "─".repeat(WIDTH) + "\n")

        if (wantsPlay) {
            out.print("\n♪ Playing Morse tones...\n")
            out.flush()
            play(if (encoding) result else input)
            out.print("♪ Done.\n")
        }
        out.flush()
        return 0
    }

    // A heading line, filled with rules to the Java version's width.
    private fun rule(out: PrintStream, heading: String) = out.print(heading + "─".repeat(WIDTH - heading.length) + "\n")
}
