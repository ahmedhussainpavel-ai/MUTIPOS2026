package com.example.release

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RecoveredSession(
    val lastActiveTime: String = "2026-08-06 01:45:10",
    val customerName: String = "Walk-in Customer / সাধারণ গ্রাহক",
    val itemCount: Int = 3,
    val pendingTotal: Double = 640.0,
    val itemsSummary: List<String> = listOf("Napa Extra 500mg x 2", "Seclo 20mg Capsule x 1", "Sergel 20mg x 1")
)

object CrashRecoveryEngine {
    private val _hasPendingRecovery = MutableStateFlow(true)
    val hasPendingRecovery: StateFlow<Boolean> = _hasPendingRecovery.asStateFlow()

    private val _recoveredSession = MutableStateFlow(RecoveredSession())
    val recoveredSession: StateFlow<RecoveredSession> = _recoveredSession.asStateFlow()

    fun dismissRecovery() {
        _hasPendingRecovery.value = false
    }

    fun restoreSession(): RecoveredSession {
        _hasPendingRecovery.value = false
        return _recoveredSession.value
    }
}
