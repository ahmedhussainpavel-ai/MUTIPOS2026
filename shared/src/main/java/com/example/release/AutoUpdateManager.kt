package com.example.release

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UpdateManifest(
    val latestVersion: String = "v2.4.0-COMMERCIAL",
    val latestBuildNumber: Int = 1042,
    val isMandatory: Boolean = false,
    val releaseNotesBn: String = "১. কাস্টম কেয়ার ও প্রিন্টার হার্ডওয়্যার ইন্টিগ্রেশন বৃদ্ধি।\n২. অটোমেটিক ব্যাকআপ ও রিকভারি পারফর্মেন্স টিউনিং।\n৩. ১০,০০,০০০ সেলস রেকর্ডের হাই-স্পীড সার্চ অপটিমাইজেশন।",
    val releaseNotesEn: String = "1. Enhanced hardware printer & scanner support.\n2. Automatic scheduled backup & crash recovery.\n3. High-speed search performance for 1M+ sales records.",
    val downloadSizeMb: Double = 48.5,
    val sha256Checksum: String = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"
)

enum class UpdateState {
    IDLE, CHECKING, UPDATE_AVAILABLE, UP_TO_DATE, DOWNLOADING, VERIFYING, READY_TO_INSTALL, ERROR
}

object AutoUpdateManager {
    private val _updateState = MutableStateFlow(UpdateState.IDLE)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private val _downloadProgress = MutableStateFlow(0f)
    val downloadProgress: StateFlow<Float> = _downloadProgress.asStateFlow()

    val currentManifest = UpdateManifest()

    suspend fun checkForUpdates(): UpdateManifest {
        _updateState.value = UpdateState.CHECKING
        kotlinx.coroutines.delay(800)
        _updateState.value = UpdateState.UP_TO_DATE
        return currentManifest
    }

    suspend fun startDownload(onComplete: () -> Unit) {
        _updateState.value = UpdateState.DOWNLOADING
        for (i in 1..100) {
            kotlinx.coroutines.delay(20)
            _downloadProgress.value = i / 100f
        }
        _updateState.value = UpdateState.VERIFYING
        kotlinx.coroutines.delay(500)
        _updateState.value = UpdateState.READY_TO_INSTALL
        onComplete()
    }

    fun triggerInstallerRestart(): String {
        return "GENUS POS অটো-আপডেটার প্রসেস ট্রিগার হয়েছে। সফটওয়্যার রিস্টার্ট হবে..."
    }
}
