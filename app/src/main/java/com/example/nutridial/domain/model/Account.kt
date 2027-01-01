package com.example.nutridial.domain.model

/** An account that exists on this device only. */
data class Account(
    val id: Long,
    val username: String,
    /** False until the user has filled in or skipped the data page shown after registering. */
    val hasFinishedSetup: Boolean
)
