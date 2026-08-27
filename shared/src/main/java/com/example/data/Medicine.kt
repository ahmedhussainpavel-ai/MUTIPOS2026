package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room database entity representing a Medicine in the shared module.
 *
 * @param id Unique identifier for the medicine
 * @param name Brand or trade name of the medicine
 * @param genericName Active pharmaceutical ingredient / generic compound name
 * @param category Therapeutic category or medicine classification
 * @param dosage Dosage strength or form (e.g., 500mg, 10ml, Syrup, Tablet)
 * @param stockLevel Current available inventory / stock count
 * @param expiryDate Expiration date of the medicine batch / product
 * @param retailPrice Maximum Retail Price (MRP) / selling price per unit
 */
@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val genericName: String = "",
    val category: String = "",
    val dosage: String = "",
    val stockLevel: Int = 0,
    val expiryDate: String = "",
    val retailPrice: Double = 0.0
)
