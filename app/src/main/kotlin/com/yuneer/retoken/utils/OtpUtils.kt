package com.yuneer.retoken.utils

import com.bastiaanjansen.otp.TOTPGenerator
import com.yuneer.retoken.models.CliArgs
import java.util.Locale

object OtpUtils {

    fun getOtp(cliArgs: CliArgs): String {
        val secret = requireNotNull(cliArgs.mfaSecret) {
            "Missing required argument: --mfa-secret"
        }.replace(" ", "").uppercase(Locale.US)

        return TOTPGenerator.Builder(secret).build().now()
    }

}
