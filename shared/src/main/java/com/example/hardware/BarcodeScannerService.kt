package com.example.hardware

interface BarcodeScanListener {
    fun onBarcodeScanned(barcode: String)
}

interface BarcodeScannerService {
    fun startListening(listener: BarcodeScanListener)
    fun stopListening()
    fun isConnected(): Boolean
    fun processKeyEventChar(char: Char)
}
