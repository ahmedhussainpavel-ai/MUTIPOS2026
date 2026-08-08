package com.example.hardware

enum class PaperWidth(val label: String, val widthMm: Int) {
    THERMAL_58MM("58mm Thermal Receipt", 58),
    THERMAL_80MM("80mm Thermal Receipt", 80),
    PAGE_A4("A4 Standard Invoice", 210)
}

enum class PrintDocumentType(val titleBn: String, val titleEn: String) {
    RECEIPT("ক্যাশ মেমো", "Cash Receipt"),
    INVOICE("বিক্রি চালান", "Sales Invoice"),
    PAYMENT_RECEIPT("পেমেন্ট রসিদ", "Payment Receipt"),
    SALES_RETURN("বিক্রি ফেরত স্লিপ", "Sales Return Receipt"),
    PURCHASE_INVOICE("ক্রয় ইনভয়েস", "Purchase Invoice"),
    BARCODE_LABELS("বারকোড লেবেল", "Barcode Labels")
}

data class PrinterConfig(
    val printerName: String = "Default Thermal Printer",
    val paperWidth: PaperWidth = PaperWidth.THERMAL_80MM,
    val autoPrintOnSale: Boolean = true,
    val autoOpenDrawer: Boolean = true,
    val copies: Int = 1,
    val isBluetooth: Boolean = false,
    val deviceAddress: String = ""
)

data class PrintResult(
    val isSuccess: Boolean,
    val messageBn: String,
    val messageEn: String
)

interface PrinterService {
    suspend fun printDocument(
        documentType: PrintDocumentType,
        documentTitle: String,
        contentLines: List<String>,
        config: PrinterConfig
    ): PrintResult

    suspend fun testPrint(config: PrinterConfig): PrintResult
    fun isAvailable(): Boolean
}
