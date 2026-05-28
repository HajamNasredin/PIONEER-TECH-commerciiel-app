package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.PioneerViewModel
import com.example.ui.theme.BlueNavy
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.ColorSurfaceLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextGray
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.WarningOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RapportScreen(
    viewModel: PioneerViewModel,
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Saisir, 1 = Mes Rapports

    val clientCompanyName by viewModel.draftReportCompanyName.collectAsState()
    val visitNotes by viewModel.draftReportNotes.collectAsState()
    val saleStatus by viewModel.draftReportStatus.collectAsState()
    val nextFollowUpDate by viewModel.draftReportNextDate.collectAsState()
    val errorMsg by viewModel.reportErrorMessage.collectAsState()

    val rapportsList by viewModel.rapportList.collectAsState()
    val clientsList by viewModel.clientDevisList.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rapports Terrain", fontWeight = FontWeight.Bold, color = BlueNavy) },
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
            // Segmented Tab Controls
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = BlueNavy,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = BlueNavy
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Nouveau Rapport", fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                    icon = { Icon(imageVector = Icons.Default.AddComment, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Historique (${rapportsList.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                    icon = { Icon(imageVector = Icons.Default.HistoryEdu, contentDescription = null) }
                )
            }

            // Confidentiality disclaimer banner strictly enforced on both sub views
            Card(
                colors = CardDefaults.cardColors(containerColor = BlueNavy.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Restricted Data",
                        tint = BlueNavy,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Accès Restreint : Identifiant unique ${viewModel.repName}.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BlueNavy
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (selectedTab == 0) {
                    // TAB 0 : CREATE REPORT
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text(
                                text = "Note de Suivi de Visite",
                                color = BlueNavy,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Enregistrez les retours d'un prospect visité pour automatiser les relances.",
                                color = TextGray,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (errorMsg != null) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                                    border = CardDefaults.outlinedCardBorder().copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFFCA5A5))
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(imageVector = Icons.Default.Error, contentDescription = null, tint = ErrorRed)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = errorMsg ?: "", color = ErrorRed, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }

                        // Visited client name column
                        item {
                            Column {
                                Text(
                                    text = "Entreprise Prospectée *",
                                    color = BlueNavy,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                // Real-time help: Quick select if clients database has items
                                if (clientsList.isNotEmpty()) {
                                    Text(
                                        text = "Raccourcis - Clients récents :",
                                        color = TextGray,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        clientsList.take(3).forEach { d ->
                                            SuggestionChip(
                                                onClick = { viewModel.setReportCompanyName(d.companyName) },
                                                label = { Text(d.companyName, fontSize = 11.sp) }
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = clientCompanyName,
                                    onValueChange = { viewModel.setReportCompanyName(it) },
                                    placeholder = { Text("Ex: Hôtel Royal Hammamet") },
                                    leadingIcon = { Icon(imageVector = Icons.Default.Business, contentDescription = null, tint = BlueNavy) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("report_company_input"),
                                    singleLine = true
                                )
                            }
                        }

                        // Status of sale dropdown
                        item {
                            Column {
                                Text(
                                    text = "Statut Commercial Actuel *",
                                    color = BlueNavy,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    listOf("En cours", "Gagné", "Perdu").forEach { status ->
                                        val isCurrent = saleStatus == status
                                        val mColor = when(status) {
                                            "Gagné" -> SuccessGreen
                                            "Perdu" -> ErrorRed
                                            else -> WarningOrange
                                        }

                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isCurrent) mColor.copy(alpha = 0.15f) else Color.White
                                            ),
                                            border = CardDefaults.outlinedCardBorder().copy(
                                                brush = androidx.compose.ui.graphics.SolidColor(
                                                    if (isCurrent) mColor else Color.LightGray
                                                )
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { viewModel.setReportStatus(status) }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 12.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = when(status) {
                                                        "Gagné" -> Icons.Default.CheckCircle
                                                        "Perdu" -> Icons.Default.Cancel
                                                        else -> Icons.Default.Pending
                                                    },
                                                    contentDescription = null,
                                                    tint = mColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = status,
                                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isCurrent) mColor else Color.LightGray,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Follow-up Date column
                        item {
                            OutlinedTextField(
                                value = nextFollowUpDate,
                                onValueChange = { viewModel.setReportNextDate(it) },
                                label = { Text("Date de la prochaine relance *") },
                                placeholder = { Text("Ex: 15 Juin 2026") },
                                leadingIcon = { Icon(imageVector = Icons.Default.Event, contentDescription = null, tint = BlueNavy) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("report_date_input"),
                                singleLine = true
                            )
                        }

                        // Visit Notes text area
                        item {
                            OutlinedTextField(
                                value = visitNotes,
                                onValueChange = { viewModel.setReportNotes(it) },
                                label = { Text("Résultat de la visite / Description des échanges *") },
                                placeholder = { Text("Tapez les retours du client, ses questions, et les points de négociation abordés lors de la réunion...") },
                                leadingIcon = { Icon(imageVector = Icons.Default.TextSnippet, contentDescription = null, tint = BlueNavy) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .testTag("report_notes_input"),
                                maxLines = 6
                            )
                        }

                        // Save Button
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    viewModel.submitDailyReport {
                                        selectedTab = 1 // Swap to records list to success feedback
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BlueNavy),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("report_submit_button")
                            ) {
                                Text("Enregistrer le Rapport", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    // TAB 1 : HISTORICAL LIST OF DIRECT REPORTS ONLY
                    if (rapportsList.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NoteAlt,
                                contentDescription = null,
                                tint = TextGray.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Aucun rapport enregistré",
                                fontWeight = FontWeight.Bold,
                                color = BlueNavy,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Saisissez les notes de votre première visite client sur le terrain.",
                                color = TextGray,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(rapportsList) { rap ->
                                val formattedDate = remember(rap.timestamp) {
                                    val df = SimpleDateFormat("dd MMMM yyyy HH:mm", Locale.FRENCH)
                                    df.format(Date(rap.timestamp))
                                }

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("report_item_${rap.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = rap.clientCompanyName,
                                                    fontWeight = FontWeight.Bold,
                                                    color = BlueNavy,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = "Visité le $formattedDate",
                                                    color = TextGray,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }

                                            // Status tag
                                            val statusBg = when(rap.saleStatus) {
                                                "Gagné" -> SuccessGreen
                                                "Perdu" -> ErrorRed
                                                else -> WarningOrange
                                            }

                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = statusBg.copy(alpha = 0.12f)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = rap.saleStatus,
                                                    color = statusBg,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Divider(color = ColorSurfaceLight)
                                        Spacer(modifier = Modifier.height(10.dp))

                                        Text(
                                            text = rap.visitNotes,
                                            color = BlueNavy,
                                            style = MaterialTheme.typography.bodyMedium,
                                            lineHeight = 20.sp
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Follow-up & Sync alerts
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.KeyboardDoubleArrowRight,
                                                    contentDescription = null,
                                                    tint = WarningOrange,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Relance : ${rap.nextFollowUpDate}",
                                                    color = BlueNavy,
                                                    fontWeight = FontWeight.SemiBold,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = if (rap.synced) Icons.Default.CloudDone else Icons.Default.CloudQueue,
                                                    contentDescription = null,
                                                    tint = if (rap.synced) SuccessGreen else TextGray,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (rap.synced) "Sync OK" else "En attente",
                                                    color = if (rap.synced) SuccessGreen else TextGray,
                                                    fontWeight = FontWeight.Medium,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                IconButton(
                                                    onClick = { viewModel.deleteRapport(rap.id) },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.DeleteOutline,
                                                        contentDescription = "Supprimer",
                                                        tint = ErrorRed,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
