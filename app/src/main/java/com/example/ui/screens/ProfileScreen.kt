package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.UserProfileEntity
import com.example.ui.components.ROYAL_AVATARS
import com.example.ui.components.RoyalAvatarBadge
import com.example.ui.components.RoyalCoinPill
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
fun ProfileScreen(
    profile: UserProfileEntity?,
    matchHistory: List<MatchHistoryEntity>,
    soundMuted: Boolean,
    onUpdateProfile: (String, Int) -> Unit,
    onToggleSound: () -> Unit,
    onToggleAdmin: () -> Unit,
    onOpenDailyRewards: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSignOut: () -> Unit
) {
    var showEditDialog by rememberSaveable { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (profile != null) {
                // Identity Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoyalAvatarBadge(avatarIndex = profile.avatarIndex, size = 64.dp)
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(profile.username, style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
                                Text(
                                    text = "${profile.handle} • ${profile.rankTitle}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                RoyalCoinPill(coins = profile.coins)
                            }
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.testTag("edit_profile_button")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = RoyalGold)
                            }
                        }

                        // Stats Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatBox("ELO", "${profile.eloRating}", Modifier.weight(1f))
                            StatBox("Wins", "${profile.matchesWon}/${profile.matchesPlayed}", Modifier.weight(1f))
                            StatBox("Win %", "${profile.winRatePercent}%", Modifier.weight(1f))
                            StatBox("Queens", "${profile.queenCovers}", Modifier.weight(1f))
                        }
                    }
                }

                // Controls & Settings
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                    border = BorderStroke(1.dp, CardBorderGold),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenDailyRewards)
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = RoyalGold)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Daily Rewards & Streak", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                    Text("Current Streak: ${profile.dailyStreak}/7 days", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text("Claim", color = RoyalGold, style = MaterialTheme.typography.labelLarge)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sound Effects", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                            Switch(
                                checked = !soundMuted,
                                onCheckedChange = { onToggleSound() },
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalGold),
                                modifier = Modifier.testTag("profile_sound_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Tournament Organizer / Admin", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                Text("Access Admin Tournament Dashboard", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = profile.isAdmin,
                                onCheckedChange = { onToggleAdmin() },
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalGold),
                                modifier = Modifier.testTag("profile_admin_switch")
                            )
                        }

                        if (profile.isAdmin) {
                            Button(
                                onClick = onOpenAdminDashboard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("profile_open_admin_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianBlack),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Open Admin Tournament Dashboard", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Match History
                SectionHeader(title = "Recent Match History", badge = "${matchHistory.size}")
                if (matchHistory.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                        border = BorderStroke(1.dp, CardBorderGold),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = RoyalGold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "Play your first match to build your Royal Carrom record!",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    matchHistory.forEach { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                            border = BorderStroke(1.dp, CardBorderGold),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${if (item.won) "Victory" else "Defeat"} vs ${item.opponentName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (item.won) EmeraldFairPlay else CrimsonQueen
                                    )
                                    Text(
                                        text = "${item.mode} • Score ${item.userScore}-${item.opponentScore}" +
                                            if (item.queenCovered) " • Queen Covered" else "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "+${item.coinsEarned}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalGold
                                )
                            }
                        }
                    }
                }

                // Switch / Sign Out
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sign_out_button"),
                    border = BorderStroke(1.dp, CrimsonQueen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonQueen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Switch Account / Sign Out", color = CrimsonQueen)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showEditDialog && profile != null) {
        var nameInput by rememberSaveable { mutableStateOf(profile.username) }
        var avatarInput by rememberSaveable { mutableIntStateOf(profile.avatarIndex) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = RoyalSlate,
            title = { Text("Edit Royal Profile", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it.take(20) },
                        label = { Text("Player Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = CardBorderGold,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        )
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(ROYAL_AVATARS) { idx, _ ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (idx == avatarInput) 2.dp else 0.dp,
                                        color = if (idx == avatarInput) RoyalGold else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { avatarInput = idx }
                                    .padding(4.dp)
                            ) {
                                RoyalAvatarBadge(avatarIndex = idx, size = 42.dp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, avatarInput)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianBlack)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = IvoryText)
                }
            }
        )
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ElevatedOnyx,
        border = BorderStroke(1.dp, CardBorderGold)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = ChampagneGold, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
