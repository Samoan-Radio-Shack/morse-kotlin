// morse: converts text to Morse code and back, and can play it as tones.
// A command-line port of https://github.com/Samoan-Radio-Shack/morse.
package org.tauasa.apps.morse

import java.io.FileDescriptor
import java.io.FileOutputStream
import java.io.PrintStream
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    // UTF-8 whatever the system's own encoding is, so the frame prints the same everywhere.
    val out = PrintStream(FileOutputStream(FileDescriptor.out), false, Charsets.UTF_8)
    val err = PrintStream(FileOutputStream(FileDescriptor.err), true, Charsets.UTF_8)
    val code = Cli.run(args.toList(), out, err)
    out.flush()
    exitProcess(code)
}
