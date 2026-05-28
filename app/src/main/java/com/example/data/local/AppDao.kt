package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Client Devis Queries
    @Query("SELECT * FROM client_devis ORDER BY timestamp DESC")
    fun getAllClientDevis(): Flow<List<ClientDevis>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClientDevis(devis: ClientDevis): Long

    @Query("UPDATE client_devis SET synced = :synced WHERE id = :id")
    suspend fun updateClientDevisSyncStatus(id: Int, synced: Boolean)

    @Query("SELECT * FROM client_devis WHERE synced = 0")
    suspend fun getUnsyncedClientDevis(): List<ClientDevis>

    @Query("DELETE FROM client_devis WHERE id = :id")
    suspend fun deleteClientDevisById(id: Int)


    // Rapport Journalier Queries
    @Query("SELECT * FROM rapport_journalier ORDER BY timestamp DESC")
    fun getAllRapports(): Flow<List<RapportJournalier>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRapport(rapport: RapportJournalier): Long

    @Query("UPDATE rapport_journalier SET synced = :synced WHERE id = :id")
    suspend fun updateRapportSyncStatus(id: Int, synced: Boolean)

    @Query("SELECT * FROM rapport_journalier WHERE synced = 0")
    suspend fun getUnsyncedRapports(): List<RapportJournalier>

    @Query("DELETE FROM rapport_journalier WHERE id = :id")
    suspend fun deleteRapportById(id: Int)
}
