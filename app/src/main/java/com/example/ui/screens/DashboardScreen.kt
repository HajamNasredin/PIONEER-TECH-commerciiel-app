package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.PioneerViewModel
import com.example.ui.theme.BlueNavy
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningOrange
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ColorSurfaceLight
import com.example.ui.theme.TextGray

@Composable
fun DashboardScreen(
    viewModel: PioneerViewModel,
    onNavigateToDevis: () -> Unit,
    onNavigateToRapports: () -> Unit,
    onNavigateToNotreExp: () -> Unit,
    onNavigateToCommissions: () -> Unit,
    onNavigateToSync: () -> Unit
) {
    val clientDevisList by viewModel.clientDevisList.collectAsState()
    val rapportList by viewModel.rapportList.collectAsState()
    val isOnline by viewModel.isInternetOnline.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()

    // Real-time calculated counters
    val totalDevis = clientDevisList.size
    val totalRapports = rapportList.size
    val unsyncedDevisCount = clientDevisList.count { !it.synced }
    val unsyncedRapportCount = rapportList.count { !it.synced }
    val totalUnsynced = unsyncedDevisCount + unsyncedRapportCount

    // Calculations
    val totalVolume = clientDevisList.sumOf { it.totalAmount }
    val potentialCommission = clientDevisList.sumOf { it.commissionAmount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Greeting Header Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BlueNavy),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("welcome_banner")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PIONEER TECH",
                                color = SkyBlue,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Portail Commercial",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.BusinessCenter,
                                contentDescription = "Commercial Profile Icon",
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = Color.White.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "User Icon",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = viewModel.repName,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "Tunis, TN",
                            color = Color.White.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Live Mode Technique / Synchronisation Bar
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isOnline) Color(0xFFF0FDF4) else Color(0xFFFFF7ED)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToSync() }
                    .testTag("sync_banner"),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(
                        if (isOnline) SuccessGreen.copy(alpha = 0.3f) else WarningOrange.copy(alpha = 0.3f)
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isOnline) SuccessGreen else WarningOrange)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isOnline) "Mode Connecté (En Ligne)" else "Mode Hors-Ligne (Terrain)",
                                fontWeight = FontWeight.Bold,
                                color = BlueNavy,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = if (totalUnsynced > 0) "$totalUnsynced rapport(s) local/locaux en attente" else "Toutes les données sont synchronisées",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Button(
                        onClick = { viewModel.toggleInternetState() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isOnline) WarningOrange else SuccessGreen
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 1.dp)
                    ) {
                        Text(
                            text = if (isOnline) "Passer Offline" else "Simuler Online",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Key Business Metrics
        item {
            Text(
                text = "Performance Terrain",
                color = BlueNavy,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "Deals Signés",
                    value = "$totalDevis",
                    description = "Prospects convertis",
                    icon = Icons.Default.AddBusiness,
                    iconColor = SkyBlue,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Commissions",
                    value = "%.0f DT".format(potentialCommission),
                    description = "Potentiel à valider",
                    icon = Icons.Default.MonetizationOn,
                    iconColor = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "Volume Total",
                    value = "%.0f DT".format(totalVolume),
                    description = "Valeur des devis",
                    icon = Icons.Default.TrendingUp,
                    iconColor = BlueNavy,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Rapports Visite",
                    value = "$totalRapports",
                    description = "Activités saisies",
                    icon = Icons.Default.FactCheck,
                    iconColor = WarningOrange,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Action shortcuts block
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Raccourcis Actions",
                color = BlueNavy,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionShortcutCard(
                        title = "Nouveau Devis",
                        subtitle = "Prospect & Simulateur",
                        icon = Icons.Default.Calculate,
                        backgroundColor = BlueNavy,
                        textColor = Color.White,
                        onClick = onNavigateToDevis,
                        modifier = Modifier.weight(1f).testTag("shortcut_devis")
                    )
                    ActionShortcutCard(
                        title = "Rapport Visite",
                        subtitle = "Saisir le terrain",
                        icon = Icons.Default.EditNote,
                        backgroundColor = Color.White,
                        textColor = BlueNavy,
                        border = true,
                        onClick = onNavigateToRapports,
                        modifier = Modifier.weight(1f).testTag("shortcut_rapport")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionShortcutCard(
                        title = "Notre Identité",
                        subtitle = "Expérience & Projets",
                        icon = Icons.Default.Star,
                        backgroundColor = Color.White,
                        textColor = BlueNavy,
                        border = true,
                        onClick = onNavigateToNotreExp,
                        modifier = Modifier.weight(1f)
                    )
                    ActionShortcutCard(
                        title = "Contrats & Droits",
                        subtitle = "Commissions & Règlements",
                        icon = Icons.Default.Gavel,
                        backgroundColor = Color.White,
                        textColor = BlueNavy,
                        border = true,
                        onClick = onNavigateToCommissions,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Privacy Warning & Notice
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = ColorSurfaceLight),
                border = CardDefaults.outlinedCardBorder(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Confidentiality Policy Shield",
                        tint = BlueNavy,
                        modifier = Modifier
                            .size(24.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Confidentialité Pioneer Tech",
                            fontWeight = FontWeight.Bold,
                            color = BlueNavy,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Conformément à la politique d'accès confidentiel, vous ne visualisez que vos propres rapports et devis. Les données globales restent chiffrées.",
                            color = TextGray,
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    description: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = TextGray,
                    fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.bodySmall
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                color = BlueNavy,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                color = TextGray,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
fun ActionShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    backgroundColor: Color,
    textColor: Color,
    border: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = if (border) CardDefaults.outlinedCardBorder() else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .height(96.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (backgroundColor == Color.White) BlueNavy else Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = if (backgroundColor == Color.White) SkyBlue else Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = subtitle,
                    color = if (backgroundColor == Color.White) TextGray else Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
