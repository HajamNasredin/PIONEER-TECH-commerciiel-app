package com.example.data.repository

import com.example.data.local.AppDao
import com.example.data.local.ClientDevis
import com.example.data.local.RapportJournalier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.delay

class PioneerRepository(private val appDao: AppDao) {
    val allClientDevis: Flow<List<ClientDevis>> = appDao.getAllClientDevis()
    val allRapports: Flow<List<RapportJournalier>> = appDao.getAllRapports()

    suspend fun insertClientDevis(devis: ClientDevis): Long {
        return appDao.insertClientDevis(devis)
    }

    suspend fun updateClientDevisSyncStatus(id: Int, synced: Boolean) {
        appDao.updateClientDevisSyncStatus(id, synced)
    }

    suspend fun getUnsyncedClientDevis(): List<ClientDevis> {
        return appDao.getUnsyncedClientDevis()
    }

    suspend fun deleteClientDevisById(id: Int) {
        appDao.deleteClientDevisById(id)
    }

    suspend fun insertRapport(rapport: RapportJournalier): Long {
        return appDao.insertRapport(rapport)
    }

    suspend fun updateRapportSyncStatus(id: Int, synced: Boolean) {
        appDao.updateRapportSyncStatus(id, synced)
    }

    suspend fun getUnsyncedRapports(): List<RapportJournalier> {
        return appDao.getUnsyncedRapports()
    }

    suspend fun deleteRapportById(id: Int) {
        appDao.deleteRapportById(id)
    }

    /**
     * Simulates background synchronization to Jotform Tables / Google Sheets.
     * Marks all local unsynced registrations as synced = true.
     */
    suspend fun syncWithRemoteServer(): Boolean {
        val unsyncedDevis = appDao.getUnsyncedClientDevis()
        val unsyncedRapports = appDao.getUnsyncedRapports()

        if (unsyncedDevis.isEmpty() && unsyncedRapports.isEmpty()) {
            return false // Nothing to sync
        }

        // Simulate network API request delay
        delay(2000)

        // Sync devis
        unsyncedDevis.forEach { devis ->
            appDao.updateClientDevisSyncStatus(devis.id, true)
        }

        // Sync rapports
        unsyncedRapports.forEach { rapport ->
            appDao.updateRapportSyncStatus(rapport.id, true)
        }

        return true
    }
}
