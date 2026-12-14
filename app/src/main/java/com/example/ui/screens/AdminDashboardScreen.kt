package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentMatchEntity
import com.example.ui.components.FairPlayBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardBorderGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonQueen
import com.example.ui.theme.ElevatedOnyx
import com.example.ui.theme.EmeraldFairPlay
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalSlate

@Composable
fun AdminDashboardScreen(
    tournaments: List<TournamentEntity>,
    matches: List<TournamentMatchEntity>,
    onCreateTournament: (title: String, prizeCoins: Int, maxPlayers: Int) -> Unit,
    onAdvanceTournament: (TournamentEntity) -> Unit,
    onToggleFairPlay: (String) -> Unit,
    onDeclareMatchWinner: (matchId: String, winnerIsP1: Boolean) -> Unit,
    onDeleteTournament: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var titleInput by rememberSaveable { mutableStateOf("") }
    var prizeInput by rememberSaveable { mutableStateOf("2500") }
    var playersInput by rememberSaveable { mutableStateOf("8") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
                    }
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = RoyalGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Admin Dashboard", style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
                }
            }

            FairPlayBadge()

            // KPI Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminKpiCard("Tournaments", "${tournaments.size}", Modifier.weight(1f))
                AdminKpiCard("Live Matches", "${matches.count { it.status == "LIVE" }}", Modifier.weight(1f))
                AdminKpiCard("Entry Fee", "FREE", Modifier.weight(1f))
            }

            // Create New Free-Entry Tournament
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Create Free-Entry Tournament", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it.take(36) },
                        label = { Text("Tournament Title") },
                        placeholder = { Text("e.g., Sovereign Weekend Cup") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_tour_title_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = CardBorderGold,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = prizeInput,
                            onValueChange = { prizeInput = it.filter(Char::isDigit).take(5) },
                            label = { Text("Virtual Coins Prize") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalGold,
                                unfocusedBorderColor = CardBorderGold,
                                focusedTextColor = IvoryText,
                                unfocusedTextColor = IvoryText
                            )
                        )
                        OutlinedTextField(
                            value = playersInput,
                            onValueChange = { playersInput = it.filter(Char::isDigit).take(2) },
                            label = { Text("Max Players") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalGold,
                                unfocusedBorderColor = CardBorderGold,
                                focusedTextColor = IvoryText,
                                unfocusedTextColor = IvoryText
                            )
                        )
                    }
                    Button(
                        onClick = {
                            onCreateTournament(
                                titleInput.ifBlank { "Royal Weekend Cup" },
                                prizeInput.toIntOrNull() ?: 2500,
                                playersInput.toIntOrNull() ?: 8
                            )
                            titleInput = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_create_tour_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianBlack),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.AddCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Publish Free-Entry Cup", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Manage Tournaments
            SectionHeader(title = "Manage Tournaments", badge = "${tournaments.size}")
            tournaments.forEach { t ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                    border = BorderStroke(1.dp, CardBorderGold),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t.title, style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                Text(
                                    "${t.status} • ${t.currentRound} • ${t.registeredCount}/${t.maxPlayers} players",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onDeleteTournament(t.id) },
                                modifier = Modifier.testTag("admin_delete_${t.id}")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete Tournament", tint = CrimsonQueen)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onToggleFairPlay(t.id) },
                                border = BorderStroke(1.dp, if (t.fairPlayVerified) EmeraldFairPlay else CardBorderGold),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = if (t.fairPlayVerified) EmeraldFairPlay else IvoryText)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (t.fairPlayVerified) "Fair-Play On" else "Verify", color = IvoryText)
                            }
                            if (t.status != "COMPLETED") {
                                Button(
                                    onClick = { onAdvanceTournament(t) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianBlack),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_advance_${t.id}")
                                ) {
                                    Icon(Icons.Filled.FastForward, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Advance", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Adjudicate Active / Upcoming Matches
            val openMatches = matches.filter { it.status != "COMPLETED" }
            if (openMatches.isNotEmpty()) {
                SectionHeader(title = "Adjudicate Bracket Matches", badge = "${openMatches.size}")
                openMatches.forEach { m ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                        border = BorderStroke(1.dp, CardBorderGold),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${m.roundLabel} • ${m.player1Name} vs ${m.player2Name}", color = IvoryText, style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onDeclareMatchWinner(m.id, true) },
                                    border = BorderStroke(1.dp, RoyalGold),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Crown ${m.player1Name.split(" ").first()}", color = ChampagneGold)
                                }
                                OutlinedButton(
                                    onClick = { onDeclareMatchWinner(m.id, false) },
                                    border = BorderStroke(1.dp, RoyalGold),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Crown ${m.player2Name.split(" ").first()}", color = ChampagneGold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AdminKpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ElevatedOnyx,
        border = BorderStroke(1.dp, CardBorderGold)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = ChampagneGold, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
