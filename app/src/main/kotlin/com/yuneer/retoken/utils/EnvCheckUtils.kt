package com.yuneer.retoken.utils

import java.io.IOException
import java.util.concurrent.TimeUnit

object EnvCheckUtils {

    fun check() {
        ensureAwsCliInstalled()
    }

    /**
     * Verifies that the AWS CLI is installed and accessible via the system PATH.
     *
     * @throws IllegalStateException if the 'aws' command is missing, times out,
     *         or returns a non-zero exit code.
     */
    private fun ensureAwsCliInstalled() {
        val process = try {
            ProcessBuilder("aws", "--version")
                .redirectErrorStream(true)
                .start()
        } catch (_: IOException) {
            throw IllegalStateException("AWS CLI not found. Please install AWS CLI and make sure `aws` is in PATH.")
        }

        if (!process.waitFor(3, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            throw IllegalStateException("Timed out while checking AWS CLI.")
        }

        if (process.exitValue() != 0) {
            throw IllegalStateException("AWS CLI check failed. Please verify `aws --version` works.")
        }
    }

}