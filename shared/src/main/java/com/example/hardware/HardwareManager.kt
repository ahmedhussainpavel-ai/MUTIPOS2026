package com.example.hardware

import com.example.hardware.impl.DesktopBarcodeScannerImpl
import com.example.hardware.impl.DesktopCashDrawerImpl
import com.example.hardware.impl.DesktopPrinterServiceImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object HardwareManager {
    private var printerService: PrinterService = DesktopPrinterServiceImpl()
    private var barcodeScannerService: BarcodeScannerService = DesktopBarcodeScannerImpl()
    private var cashDrawerService: CashDrawerService = DesktopCashDrawerImpl()

    private val _config = MutableStateFlow(PrinterConfig())
    val config: StateFlow<PrinterConfig> = _config.asStateFlow()

    private val _lastScanCode = MutableStateFlow("")
    val lastScanCode: StateFlow<String> = _lastScanCode.asStateFlow()

    private val _lastHardwareStatus = MutableStateFlow("Hardware Ready (Desktop & Android)")
    val lastHardwareStatus: StateFlow<String> = _lastHardwareStatus.asStateFlow()

    fun updateConfig(newConfig: PrinterConfig) {
        _config.value = newConfig
    }

    fun setServices(
        printer: PrinterService,
        scanner: BarcodeScannerService,
        drawer: CashDrawerService
    ) {
        printerService = printer
        barcodeScannerService = scanner
        cashDrawerService = drawer
    }

    suspend fun printReceipt(
        documentTitle: String,
        lines: List<String>,
        docType: PrintDocumentType = PrintDocumentType.RECEIPT
    ): PrintResult {
        val res = printerService.printDocument(docType, documentTitle, lines, _config.value)
        _lastHardwareStatus.value = res.messageEn
        if (_config.value.autoOpenDrawer && res.isSuccess) {
            cashDrawerService.openDrawer(_config.value)
        }
        return res
    }

    suspend fun testPrint(): PrintResult {
        val res = printerService.testPrint(_config.value)
        _lastHardwareStatus.value = res.messageEn
        return res
    }

    suspend fun openCashDrawer(): DrawerResult {
        val res = cashDrawerService.openDrawer(_config.value)
        _lastHardwareStatus.value = res.messageEn
        return res
    }

    fun startBarcodeListening(onScan: (String) -> Unit) {
        barcodeScannerService.startListening(object : BarcodeScanListener {
            override fun onBarcodeScanned(barcode: String) {
                _lastScanCode.value = barcode
                _lastHardwareStatus.value = "Barcode Scanned: $barcode"
                onScan(barcode)
            }
        })
    }

    fun stopBarcodeListening() {
        barcodeScannerService.stopListening()
    }

    fun processKeyChar(char: Char) {
        barcodeScannerService.processKeyEventChar(char)
    }
}
