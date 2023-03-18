package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.Serializable

@Serializable
data class RealtimeProxyBody(
    val requests: List<RealtimeRequest>
)

@Serializable
data class RealtimeRequest(
    val mode: String,
    val id: String,
    val operator: String
)