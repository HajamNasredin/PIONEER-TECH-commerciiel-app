package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ClientDevis
import com.example.data.local.RapportJournalier
import com.example.data.repository.PioneerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Service Data Model
data class ServiceItem(
    val id: String,
    val name: String,
    val price: Double, // in DT
    val isRecurring: Boolean, // true = Monthly Subscription, false = Unique Project
    val description: String
)

class PioneerViewModel(private val repository: PioneerRepository) : ViewModel() {

    // Predefined product & services lists with official prices
    val subscriptionServices = listOf(
        ServiceItem("sub_social_basic", "Pack Social Media \"Basic Presence\"", 550.0, true, "Présence essentielle sur Instagram et Facebook"),
        ServiceItem("sub_social_prog", "Pack Social Media \"Pro Growth\"", 850.0, true, "Boost d'audience, Reels, Stories et modération"),
        ServiceItem("sub_social_elite", "Pack Social Media \"Pioneer Elite\" (Agent IA inclus)", 1400.0, true, "Stratégie offensive multi-plateforme avec Agent IA dédié"),
        ServiceItem("sub_web_care", "Maintenance Web \"W1 Care\"", 350.0, true, "Sécurité, correctifs mensuels et petites mises à jour"),
        ServiceItem("sub_web_manage", "Maintenance Web \"W4 Manage Pro\"", 1500.0, true, "Maintenance préventive, évolutions et support réactif 24/7")
    )

    val uniqueProjectServices = listOf(
        ServiceItem("proj_web_vitrine", "Site Web Vitrine", 1500.0, false, "Site corporate moderne de présentation de l'entreprise"),
        ServiceItem("proj_web_ecommerce", "Site Web E-commerce", 2800.0, false, "Boutique en ligne complète avec passerelles de paiements"),
        ServiceItem("proj_erp", "Logiciel / ERP sur mesure", 5000.0, false, "Système de gestion interne adapté à vos contraintes métiers"),
        ServiceItem("proj_shooting", "Production Visuelle \"Shooting Express\"", 450.0, false, "Shooting photos et visuels pro sur site"),
        ServiceItem("proj_reels", "Production Visuelle \"Pack Reels\"", 450.0, false, "Création et montage de mini-vidéos d'impact"),
        ServiceItem("proj_ai_bot", "Intégration Agent IA (Chatbot autonome)", 450.0, false, "Chatbot intelligent conversationnel pour leads client")
    )

    val allServices = subscriptionServices + uniqueProjectServices

    // Flow of records from Room Database
    val clientDevisList: StateFlow<List<ClientDevis>> = repository.allClientDevis
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rapportList: StateFlow<List<RapportJournalier>> = repository.allRapports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state for drafting client prospection & estimate
    private val _draftCompanyName = MutableStateFlow("")
    val draftCompanyName = _draftCompanyName.asStateFlow()

    private val _draftContactName = MutableStateFlow("")
    val draftContactName = _draftContactName.asStateFlow()

    private val _draftPhoneNumber = MutableStateFlow("")
    val draftPhoneNumber = _draftPhoneNumber.asStateFlow()

    private val _draftEmail = MutableStateFlow("")
    val draftEmail = _draftEmail.asStateFlow()

    private val _draftCity = MutableStateFlow("Tunis")
    val draftCity = _draftCity.asStateFlow()

    private val _draftCompanyType = MutableStateFlow("")
    val draftCompanyType = _draftCompanyType.asStateFlow()

    private val _draftProjectFormula = MutableStateFlow("PROJET_UNIQUE") // PROJET_UNIQUE or ABONNEMENT_MENSUEL
    val draftProjectFormula = _draftProjectFormula.asStateFlow()

    private val _selectedServiceIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedServiceIds = _selectedServiceIds.asStateFlow()

