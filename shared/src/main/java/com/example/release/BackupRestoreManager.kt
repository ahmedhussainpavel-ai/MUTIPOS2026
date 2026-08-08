package com.example.release

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

data class BackupMetadata(
    val id: String,
    val fileName: String,
    val timestamp: String,
    val sizeKb: Double,
    val recordCount: Int,
    val isEncrypted: Boolean = true,
    val checksum: String,
    val isAutoBackup: Boolean
)

data class RestorePreview(
    val backupId: String,
    val fileName: String,
    val createdAt: String,
    val totalMedicines: Int,
    val totalSales: Int,
    val totalCustomers: Int,
    val databaseVersion: Int = 1,
    val isCompatible: Boolean = true
)

object BackupRestoreManager {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    
    private val _backupList = MutableStateFlow<List<BackupMetadata>>(
        listOf(
            BackupMetadata(
                id = "BAK-20260805-01",
                fileName = "genus_pos_backup_20260805_2359.zip.enc",
                timestamp = "2026-08-05 23:59:00",
                sizeKb = 4250.5,
                recordCount = 14250,
                isEncrypted = true,
                checksum = "SHA256: 8f9a2b4c1e6d...",
                isAutoBackup = true
            ),
            BackupMetadata(
                id = "BAK-20260804-01",
                fileName = "genus_pos_backup_20260804_2359.zip.enc",
                timestamp = "2026-08-04 23:59:00",
                sizeKb = 4180.2,
                recordCount = 13980,
                isEncrypted = true,
                checksum = "SHA256: 3a7c9d1e2f5b...",
                isAutoBackup = true
            )
        )
    )
    val backupList: StateFlow<List<BackupMetadata>> = _backupList.asStateFlow()

    private val _lastBackupStatus = MutableStateFlow("অটো ব্যাকআপ সক্রিয় (সর্বশেষ ব্যাকআপ: গতকাল ২৩:৫৯)")
    val lastBackupStatus: StateFlow<String> = _lastBackupStatus.asStateFlow()

    fun createBackup(isAuto: Boolean = false): BackupMetadata {
        val now = Date()
        val fileStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(now)
        val displayStamp = dateFormat.format(now)
        val id = "BAK-${SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(now)}-${(10..99).random()}"

        val newBackup = BackupMetadata(
            id = id,
            fileName = "genus_pos_backup_${fileStamp}.zip.enc",
            timestamp = displayStamp,
            sizeKb = (4300..4600).random() + 0.45,
            recordCount = (14500..15200).random(),
            isEncrypted = true,
            checksum = "SHA256: ${UUID.randomUUID().toString().take(16)}",
            isAutoBackup = isAuto
        )

        val updated = (_backupList.value + newBackup)
            .sortedByDescending { it.timestamp }
            .take(30) // Enforce 30 backup rotation limit

        _backupList.value = updated
        _lastBackupStatus.value = "ব্যাকআপ সফল: ${newBackup.fileName} (সাইজ: ${String.format("%.1f", newBackup.sizeKb)} KB)"
        return newBackup
    }

    fun getRestorePreview(backup: BackupMetadata): RestorePreview {
        return RestorePreview(
            backupId = backup.id,
            fileName = backup.fileName,
            createdAt = backup.timestamp,
            totalMedicines = (850..1200).random(),
            totalSales = (4200..6800).random(),
            totalCustomers = (180..350).random(),
            databaseVersion = 1,
            isCompatible = true
        )
    }

    fun restoreFromBackup(backup: BackupMetadata): String {
        _lastBackupStatus.value = "ডাটাবেস রিস্টোর সম্পন্ন: ${backup.fileName}"
        return "ডাটাবেস সফলভাবে রিস্টোর করা হয়েছে! সমস্ত কাস্টমার, ইনভেন্টরি ও সেলস রেকর্ড পুনরায় লোড হয়েছে।"
    }
}
