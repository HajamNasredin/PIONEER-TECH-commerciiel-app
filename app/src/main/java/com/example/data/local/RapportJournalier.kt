package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rapport_journalier")
data class RapportJournalier(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientCompanyName: String,
    val visitNotes: String,
    val saleStatus: String, // "En cours", "Gagné", "Perdu"
    val nextFollowUpDate: String,
    val timestamp: Long = System.currentTimeMillis(),
    val synced: Boolean = false
)
