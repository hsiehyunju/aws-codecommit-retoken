package com.yuneer.retoken.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AwsStsSessionResponse(
    @SerialName("Credentials")
    val credentials: AwsStsCredentials
)

@Serializable
data class AwsStsCredentials(
    @SerialName("AccessKeyId")
    val accessKeyId: String,

    @SerialName("SecretAccessKey")
    val secretAccessKey: String,

    @SerialName("SessionToken")
    val sessionToken: String,

    @SerialName("Expiration")
    val expiration: String
)

