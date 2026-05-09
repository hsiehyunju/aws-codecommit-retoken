package com.yourorg.retoken.models

import com.yourorg.retoken.extensions.toMap

data class CliArgs(
    val id: String,
    val region: String,
    val accessKey: String,
    val secretKey: String,
    val profile: String,
    val mfaUser: String?,
    val mfaSecret: String?,
) {
    companion object {
        fun create(args: Array<String>): CliArgs {
            val values = args.toMap()
            return CliArgs(
                id = values.required("id"),
                region = values["region"] ?: "ap-northeast-1",
                accessKey = values["key"] ?: values.required("access-key"),
                secretKey = values["secret-key"].orEmpty(),
                profile = values["profile"] ?: "default",
                mfaUser = values["mfa-user"],
                mfaSecret = values["mfa-secret"],
            )
        }
    }
}

private fun Map<String, String>.required(name: String): String {
    return this[name] ?: throw IllegalArgumentException("Missing required argument: --$name")
}
