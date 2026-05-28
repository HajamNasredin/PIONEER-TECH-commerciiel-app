package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "client_devis")
data class ClientDevis(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val companyName: String,
    val contactName: String,
    val phoneNumber: String,
    val email: String,
    val city: String,
    val companyType: String,
    val projectFormula: String, // "PROJET_UNIQUE" or "ABONNEMENT_MENSUEL"
    val servicesSelected: String, // Comma-separated list of service keys/names
    val totalAmount: Double,
    val commissionAmount: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val synced: Boolean = false
)
