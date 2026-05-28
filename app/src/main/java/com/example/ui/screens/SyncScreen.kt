package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.PioneerViewModel
import com.example.ui.theme.BlueNavy
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.ColorSurfaceLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextGray
import com.example.ui.theme.WarningOrange
import com.example.ui.theme.ErrorRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncScreen(
    viewModel: PioneerViewModel,
    onNavigateBack: () -> Unit
) {
    val clientDevisList by viewModel.clientDevisList.collectAsState()
    val rapportList by viewModel.rapportList.collectAsState()
    val isOnline by viewModel.isInternetOnline.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val syncEvent by viewModel.syncSuccessEvent.collectAsState()

    val unsyncedDevis = clientDevisList.count { !it.synced }
    val unsyncedRapports = rapportList.count { !it.synced }
    val totalUnsynced = unsyncedDevis + unsyncedRapports

    val syncedDevis = clientDevisList.count { it.synced }
    val syncedRapports = rapportList.count { it.synced }
    val totalSynced = syncedDevis + syncedRapports

    // Simulated logs output based on syncing state
    var logConsoleLines by remember { mutableStateOf(listOf("Local technical engine initialized successfully.")) }

    LaunchedEffect(isSyncing) {
        if (isSyncing) {
            logConsoleLines = listOf(
                "[SQLITE] Scanning unsynced tables...",
                "[HTTP] Found $unsyncedDevis Client devis records cached.",
                "[HTTP] Found $unsyncedRapports Daily reports cached.",
                "[API] Opening gateway channel with Pioneer Tech Tables ...",
                "[MUTATION] Mapping fields to Google Sheets rows in background...",
                "[STREAMS] Formatting JSON fields for Jotform API payload...",
                "[STATUS] Transmitting blocks safely..."
            )
        } else if (totalUnsynced == 0 && totalSynced > 0) {
            logConsoleLines = listOf(
                "[SQLITE] Database is fully clean.",
                "[AUTOSTREAMS] Sync channel listening (Connected).",
                "[OK] SQLite and Google Sheets are 100% in-sync."
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mode Technique Sync", fontWeight = FontWeight.Bold, color = BlueNavy) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Retour", tint = BlueNavy)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Description
            item {
                Text(
                    text = "Technologie Hors-ligne Native",
                    color = BlueNavy,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Saisissez vos contrats sur le terrain en toute sérénité. L'application met vos modifications en file d'attente et réalise l'injection automatique dès le retour de la connexion.",
                    color = TextGray,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Connection Toggle Control Panel
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder(),
                    shape = RoundedCornerShape(16.dp)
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
                                    text = "État de la Connexion",
                                    fontWeight = FontWeight.Bold,
                                    color = BlueNavy,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = if (isOnline) "Simulé en ligne (4G Pioneer Tech)" else "Hors-ligne simulé (Zone blanche)",
                                    color = TextGray,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Switch(
                                checked = isOnline,
                                onCheckedChange = { viewModel.toggleInternetState() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = SuccessGreen,
                                    checkedTrackColor = SuccessGreen.copy(alpha = 0.3f),
                                    uncheckedThumbColor = WarningOrange,
                                    uncheckedTrackColor = WarningOrange.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.testTag("connection_switch")
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isOnline) Icons.Default.CellTower else Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = if (isOnline) SuccessGreen else WarningOrange,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isOnline) {
                                    "La synchronisation des modifications s'effectue automatiquement en arrière-plan."
                                } else {
                                    "Toutes les saisies sont actuellement sauvegardées de manière sécurisée en local."
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isOnline) SuccessGreen else WarningOrange
                            )
                        }
                    }
                }
            }

            // Database Sync Queue Stats cards
            item {
                Text(
                    text = "File d'attente Devis & Rapports",
                    color = BlueNavy,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Cache Unsynced status card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = androidx.compose.ui.graphics.SolidColor(
                                if (totalUnsynced > 0) WarningOrange else Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("A synchroniser", color = TextGray, style = MaterialTheme.typography.labelSmall)
                                Icon(imageVector = Icons.Default.HourglassEmpty, contentDescription = null, tint = WarningOrange, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "$totalUnsynced",
                                fontWeight = FontWeight.ExtraBold,
                                color = if (totalUnsynced > 0) WarningOrange else BlueNavy,
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Devis: $unsyncedDevis \nRapports: $unsyncedRapports",
                                color = TextGray,
                                fontSize = 10.sp,
                                lineHeight = 13.sp
                            )
                        }
                    }

                    // Synced records card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Synchronisés", color = TextGray, style = MaterialTheme.typography.labelSmall)
                                Icon(imageVector = Icons.Default.DoneAll, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "$totalSynced",
                                fontWeight = FontWeight.ExtraBold,
                                color = SuccessGreen,
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Devis: $syncedDevis \nRapports: $syncedRapports",
                                color = TextGray,
                                fontSize = 10.sp,
                                lineHeight = 13.sp
                            )
                        }
                    }
                }
            }

            // Sync Dialog Response Banner if it was completed
            if (syncEvent != null) {
                item {
                    val isSuccess = syncEvent?.contains("réussie") == true
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSuccess) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                        ),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = androidx.compose.ui.graphics.SolidColor(
                                if (isSuccess) SuccessGreen else ErrorRed
                            )
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isSuccess) Icons.Default.CheckCircle else Icons.Default.Info,
                                        contentDescription = null,
                                        tint = if (isSuccess) SuccessGreen else ErrorRed
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (isSuccess) "Opération Réussie" else "Notification",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSuccess) SuccessGreen else ErrorRed
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.dismissSyncSuccess() },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = syncEvent ?: "",
                                color = TextDark,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Trigger action Button for manual forcing
            item {
                Button(
                    onClick = { viewModel.triggerSync() },
                    colors = ButtonDefaults.buttonColors(containerColor = BlueNavy),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isSyncing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("force_sync_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Transmission en cours...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = Icons.Default.Sync, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Forcer la Synchronisation", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Technical Output Debug logs (the terminal look)
            item {
                Text(
                    text = "Console Trace - Pioneer Tech API",
                    color = BlueNavy,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color.Green, RoundedCornerShape(50))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "LIVE CONSOLE_PIPE",
                                    color = Color.LightGray,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Text(
                                text = "Baud: 115200",
                                color = Color.Gray,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        logConsoleLines.forEach { line ->
                            Text(
                                text = ">> $line",
                                color = if (line.contains("Erreur") || line.contains("Error")) Color(0xFFFCA5A5) else if (line.contains("OK") || line.contains("success")) Color.Green else Color.White,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
