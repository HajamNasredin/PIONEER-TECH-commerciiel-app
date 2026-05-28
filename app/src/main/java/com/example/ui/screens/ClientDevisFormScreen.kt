package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.viewmodel.PioneerViewModel
import com.example.ui.theme.BlueNavy
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.ColorSurfaceLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDevisFormScreen(
    viewModel: PioneerViewModel,
    onNavigateBack: () -> Unit
) {
    // Collect ViewModel states
    val companyName by viewModel.draftCompanyName.collectAsState()
    val contactName by viewModel.draftContactName.collectAsState()
    val phoneNumber by viewModel.draftPhoneNumber.collectAsState()
    val email by viewModel.draftEmail.collectAsState()
    val city by viewModel.draftCity.collectAsState()
    val companyType by viewModel.draftCompanyType.collectAsState()
    val projectFormula by viewModel.draftProjectFormula.collectAsState()
    val selectedServiceIds by viewModel.selectedServiceIds.collectAsState()

    val computedTotal by viewModel.computedTotal.collectAsState()
    val computedCommission by viewModel.computedCommission.collectAsState()
    val errorMessage by viewModel.formErrorMessage.collectAsState()

    // Form steps state
    var currentStep by remember { mutableStateOf(1) } // Step 1: Client Metadata, Step 2: Calculator

    // Dropdowns popups state
    var showTypeDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }

    val citiesList = listOf("Djerba", "Tunis", "Sfax", "Sousse", "Monastir", "Nabeul", "Gabès", "Bizerte")
    val companyTypes = listOf(
        "Hôtel / Maison d'hôtes",
        "Restaurant / Café",
        "Agence de voyage",
        "Boutique / Artisanat",
        "PME / Startup"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Éditeur de Devis", fontWeight = FontWeight.Bold, color = BlueNavy) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Retour", tint = BlueNavy)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // High contrast steps indicator indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(vertical = 12.dp, horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepIndicatorItem(
                    stepNumber = "1",
                    label = "Client",
                    isActive = currentStep >= 1,
                    isCompleted = currentStep > 1,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .height(2.dp)
                        .width(48.dp)
                        .background(if (currentStep > 1) SkyBlue else ColorSurfaceLight)
                )

                StepIndicatorItem(
                    stepNumber = "2",
                    label = "Calculateur",
                    isActive = currentStep == 2,
                    isCompleted = false,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(1.dp))

            // Error display if any
            if (errorMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFFCA5A5))
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Error, contentDescription = "Error", tint = Color.Red)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = errorMessage ?: "",
                            color = Color.Red,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Main steps view scroll area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (currentStep == 1) {
                    // STEP 1 CONTENT: Client detail input
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text(
                                text = "Partie 1 : Informations Client",
                                color = BlueNavy,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Créez une fiche de prospection complète et précise.",
                                color = TextGray,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        // Corporate client fields
                        item {
                            OutlinedTextField(
                                value = companyName,
                                onValueChange = { viewModel.setCompanyName(it) },
                                label = { Text("Nom de l'entreprise *") },
                                placeholder = { Text("Ex: Sfax Agro Industrie") },
                                leadingIcon = { Icon(imageVector = Icons.Default.Business, contentDescription = null, tint = BlueNavy) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_company_name"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = contactName,
                                onValueChange = { viewModel.setContactName(it) },
                                label = { Text("Nom du contact *") },
                                placeholder = { Text("Ex: M. Slimane Ben Ali") },
                                leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = BlueNavy) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_contact_name"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { viewModel.setPhoneNumber(it) },
                                label = { Text("Numéro de téléphone *") },
                                placeholder = { Text("Ex: +216 22 123 456") },
                                leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = BlueNavy) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_phone"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = email,
                                onValueChange = { viewModel.setEmail(it) },
                                label = { Text("E-mail professionnel *") },
                                placeholder = { Text("Ex: contact@entreprise.tn") },
                                leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = BlueNavy) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_email"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }

                        // City Select Button Dropdown imitation
                        item {
                            Column {
                                Text(
                                    text = "Ville / Région *",
                                    color = BlueNavy,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.dp, Color.Gray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                        .clickable { showCityDialog = true }
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.Place, contentDescription = null, tint = BlueNavy)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = city,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = BlueNavy
                                        )
                                    }
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown indicator", tint = BlueNavy)
                                }
                            }
                        }

                        // Company Type Selector Dropdown imitation
                        item {
                            Column {
                                Text(
                                    text = "Type de société *",
                                    color = BlueNavy,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.dp, Color.Gray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                        .clickable { showTypeDialog = true }
                                        .padding(horizontal = 16.dp)
                                        .testTag("dropdown_company_type"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.Category, contentDescription = null, tint = BlueNavy)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = if (companyType.isBlank()) "Sélectionner le type *" else companyType,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = if (companyType.isBlank()) Color.Gray else BlueNavy
                                        )
                                    }
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown indicator", tint = BlueNavy)
                                }
                            }
                        }

                        // Bottom Spacer
                        item { Spacer(modifier = Modifier.height(40.dp)) }
                    }
                } else {
                    // STEP 2 CONTENT: Formula check & price calculator
                    val servicesToRender = if (projectFormula == "PROJET_UNIQUE") viewModel.uniqueProjectServices else viewModel.subscriptionServices

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text(
                                text = "Partie 2 : Choix du Projet",
                                color = BlueNavy,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Choisissez la formule pour voir les tarifs et estimez vos gains d'un coup d'œil.",
                                color = TextGray,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        // Formula selector (mandatory radio button in cards)
                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Formule de collaboration obligatoire *",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BlueNavy
                                )

                                // Radio options as styled selectable cards to avoid AI defaults
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Option 1 : Unique project
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (projectFormula == "PROJET_UNIQUE") SkyBlueBg else Color.White
                                        ),
                                        border = CardDefaults.outlinedCardBorder().copy(
                                            brush = androidx.compose.ui.graphics.SolidColor(
                                                if (projectFormula == "PROJET_UNIQUE") SkyBlue else Color.LightGray
                                            )
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .selectable(
                                                selected = (projectFormula == "PROJET_UNIQUE"),
                                                onClick = { viewModel.setProjectFormula("PROJET_UNIQUE") }
                                            ).testTag("radio_proj_unique")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            RadioButton(
                                                selected = (projectFormula == "PROJET_UNIQUE"),
                                                onClick = { viewModel.setProjectFormula("PROJET_UNIQUE") }
                                            )
                                            Text(
                                                text = "Projet Unique",
                                                fontWeight = FontWeight.Bold,
                                                color = BlueNavy,
                                                style = MaterialTheme.typography.bodyMedium,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Facturation ponctuelle\n(Com: 20%)",
                                                color = TextGray,
                                                style = MaterialTheme.typography.labelSmall,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }

                                    // Option 2 : Subscription
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (projectFormula == "ABONNEMENT_MENSUEL") SkyBlueBg else Color.White
                                        ),
                                        border = CardDefaults.outlinedCardBorder().copy(
                                            brush = androidx.compose.ui.graphics.SolidColor(
                                                if (projectFormula == "ABONNEMENT_MENSUEL") SkyBlue else Color.LightGray
                                            )
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .selectable(
                                                selected = (projectFormula == "ABONNEMENT_MENSUEL"),
                                                onClick = { viewModel.setProjectFormula("ABONNEMENT_MENSUEL") }
                                            ).testTag("radio_sub_monthly")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            RadioButton(
                                                selected = (projectFormula == "ABONNEMENT_MENSUEL"),
                                                onClick = { viewModel.setProjectFormula("ABONNEMENT_MENSUEL") }
                                            )
                                            Text(
                                                text = "Abonnement",
                                                fontWeight = FontWeight.Bold,
                                                color = BlueNavy,
                                                style = MaterialTheme.typography.bodyMedium,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Mensualité récurente\n(Com: 15%)",
                                                color = TextGray,
                                                style = MaterialTheme.typography.labelSmall,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Service checklist label
                        item {
                            Text(
                                text = "Services à inclure dans le devis :",
                                fontWeight = FontWeight.Bold,
                                color = BlueNavy,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        // Clean list of Services check buttons
                        items(servicesToRender) { service ->
                            val isChecked = selectedServiceIds.contains(service.id)
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isChecked) Color.White else ColorSurfaceLight
                                ),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(
                                        if (isChecked) SkyBlue.copy(alpha = 0.6f) else Color.Transparent
                                    )
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleServiceSelection(service.id) }
                                    .testTag("service_item_${service.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(14.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { viewModel.toggleServiceSelection(service.id) }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = service.name,
                                            fontWeight = FontWeight.Bold,
                                            color = BlueNavy,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = service.description,
                                            color = TextGray,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${service.price.toInt()} DT",
                                            fontWeight = FontWeight.ExtraBold,
                                            color = BlueNavy,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        if (service.isRecurring) {
                                            Text(
                                                text = "/ mois",
                                                color = TextGray,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(60.dp)) }
                    }
                }
            }

            // Real-time Calculators floating card at bottom
            Card(
                colors = CardDefaults.cardColors(containerColor = BlueNavy),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (projectFormula == "PROJET_UNIQUE") "Total Unique Projet" else "Montant Mensuel Total",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = "${computedTotal.toInt()} DT",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }

                        // Real time commission calculator
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SuccessGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = if (projectFormula == "PROJET_UNIQUE") "Votre Commission (20%)" else "Vôtre Commission (15%)",
                                    color = Color.White.copy(alpha = 0.9f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = "+ ${computedCommission.toInt()} DT",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (currentStep == 2) {
                            OutlinedButton(
                                onClick = { currentStep = 1 },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = ButtonDefaults.outlinedButtonBorder.copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(Color.White)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Précédent", fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                if (currentStep == 1) {
                                    // Validation of Part 1 clients details
                                    if (companyName.isBlank() || contactName.isBlank() || phoneNumber.isBlank() || email.isBlank() || companyType.isBlank()) {
                                        viewModel.submitDevisForm {} // Simulates to trigger core validator error message
                                    } else {
                                        currentStep = 2
                                    }
                                } else {
                                    // Save everything offline
                                    viewModel.submitDevisForm {
                                        onNavigateBack()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BlueNavy),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(48.dp)
                                .testTag("devis_submit_button")
                        ) {
                            Text(
                                text = if (currentStep == 1) "Étape Suivante" else "Enregistrer Devis",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }

    // Company type picker dialog
    if (showTypeDialog) {
        Dialog(onDismissRequest = { showTypeDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Type de Société",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BlueNavy,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Divider()
                    companyTypes.forEach { type ->
                        Text(
                            text = type,
                            color = BlueNavy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setCompanyType(type)
                                    showTypeDialog = false
                                }
                                .padding(vertical = 12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }

    // Citypicker Dialog
    if (showCityDialog) {
        Dialog(onDismissRequest = { showCityDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Région / Gouvernorat",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BlueNavy,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Divider()
                    citiesList.forEach { c ->
                        Text(
                            text = c,
                            color = BlueNavy,
                            modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                    viewModel.setCity(c)
                                    showCityDialog = false
                                }
                                        .padding(vertical = 12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepIndicatorItem(
    stepNumber: String,
    label: String,
    isActive: Boolean,
    isCompleted: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    if (isCompleted) SuccessGreen
                    else if (isActive) BlueNavy
                    else ColorSurfaceLight
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Text(
                    text = stepNumber,
                    color = if (isActive) Color.White else Color.Gray,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = if (isActive) BlueNavy else Color.Gray,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
