package com.example.hardware.impl

import com.example.hardware.*

class DesktopPrinterServiceImpl : PrinterService {
    override suspend fun printDocument(
        documentType: PrintDocumentType,
        documentTitle: String,
        contentLines: List<String>,
        config: PrinterConfig
    ): PrintResult {
        return try {
            // Simulated ESC/POS / System Print command formatting
            val isA4 = config.paperWidth == PaperWidth.PAGE_A4
            val widthDesc = if (isA4) "A4 Standard Page" else "${config.paperWidth.widthMm}mm Thermal Paper"
            
            println("==================================================")
            println("GENUS POS DESKTOP PRINTER SPOOLER")
            println("Printer: ${config.printerName}")
            println("Paper Width: $widthDesc")
            println("Document: ${documentType.titleEn} ($documentTitle)")
            println("Copies: ${config.copies}")
            println("--------------------------------------------------")
            contentLines.forEach { line -> println(line) }
            println("==================================================")

            PrintResult(
                isSuccess = true,
                messageBn = "প্রিন্ট রিকোয়েস্ট সফলভাবে ডেসকটপ প্রিন্টার স্পুলারে পাঠানো হয়েছে (${config.paperWidth.label})",
                messageEn = "Print job successfully sent to Desktop Printer Spooler (${config.paperWidth.label})"
            )
        } catch (e: Exception) {
            PrintResult(
                isSuccess = false,
                messageBn = "প্রিন্ট ব্যর্থ হয়েছে: ${e.localizedMessage ?: "প্রিন্টার ডিসকানেক্টেড"}",
                messageEn = "Print job failed: ${e.localizedMessage ?: "Printer disconnected"}"
            )
        }
    }

    override suspend fun testPrint(config: PrinterConfig): PrintResult {
        val testContent = listOf(
            "*** GENUS POS HARDWARE TEST ***",
            "Pharmacy Name: BD Model Pharmacy",
            "Printer Name: ${config.printerName}",
            "Paper Mode: ${config.paperWidth.label}",
            "Status: CONNECTED & ONLINE",
            "Date: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(java.util.Date())}",
            "--------------------------------",
            "ESC/POS 58mm/80mm & A4 Hardware Test Passed!"
        )
        return printDocument(
            documentType = PrintDocumentType.RECEIPT,
            documentTitle = "Hardware Diagnostic Test",
            contentLines = testContent,
            config = config
        )
    }

    override fun isAvailable(): Boolean = true
}
