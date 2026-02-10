package com.example.android.feature.support

import kotlinx.serialization.Serializable

@Serializable
data class TicketReplyRequest(
    val message: String
)
