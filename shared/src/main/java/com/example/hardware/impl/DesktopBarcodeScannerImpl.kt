package com.example.hardware.impl

import com.example.hardware.BarcodeScanListener
import com.example.hardware.BarcodeScannerService

class DesktopBarcodeScannerImpl : BarcodeScannerService {
    private var listener: BarcodeScanListener? = null
    private val buffer = StringBuilder()
    private var lastKeyTime: Long = 0

    override fun startListening(listener: BarcodeScanListener) {
        this.listener = listener
        buffer.clear()
    }

    override fun stopListening() {
        this.listener = null
        buffer.clear()
    }

    override fun isConnected(): Boolean = true

    override fun processKeyEventChar(char: Char) {
        val now = System.currentTimeMillis()
        if (now - lastKeyTime > 100) {
            buffer.clear()
        }
        lastKeyTime = now

        if (char == '\n' || char == '\r') {
            val code = buffer.toString().trim()
            if (code.isNotBlank()) {
                listener?.onBarcodeScanned(code)
            }
            buffer.clear()
        } else if (char.isLetterOrDigit() || char == '-') {
            buffer.append(char)
        }
    }
}
