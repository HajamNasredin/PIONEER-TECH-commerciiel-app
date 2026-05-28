package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BlueNavy
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.ColorSurfaceLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextGray
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.WarningOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PioneerInfoScreen(
    initialTab: Int = 0,
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(initialTab) }

    val mockPastProjects = listOf(
        ProjectInfo("Djerba Luxury Resort", "Application Mobile & Réservations hôtelières", "Hôtel / Maison d'hôtes", "Abonnement Elite", "2400 DT / mois", Icons.Default.Pool),
        ProjectInfo("Tunis Logistics API", "Logiciel ERP douanier & Distribution nationale", "PME / Startup", "Formule Sur-Mesure", "9800 DT", Icons.Default.PrecisionManufacturing),
        ProjectInfo("Sfax Artisanat Shop", "Plateforme E-commerce de tissage traditionnel", "Boutique / Artisanat", "Projet Unique", "3200 DT", Icons.Default.AutoAwesome),
        ProjectInfo("La Goulette Bistro App", "Système de Click & Collect & Stories de Réseaux", "Restaurant / Café", "Pack Social + Care", "1200 DT / mois", Icons.Default.RestaurantMenu)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pioneer Tech", fontWeight = FontWeight.Bold, color = BlueNavy) },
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
            // Tab row to toggle Info vs Legal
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
                    text = { Text("Notre Expérience", fontWeight = FontWeight.Bold) },
                    icon = { Icon(imageVector = Icons.Default.AssuredWorkload, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Cadre Juridique", fontWeight = FontWeight.Bold) },
                    icon = { Icon(imageVector = Icons.Default.Gavel, contentDescription = null) }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (selectedTab == 0) {
                    // TAB 0 : EXP AND PAST PROJECTS SHOWCASE
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Vision statement Card layout
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BlueNavy),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = SkyBlue,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Présentation Officielle",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Entreprise tunisienne spécialisée dans les solutions numériques intégrées pour les startups et entreprises. Portée par une direction jeune et experte de 34 ans d'âge, apportant une vision moderne de l'excellence numérique.",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 15.sp,
                                        lineHeight = 22.sp,
                                        fontStyle = FontStyle.Normal
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Divider(color = Color.White.copy(alpha = 0.15f))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Directeur Général : Slim Mansour (DG - 34 ans d'âge)",
                                        color = SkyBlue,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Showcase Header
                        item {
                            Text(
                                text = "Vitrine des Projets Réalisés",
                                color = BlueNavy,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                            )
                            Text(
                                text = "Projets majeurs déployés par Pioneer Tech sous contrat actif.",
                                color = TextGray,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }

                        // Projects grid
                        items(mockPastProjects) { proj ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = CardDefaults.outlinedCardBorder(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SkyBlueBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = proj.icon,
                                            contentDescription = null,
                                            tint = BlueNavy,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = proj.name,
                                                fontWeight = FontWeight.Bold,
                                                color = BlueNavy,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = ColorSurfaceLight),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = proj.industry,
                                                    color = TextGray,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = proj.type,
                                            color = TextDark,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "Formule choisie : " + proj.formula,
                                            color = TextGray,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    Text(
                                        text = proj.value,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SuccessGreen,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // TAB 1 : COMMISSIONS & LEGAL CLAUSES
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text(
                                text = "Commissions & Règlements",
                                color = BlueNavy,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Réglementation officielle encadrant les activités de Pioneer Tech.",
                                color = TextGray,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        // Clause 1: Versments
                        item {
                            InfoLegalCard(
                                title = "1. Versement des Commissions",
                                description = "La commission est ajoutée au prix du service (payée par le client) et versée uniquement après encaissement par Pioneer Tech, à condition que le contrat soit actif.",
                                icon = Icons.Default.Paid,
                                iconColor = SuccessGreen,
                                alertText = "La commission est subordonnée au paiement effectif total de la facture par le client."
                            )
                        }

                        // Clause 2: Non-Compete
                        item {
                            InfoLegalCard(
                                title = "2. Clause de Non-Concurrence",
                                description = "Interdiction absolue de détourner des clients ou de traiter directement avec eux sans accord écrit.",
                                icon = Icons.Default.Security,
                                iconColor = ErrorRed,
                                alertText = "PÉNALITÉ STRICTE : Égale à 3 fois la valeur totale du projet ou 24 mois d'abonnements concernés."
                            )
                        }

                        // Clause 3: Disputes
                        item {
                            InfoLegalCard(
                                title = "3. Résolution des Litiges",
                                description = "Tous les différends relatifs à la rémunération, la clientèle ou l'activité terrain seront tranchés par un organe paritaire.",
                                icon = Icons.Default.People,
                                iconColor = WarningOrange,
                                alertText = "PROCÉDURE : Gestion par un comité paritaire formé de 3 arbitres, dont la décision finale est finale et exécutoire."
                            )
                        }
                    }
                }
            }
        }
    }
}

data class ProjectInfo(
    val name: String,
    val type: String,
    val industry: String,
    val formula: String,
    val value: String,
    val icon: ImageVector
)

@Composable
fun InfoLegalCard(
    title: String,
    description: String,
    icon: ImageVector,
    iconColor: Color,
    alertText: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = BlueNavy,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = description,
                color = TextDark,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Warning Banner highlight inside the card
            Card(
                colors = CardDefaults.cardColors(containerColor = iconColor.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = alertText,
                        color = iconColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}