    // Combined live total & commission flows derived from form selection inputs
    val computedTotal: StateFlow<Double> = combine(
        _draftProjectFormula,
        _selectedServiceIds
    ) { formula, selectedIds ->
        val standardServicesList = if (formula == "ABONNEMENT_MENSUEL") subscriptionServices else uniqueProjectServices
        standardServicesList
            .filter { it.id in selectedIds }
            .sumOf { it.price }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val computedCommission: StateFlow<Double> = combine(
        _draftProjectFormula,
        computedTotal
    ) { formula, total ->
        if (formula == "PROJET_UNIQUE") {
            // 20% commission for direct single projects
            total * 0.20
        } else {
            // 15% commission for recurring subscriptions
            total * 0.15
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // UI state for drafting daily report
    private val _draftReportCompanyName = MutableStateFlow("")
    val draftReportCompanyName = _draftReportCompanyName.asStateFlow()

    private val _draftReportNotes = MutableStateFlow("")
    val draftReportNotes = _draftReportNotes.asStateFlow()

    private val _draftReportStatus = MutableStateFlow("En cours") // En cours, Gagné, Perdu
    val draftReportStatus = _draftReportStatus.asStateFlow()

    private val _draftReportNextDate = MutableStateFlow("") // e.g. "2026-06-15"
    val draftReportNextDate = _draftReportNextDate.asStateFlow()

    // Form errors or notices
    private val _formErrorMessage = MutableStateFlow<String?>(null)
    val formErrorMessage = _formErrorMessage.asStateFlow()

    private val _reportErrorMessage = MutableStateFlow<String?>(null)
    val reportErrorMessage = _reportErrorMessage.asStateFlow()

    // Technical Sync state simulation
    private val _isInternetOnline = MutableStateFlow(true) // User can toggle this to test real offline-first behavior !
    val isInternetOnline = _isInternetOnline.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing = _isSyncing.asStateFlow()

    private val _syncSuccessEvent = MutableStateFlow<String?>(null)
    val syncSuccessEvent = _syncSuccessEvent.asStateFlow()

    // Salesperson Identity (For compliance & data restriction visualization)
    val repName = "Amir Mansour (ID: PT-4809)"
    val repRegion = "Tunisie Nord & Sud"

    // Form modifications
    fun setCompanyName(value: String) = _draftCompanyName.update { value }
    fun setContactName(value: String) = _draftContactName.update { value }
    fun setPhoneNumber(value: String) = _draftPhoneNumber.update { value }
    fun setEmail(value: String) = _draftEmail.update { value }
    fun setCity(value: String) = _draftCity.update { value }
    fun setCompanyType(value: String) = _draftCompanyType.update { value }

    fun setProjectFormula(value: String) {
        _draftProjectFormula.update { value }
        // Clear selected services when swapping formulas to ensure no crossover totals
        _selectedServiceIds.update { emptySet() }
    }

    fun toggleServiceSelection(serviceId: String) {
        _selectedServiceIds.update { current ->
            if (current.contains(serviceId)) current - serviceId else current + serviceId
        }
    }

    fun setReportCompanyName(value: String) = _draftReportCompanyName.update { value }
    fun setReportNotes(value: String) = _draftReportNotes.update { value }
    fun setReportStatus(value: String) = _draftReportStatus.update { value }
    fun setReportNextDate(value: String) = _draftReportNextDate.update { value }

    fun toggleInternetState() {
        _isInternetOnline.update { !it }
        if (_isInternetOnline.value) {
            // Self-trigger synchronization when connection is re-established!
            triggerSync()
        }
    }

    fun dismissSyncSuccess() {
        _syncSuccessEvent.update { null }
    }

    // Insert Devis to Database
    fun submitDevisForm(onSuccess: () -> Unit) {
        if (_draftCompanyName.value.isBlank() ||
            _draftContactName.value.isBlank() ||
            _draftPhoneNumber.value.isBlank() ||
            _draftEmail.value.isBlank() ||
            _draftCompanyType.value.isBlank()) {
            _formErrorMessage.update { "Veuillez remplir tous les champs clients obligatoires." }
            return
        }

        if (_selectedServiceIds.value.isEmpty()) {
            _formErrorMessage.update { "Veuillez cocher au moins un service de " + if (_draftProjectFormula.value == "PROJET_UNIQUE") "Projet Unique" else "Abonnement Mensuel" }
            return
        }

        _formErrorMessage.update { null }

        viewModelScope.launch {
            val devis = ClientDevis(
                companyName = _draftCompanyName.value.trim(),
                contactName = _draftContactName.value.trim(),
                phoneNumber = _draftPhoneNumber.value.trim(),
                email = _draftEmail.value.trim(),
                city = _draftCity.value,
                companyType = _draftCompanyType.value,
                projectFormula = _draftProjectFormula.value,
                servicesSelected = _selectedServiceIds.value.joinToString(","),
                totalAmount = computedTotal.value,
                commissionAmount = computedCommission.value,
                synced = false // Starts unsynced for local queue
            )

            repository.insertClientDevis(devis)

            // Auto sync check
            if (_isInternetOnline.value) {
                triggerSync()
            }

            // Reset form
            resetDevisForm()
            onSuccess()
        }
    }

    fun resetDevisForm() {
        _draftCompanyName.update { "" }
        _draftContactName.update { "" }
        _draftPhoneNumber.update { "" }
        _draftEmail.update { "" }
        _draftCity.update { "Tunis" }
        _draftCompanyType.update { "" }
        _draftProjectFormula.update { "PROJET_UNIQUE" }
        _selectedServiceIds.update { emptySet() }
        _formErrorMessage.update { null }
    }

    // Insert Daily Report to Database
    fun submitDailyReport(onSuccess: () -> Unit) {
        if (_draftReportCompanyName.value.isBlank() ||
            _draftReportNotes.value.isBlank() ||
            _draftReportNextDate.value.isBlank()) {
            _reportErrorMessage.update { "Veuillez renseigner l'entreprise visitée, les notes et la prochaine date de suivi." }
            return
        }

        _reportErrorMessage.update { null }

        viewModelScope.launch {
            val rapport = RapportJournalier(
                clientCompanyName = _draftReportCompanyName.value.trim(),
                visitNotes = _draftReportNotes.value.trim(),
                saleStatus = _draftReportStatus.value,
                nextFollowUpDate = _draftReportNextDate.value.trim(),
                synced = false
            )

            repository.insertRapport(rapport)

            // Auto sync check
            if (_isInternetOnline.value) {
                triggerSync()
            }

            // Reset form
            resetReportForm()
            onSuccess()
        }
    }

    fun resetReportForm() {
        _draftReportCompanyName.update { "" }
        _draftReportNotes.update { "" }
        _draftReportStatus.update { "En cours" }
        _draftReportNextDate.update { "" }
        _reportErrorMessage.update { null }
    }

    // Synchronize entries to the remote database simulation
    fun triggerSync() {
        if (!_isInternetOnline.value) {
            _syncSuccessEvent.update { "Erreur : Mode Hors-ligne activé. Impossible de synchroniser sans connexion." }
            return
        }

        if (_isSyncing.value) return

        viewModelScope.launch {
            _isSyncing.update { true }
            val synced = repository.syncWithRemoteServer()
            _isSyncing.update { false }
            if (synced) {
                _syncSuccessEvent.update { "Synchronisation réussie ! Les données terrain ont été injectées sur Jotform Tables & Google Sheets." }
            } else {
                _syncSuccessEvent.update { "Rien à synchroniser. Tous les rapports locaux sont déjà à jour." }
            }
        }
    }

    // Manual item delete helper
    fun deleteClientDevis(id: Int) {
        viewModelScope.launch {
            repository.deleteClientDevisById(id)
        }
    }

    fun deleteRapport(id: Int) {
        viewModelScope.launch {
            repository.deleteRapportById(id)
        }
    }
}

// Simple Factory for constructing our ViewModel with dependencies
class PioneerViewModelFactory(private val repository: PioneerRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PioneerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PioneerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
