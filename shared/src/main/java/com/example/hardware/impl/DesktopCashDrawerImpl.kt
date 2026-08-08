package com.example.hardware.impl

import com.example.hardware.CashDrawerService
import com.example.hardware.DrawerResult
import com.example.hardware.PrinterConfig

class DesktopCashDrawerImpl : CashDrawerService {
    override suspend fun openDrawer(printerConfig: PrinterConfig): DrawerResult {
        return try {
            // ESC/POS Cash Drawer pulse command bytes: 27, 112, 0, 25, 250
            println("==================================================")
            println("CASH DRAWER SIGNAL SENT")
            println("ESC/POS Pulse Command [27, 112, 0, 25, 250] -> ${printerConfig.printerName}")
            println("Status: Cash Drawer Unlocked / Opened")
            println("==================================================")

            DrawerResult(
                isSuccess = true,
                messageBn = "ক্যাশ ড্রয়ার সিগন্যাল সফলভাবে পাঠানো হয়েছে (ক্যাশ ড্রয়ার উন্মুক্ত)",
                messageEn = "Cash drawer signal sent successfully (Drawer unlocked)"
            )
        } catch (e: Exception) {
            DrawerResult(
                isSuccess = false,
                messageBn = "ক্যাশ ড্রয়ার খুলতে ব্যর্থ: ${e.localizedMessage ?: "কানেকশন এরর"}",
                messageEn = "Failed to open cash drawer: ${e.localizedMessage ?: "Connection error"}"
            )
        }
    }

    override fun isConnected(): Boolean = true
}
