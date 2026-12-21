package com.example.spenddo.presentation.common

/** Shared settings for ViewModel state and effect flows. */
object FlowDefaults {
    /** Keeps upstream flows alive across configuration changes when used with `SharingStarted.WhileSubscribed`. */
    const val STOP_TIMEOUT_MS = 5_000L
}
