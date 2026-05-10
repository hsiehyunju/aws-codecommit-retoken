package com.yuneer.retoken.models

import com.yuneer.retoken.extensions.toMap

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
                accessKey = values.required("access-key"),
                secretKey = values.required("secret-key"),
                profile = values["profile"] ?: "auto-profile",
                mfaUser = values["mfa-user"],
                mfaSecret = values["mfa-secret"],
            )
        }
    }

    fun getProfile(isTemporaryCredentials: Boolean): String = if (isTemporaryCredentials) "${profile}-tmp" else profile
}

private fun Map<String, String>.required(name: String): String {
    return this[name] ?: throw IllegalArgumentException("Missing required argument: --$name")
}
