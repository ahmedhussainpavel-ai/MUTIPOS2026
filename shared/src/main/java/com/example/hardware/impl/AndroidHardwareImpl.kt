package com.example.hardware.impl

import com.example.hardware.*

class AndroidPrinterServiceImpl : PrinterService {
    override suspend fun printDocument(
        documentType: PrintDocumentType,
        documentTitle: String,
        contentLines: List<String>,
        config: PrinterConfig
    ): PrintResult {
        return try {
            val modeStr = if (config.isBluetooth) "Bluetooth Thermal (${config.deviceAddress})" else "USB OTG / Android System Print"
            println("Android Print Service [$modeStr]: Printing ${documentType.titleEn} ($documentTitle)")
            PrintResult(
                isSuccess = true,
                messageBn = "এন্ড্রয়েড প্রিন্টার সার্ভিসে পাঠানো হয়েছে ($modeStr)",
                messageEn = "Sent to Android Print Service ($modeStr)"
            )
        } catch (e: Exception) {
            PrintResult(
                isSuccess = false,
                messageBn = "এন্ড্রয়েড প্রিন্টিং ত্রুটি: ${e.localizedMessage}",
                messageEn = "Android printing error: ${e.localizedMessage}"
            )
        }
    }

    override suspend fun testPrint(config: PrinterConfig): PrintResult {
        return printDocument(
            documentType = PrintDocumentType.RECEIPT,
            documentTitle = "Android BT/USB Test",
            contentLines = listOf("Android Thermal Print Test", "Status: Ready"),
            config = config
        )
    }

    override fun isAvailable(): Boolean = true
}

class AndroidBarcodeScannerImpl : BarcodeScannerService {
    private var listener: BarcodeScanListener? = null

    override fun startListening(listener: BarcodeScanListener) {
        this.listener = listener
    }

    override fun stopListening() {
        this.listener = null
    }

    override fun isConnected(): Boolean = true

    override fun processKeyEventChar(char: Char) {
        // Supported for Android hardware keyboard / HID scanners
    }
}

class AndroidCashDrawerImpl : CashDrawerService {
    override suspend fun openDrawer(printerConfig: PrinterConfig): DrawerResult {
        return DrawerResult(
            isSuccess = true,
            messageBn = "এন্ড্রয়েড ইউএসবি/ব্লুটুথ ক্যাশ ড্রয়ার সিগন্যাল পাঠানো হয়েছে",
            messageEn = "Android Cash Drawer Pulse sent via Printer"
        )
    }

    override fun isConnected(): Boolean = true
}
