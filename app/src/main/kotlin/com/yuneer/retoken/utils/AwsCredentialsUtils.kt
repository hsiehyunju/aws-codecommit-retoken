package com.yuneer.retoken.utils

import com.yuneer.retoken.extensions.orFalse
import com.yuneer.retoken.models.AwsStsCredentials
import com.yuneer.retoken.models.AwsStsSessionResponse
import com.yuneer.retoken.models.CliArgs
import kotlinx.serialization.json.Json

object AwsCredentialsUtils {

    fun useOTP(cliArgs: CliArgs): Boolean = with(cliArgs) {
        mfaUser?.isNotBlank().orFalse() && mfaSecret?.isNotBlank().orFalse()
    }

    private val json = Json { ignoreUnknownKeys = true }

    fun getAwsCredentials(cliArgs: CliArgs): String {

        setAwsConfigure(cliArgs = cliArgs)
        CommandUtils.run(
            "aws", "configure", "set",
            "region", cliArgs.region,
            "--profile", cliArgs.profile
        )

        val credentials = mutableListOf(
            "aws", "sts", "get-session-token",
            "--duration-seconds", "86400", // 24 hour
            "--profile", cliArgs.profile,
            "--output", "json"
        ).apply {
            if (useOTP(cliArgs)) {
                val otp = OtpUtils.getOtp(cliArgs)
                addAll(
                    listOf(
                        "--serial-number", "arn:aws:iam::${cliArgs.id}:mfa/${cliArgs.mfaUser}",
                        "--token-code", otp,
                    )
                )
            }
        }

        val response = CommandUtils.run(*credentials.toTypedArray()).let {
            json.decodeFromString<AwsStsSessionResponse>(it)
        }

        val tmpProfileName = cliArgs.getProfile(isTemporaryCredentials = true)
        setAwsTemporaryConfigure(cliArgs, tmpProfileName, response.credentials)
        configureGitCredentialHelper(profileName = tmpProfileName)

        return response.credentials.toString()
    }

    private fun configureGitCredentialHelper(profileName: String) {

        runCatching {
            CommandUtils.run(
                "git", "config", "--global",
                "--unset-all", "credential.helper"
            )
        }

        CommandUtils.run(
            "git", "config", "--global",
            "--add", "credential.helper", ""
        )

        CommandUtils.run(
            "git", "config", "--global",
            "--add",
            "credential.helper",
            "!aws codecommit credential-helper --profile $profileName \$@"
        )

        CommandUtils.run(
            "git", "config", "--global",
            "credential.UseHttpPath",
            "true"
        )
    }

    private fun setAwsTemporaryConfigure(
        cliArgs: CliArgs,
        profileName: String,
        credentials: AwsStsCredentials
    ) {
        CommandUtils.run(
            "aws", "configure", "set",
            "aws_access_key_id", credentials.accessKeyId,
            "--profile", profileName
        )

        CommandUtils.run(
            "aws", "configure", "set",
            "aws_secret_access_key", credentials.secretAccessKey,
            "--profile", profileName
        )

        CommandUtils.run(
            "aws", "configure", "set",
            "aws_session_token", credentials.sessionToken,
            "--profile", profileName
        )

        CommandUtils.run(
            "aws", "configure", "set",
            "region", cliArgs.region,
            "--profile", profileName
        )
    }

    private fun setAwsConfigure(cliArgs: CliArgs, isTemporaryCredentials: Boolean = false) {
        CommandUtils.run(
            "aws", "configure", "set",
            "aws_access_key_id", cliArgs.accessKey,
            "--profile", cliArgs.getProfile(isTemporaryCredentials)
        )

        CommandUtils.run(
            "aws", "configure", "set",
            "aws_secret_access_key", cliArgs.secretKey,
            "--profile", cliArgs.getProfile(isTemporaryCredentials)
        )
    }
}
