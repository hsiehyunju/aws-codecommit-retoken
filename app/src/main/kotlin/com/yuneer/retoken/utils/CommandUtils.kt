package com.yuneer.retoken.utils

object CommandUtils {

    fun run(vararg command: String): String {
        val process = ProcessBuilder(*command)
            .redirectErrorStream(true)
            .start()

        val output = process.inputStream.bufferedReader().readText()
        val exitCode = process.waitFor()

        if (exitCode != 0) {
            throw RuntimeException("Command failed: ${command.joinToString(" ")}\n$output")
        }

        return output
    }

}