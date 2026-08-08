package com.example.hardware

data class DrawerResult(
    val isSuccess: Boolean,
    val messageBn: String,
    val messageEn: String
)

interface CashDrawerService {
    suspend fun openDrawer(printerConfig: PrinterConfig): DrawerResult
    fun isConnected(): Boolean
}
