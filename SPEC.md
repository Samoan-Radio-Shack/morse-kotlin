# SPEC: morse-kotlin

morse-kotlin is a command-line port of [morse](https://github.com/Samoan-Radio-Shack/morse), a Java app that converts text to Morse code and back and can play it as tones. This port has the Java version's command line and leaves out its GUI. It runs on macOS, Windows and Linux.

Status: draft, written 2026-12-20, from morse at `25d036e`.

## What it does

| Requirement | |
|---|---|
| R1 | `morse encode <text>` prints the text and its Morse code. |
| R2 | `morse decode <morse>` prints the Morse code and its text. |
| R3 | `--play`, anywhere after the command, also plays the Morse code as tones once the output is printed, and waits for them to end. |
| R4 | `--help` or `-h` as the command, or `--help` anywhere after it, prints the help and exits 0. |
| R5 | Every word after the command that isn't an option is joined with one space, then trimmed, to make the input. |
| R6 | The command is matched without regard to case: `ENCODE` works. Options are matched exactly. |
| R7 | Runs the same way on macOS, Windows and Linux, from the same source. |

## The table

45 characters, each with one code, and no two sharing a code:

- Letters A to Z, in either case. Lower case encodes as upper case, and decoding gives upper case.
- Digits 0 to 9.
- Punctuation `. , ? ! - / @ ( )`.

The codes are the Java version's (`MorseConverter.java`), which are the international ones.

## Encoding

1. Empty or blank text is refused: `Input text must not be empty.`
2. The text is trimmed and upper-cased, then split into words at each run of whitespace.
3. Each character becomes its code, with one space between codes, and words are joined with ` / `.
4. A character with no code is refused, naming it in upper case, its position in the word counting from 1, and the upper-cased word: `Unsupported character: '#' (position 1 in word "#WORLD").`

## Decoding

1. Empty or blank Morse is refused: `Input Morse code must not be empty.`
2. The Morse is trimmed, and any run of two or more spaces becomes one.
3. It's split into words at ` / `, each word into codes at single spaces, and an empty code is skipped.
4. Each code becomes its character, and words are joined with one space.
5. A code with no character is refused: `Unknown Morse sequence: '..---.'.`

## Output

Output and its frame are UTF-8, on every platform. The Windows console shows it as UTF-8 only when it's set to, as the next section says. Encoding `Hello World` prints:

```
┌─ Input (Text) ────────────────────────────────────────
│  Hello World
├─ Output (Morse) ──────────────────────────────────────
│  .... . .-.. .-.. --- / .-- --- .-. .-.. -..
└────────────────────────────────────────────────────────
```

Each heading line is filled with `─` to 56 characters, and the last line is `└` and 56 `─`, as the Java version prints them. With `--play`, it then prints an empty line, `♪ Playing Morse tones...`, plays the tones, and prints `♪ Done.`

## Errors

Each goes to standard error as `ERROR: <message>`, and the program exits 1.

| When | Message |
|---|---|
| No arguments | `No command specified.`, and `Run with --help for usage information.` on standard output |
| `gui` | `morse-kotlin has no GUI. Use 'encode' or 'decode'.` |
| Any other command | `Unknown command: '<as typed>'. Expected 'encode' or 'decode'.` |
| No input after the options | `No input provided.` |
| Encoding or decoding refuses the input | That message, from the two sections above |

**One change from the Java version:** it prints the input half of the frame before it finds an error, so a refused input leaves a half-drawn box on standard output. This port checks the input first and prints nothing on standard output when it fails.

## Tones

A 700 Hz sine wave at half of full scale, 16-bit mono at 44.1 kHz, about 20 words a minute:

| | ms |
|---|---|
| Dot | 60 |
| Dash | 180 |
| Gap between the dots and dashes of a letter | 60 |
| Gap between letters | 180 |
| Gap between words | 420 |

Each tone fades in over its first 10 ms and out over its last 10 ms, so it doesn't click. Playing what was decoded plays the input as typed.

When there's no way to play sound, it prints a warning starting `Warning:` on standard error, skips the tones, and still exits 0, as the Java version does.

## How this port does it

- **Kotlin on the JVM, Java 17 or later**, built with Maven into one jar, `target/morse.jar`, with Kotlin's standard library inside. The program needs nothing else; the tests use JUnit and `kotlin-test`.
- `MorseConverter.kt` encodes and decodes, `MorsePlayer.kt` makes and plays the tones, `Cli.kt` is the command line, and `Main.kt` hands it the console.
- **Sound:** through the Java Sound API, as the Java version plays it, which the JVM has on macOS, Windows and Linux. With no audio output it prints the Java version's warning and skips the sound.
- **Characters:** encoding reads the input a code point at a time, so a character outside the 16-bit range, such as an emoji, is one unsupported character.
- **Console:** output is UTF-8 whatever the system's own encoding. A JVM can't switch the Windows console to UTF-8 itself, so an older console that isn't using UTF-8 shows the frame wrongly until `chcp 65001` is run. Windows Terminal uses UTF-8 already.
- **Build and test:** `mvn package` runs the tests and builds the jar. The tests cover the converter's cases, the Java version's own included, the tones' length and timing, and the command line's output, errors and exit codes. CI runs them on macOS, Ubuntu and Windows. No test plays sound.

## Not in this port

- The GUI, and the `gui` command.
- A prebuilt download. Building it is in the README.
