package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Room Data Access Object (DAO) interface for the [Medicine] entity in the shared module.
 * Provides methods to insert, update, delete, query all medicines, and find a medicine by ID.
 */
@Dao
interface MedicineDao {

    /**
     * Inserts a new medicine into the database. If a conflict occurs, replaces the existing record.
     * @param medicine The medicine entity to insert.
     * @return The row ID of the newly inserted medicine.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine): Long

    /**
     * Alias for insertMedicine.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medicine: Medicine): Long

    /**
     * Inserts multiple medicines into the database.
     * @param medicines List of medicine entities to insert.
     * @return List of row IDs of the inserted medicines.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicines(medicines: List<Medicine>): List<Long>

    /**
     * Updates an existing medicine record.
     * @param medicine The medicine entity with updated values.
     */
    @Update
    suspend fun updateMedicine(medicine: Medicine)

    /**
     * Alias for updateMedicine.
     */
    @Update
    suspend fun update(medicine: Medicine)

    /**
     * Deletes a medicine record from the database.
     * @param medicine The medicine entity to delete.
     */
    @Delete
    suspend fun deleteMedicine(medicine: Medicine)

    /**
     * Alias for deleteMedicine.
     */
    @Delete
    suspend fun delete(medicine: Medicine)

    /**
     * Deletes a medicine by its unique ID.
     * @param id The unique identifier of the medicine.
     */
    @Query("DELETE FROM medicines WHERE id = :id")
    suspend fun deleteById(id: Long)

    /**
     * Observes all medicines ordered alphabetically by name as a reactive Flow.
     * @return Flow emitting the list of all medicines.
     */
    @Query("SELECT * FROM medicines ORDER BY name ASC")
    fun getAllMedicines(): Flow<List<Medicine>>

    /**
     * Retrieves all medicines directly as a synchronous list within a coroutine.
     * @return List of all medicines.
     */
    @Query("SELECT * FROM medicines ORDER BY name ASC")
    suspend fun getAllMedicinesDirect(): List<Medicine>

    /**
     * Observes a single medicine by its unique ID as a reactive Flow.
     * @param id The unique identifier of the medicine.
     * @return Flow emitting the medicine or null if not found.
     */
    @Query("SELECT * FROM medicines WHERE id = :id LIMIT 1")
    fun getMedicineById(id: Long): Flow<Medicine?>

    /**
     * Finds a single medicine by its unique ID directly.
     * @param id The unique identifier of the medicine.
     * @return The medicine entity or null if not found.
     */
    @Query("SELECT * FROM medicines WHERE id = :id LIMIT 1")
    suspend fun findMedicineById(id: Long): Medicine?

    /**
     * Direct query alias to get a medicine by ID.
     * @param id The unique identifier of the medicine.
     * @return The medicine entity or null if not found.
     */
    @Query("SELECT * FROM medicines WHERE id = :id LIMIT 1")
    suspend fun getMedicineByIdDirect(id: Long): Medicine?
}
