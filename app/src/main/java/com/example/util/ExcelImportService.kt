package com.example.util

import com.example.data.entity.MedicineBatchEntity
import com.example.data.entity.MedicineEntity
import com.example.data.repository.GenusPosRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class RowValidationError(
    val rowNumber: Int,
    val field: String,
    val message: String
)

data class ExcelImportPreview(
    val totalRows: Int,
    val validRows: Int,
    val errorRows: Int,
    val duplicateRows: Int,
    val parsedMedicines: List<MedicineEntity>,
    val parsedBatches: List<MedicineBatchEntity>,
    val validationErrors: List<RowValidationError>
)

object ExcelImportService {

    /**
     * Parses and validates raw CSV/tab-delimited Excel text content.
     */
    suspend fun parseAndValidateExcel(
        csvText: String,
        repository: GenusPosRepository
    ): ExcelImportPreview = withContext(Dispatchers.IO) {
        val lines = csvText.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) {
            return@withContext ExcelImportPreview(0, 0, 0, 0, emptyList(), emptyList(), emptyList())
        }

        // Determine delimiter (comma or tab)
        val delimiter = if (lines.first().contains("\t")) "\t" else ","
        val headers = lines.first().split(delimiter).map { it.trim().lowercase() }
        val dataLines = lines.drop(1)

        val errors = mutableListOf<RowValidationError>()
        val medicines = mutableListOf<MedicineEntity>()
        val batches = mutableListOf<MedicineBatchEntity>()

        val seenBarcodesInFile = mutableSetOf<String>()
        val existingMedicines = repository.getAllMedicinesDirect()
        val existingBarcodes = existingMedicines.map { it.barcode }.filter { it.isNotBlank() }.toSet()

        var rowNum = 1 // 1-based index after header
        var duplicateCount = 0

        for (line in dataLines) {
            rowNum++
            val cols = line.split(delimiter).map { it.trim().removeSurrounding("\"") }

            if (cols.all { it.isBlank() }) continue

            // Field mappings based on header index or fallback position
            val name = getColValue(cols, headers, "medicine name", "name", 0)
            val generic = getColValue(cols, headers, "generic name", "generic", 1)
            val company = getColValue(cols, headers, "company", "manufacturer", 2)
            val strength = getColValue(cols, headers, "strength", "power", 3)
            val dosage = getColValue(cols, headers, "dosage form", "dosage", 4).ifBlank { "Tablet" }
            val barcodeStr = getColValue(cols, headers, "barcode", "code", 5)
            val purchasePriceStr = getColValue(cols, headers, "purchase price", "cost", 6)
            val salePriceStr = getColValue(cols, headers, "sale price", "selling price", 7)
            val minStockStr = getColValue(cols, headers, "minimum stock", "min stock", 8)

            // Validation Checks
            var rowValid = true

            if (name.isBlank()) {
                errors.add(RowValidationError(rowNum, "Medicine Name", "ওষুধের নাম খালি হতে পারবে না"))
                rowValid = false
            }

            if (company.isBlank()) {
                errors.add(RowValidationError(rowNum, "Company", "কোম্পানির নাম আবশ্যক"))
                rowValid = false
            }

            val purchasePrice = purchasePriceStr.toDoubleOrNull()
            if (purchasePrice == null || purchasePrice < 0) {
                errors.add(RowValidationError(rowNum, "Purchase Price", "ক্রয়মূল্য সঠিক সংখ্যা নয়"))
                rowValid = false
            }

            val salePrice = salePriceStr.toDoubleOrNull()
            if (salePrice == null || salePrice < 0) {
                errors.add(RowValidationError(rowNum, "Sale Price", "বিক্রয়মূল্য সঠিক সংখ্যা নয়"))
                rowValid = false
            }

            val minStock = minStockStr.toIntOrNull() ?: 10

            var finalBarcode = barcodeStr
            if (finalBarcode.isNotBlank()) {
                if (existingBarcodes.contains(finalBarcode) || seenBarcodesInFile.contains(finalBarcode)) {
                    errors.add(RowValidationError(rowNum, "Barcode", "বারকোড '$finalBarcode' ইতিমধ্যেই ব্যবহার করা হয়েছে"))
                    duplicateCount++
                    rowValid = false
                } else {
                    seenBarcodesInFile.add(finalBarcode)
                }
            } else {
                // Generate internal barcode
                finalBarcode = "INT-${System.currentTimeMillis().toString().takeLast(6)}-${(10..99).random()}"
            }

            if (rowValid && purchasePrice != null && salePrice != null) {
                val medId = "MED-IMP-${rowNum}-${(100..999).random()}"
                val medicine = MedicineEntity(
                    medicineId = medId,
                    name = name,
                    genericName = generic.ifBlank { "Unassigned Generic" },
                    brandName = name.split(" ").firstOrNull() ?: name,
                    companyName = company,
                    dosageForm = dosage,
                    strength = strength.ifBlank { "100mg" },
                    unit = "Pcs",
                    barcode = finalBarcode,
                    productCode = "PROD-$rowNum",
                    sellingPrice = salePrice,
                    unitCost = purchasePrice,
                    minimumStock = minStock,
                    reorderQuantity = minStock * 2,
                    isActive = true
                )
                medicines.add(medicine)

                // Initial opening batch
                val batch = MedicineBatchEntity(
                    batchId = "BATCH-IMP-$medId",
                    medicineId = medId,
                    batchNumber = "IMP-BATCH-$rowNum",
                    expiryDate = "12/2028",
                    expiryMillis = System.currentTimeMillis() + 800L * 86400000L,
                    stockQuantity = 100,
                    purchaseCost = purchasePrice,
                    salePrice = salePrice,
                    availableQuantity = 100
                )
                batches.add(batch)
            }
        }

        val total = dataLines.size
        val valid = medicines.size
        val errorCount = errors.size

        return@withContext ExcelImportPreview(
            totalRows = total,
            validRows = valid,
            errorRows = errorCount,
            duplicateRows = duplicateCount,
            parsedMedicines = medicines,
            parsedBatches = batches,
            validationErrors = errors
        )
    }

    private fun getColValue(cols: List<String>, headers: List<String>, primaryHeader: String, altHeader: String, fallbackIdx: Int): String {
        val idx = headers.indexOfFirst { it.contains(primaryHeader) || it.contains(altHeader) }
        return if (idx >= 0 && idx < cols.size) cols[idx] else if (fallbackIdx < cols.size) cols[fallbackIdx] else ""
    }

    /**
     * Executes bulk insertion of parsed medicines in chunks of 500 to handle 10,000+ items cleanly.
     */
    suspend fun executeBatchImport(
        preview: ExcelImportPreview,
        repository: GenusPosRepository,
        onProgress: (importedCount: Int, totalCount: Int) -> Unit
    ) = withContext(Dispatchers.IO) {
        val total = preview.parsedMedicines.size
        if (total == 0) return@withContext

        val chunkSize = 500
        val medicineChunks = preview.parsedMedicines.chunked(chunkSize)
        val batchChunks = preview.parsedBatches.chunked(chunkSize)

        var processed = 0
        for (i in medicineChunks.indices) {
            val medChunk = medicineChunks[i]
            val batchChunk = batchChunks[i]

            repository.insertMedicines(medChunk)
            repository.insertBatches(batchChunk)

            processed += medChunk.size
            onProgress(processed, total)
        }

        repository.insertAuditLog(
            clientId = "GP-CLIENT-88219",
            userId = "USR-001",
            action = "EXCEL_IMPORT",
            details = "Excel import completed: $processed medicines added."
        )
    }
}
