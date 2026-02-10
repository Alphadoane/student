package com.example.android.feature.support

import kotlinx.serialization.Serializable

@Serializable
data class UpdateTicketStatusRequest(
    val status: String
)
