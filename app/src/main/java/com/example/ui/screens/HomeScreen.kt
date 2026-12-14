package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.game.AiDifficulty
import com.example.ui.components.FairPlayBadge
import com.example.ui.components.RoyalAvatarBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BurnishedGoldContainer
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
fun HomeScreen(
    profile: UserProfileEntity?,
    canClaimDaily: Boolean,
    onPlayVsAi: (AiDifficulty) -> Unit,
    onPlayPassAndPlay: () -> Unit,
    onPlayFourPlayerVsAi: (AiDifficulty) -> Unit,
    onPlayFourPlayerPassAndPlay: () -> Unit,
    onOpenMultiplayer: () -> Unit,
    onOpenTournaments: () -> Unit,
    onOpenDailyRewards: () -> Unit,
    onOpenRankings: () -> Unit
) {
    var selectedDifficulty by rememberSaveable { mutableStateOf(AiDifficulty.MEDIUM) }
    var showRulesDialog by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Player Welcome Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, RoyalGold.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_royal_hero_banner),
                    contentDescription = "Royal Carrom Board Hero",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.94f),
                                    ObsidianBlack.copy(alpha = 0.72f),
                                    ObsidianBlack.copy(alpha = 0.35f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FairPlayBadge()
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showRulesDialog = true }
                                .testTag("open_rules_button"),
                            color = ElevatedOnyx.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, CardBorderGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = "Queen Rules",
                                    tint = RoyalGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Queen Rules",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoyalAvatarBadge(avatarIndex = profile?.avatarIndex ?: 0, size = 48.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = profile?.username ?: "Royal Striker",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ChampagneGold
                            )
                            Text(
                                text = "${profile?.rankTitle ?: "Knight"} • ELO ${profile?.eloRating ?: 1200} • ${profile?.matchesWon ?: 0} Wins",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryText.copy(alpha = 0.86f)
                            )
                        }
                    }
                }
            }

            // Daily Reward Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDailyRewards)
                    .testTag("home_daily_reward_card"),
                colors = CardDefaults.cardColors(
                    containerColor = if (canClaimDaily) BurnishedGoldContainer else RoyalSlate
                ),
                border = BorderStroke(1.dp, if (canClaimDaily) RoyalGold else CardBorderGold),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = "Daily Reward",
                        tint = if (canClaimDaily) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (canClaimDaily) "Daily Royal Reward Ready!" else "Daily Streak: Day ${profile?.dailyStreak ?: 0}/7",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (canClaimDaily) ChampagneGold else IvoryText
                        )
                        Text(
                            text = if (canClaimDaily) "Tap to claim your free Royal Coins bonus" else "Return tomorrow to keep your streak",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Daily Rewards",
                        tint = RoyalGold
                    )
                }
            }

            // 1. OFFLINE MODE
            SectionHeader(title = "Offline Mode", badge = "No Internet Needed")

            // Single Player vs AI Card
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                border = BorderStroke(1.dp, CardBorderGold),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BurnishedGoldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Computer,
                                contentDescription = null,
                                tint = RoyalGold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Single Player vs Computer",
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryText
                            )
                            Text(
                                text = "Authentic Carrom Queen rules & smart cut-shot AI",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AiDifficulty.entries.forEach { diff ->
                            val selected = diff == selectedDifficulty
                            FilterChip(
                                selected = selected,
                                onClick = { selectedDifficulty = diff },
                                label = {
                                    Text("${diff.label} (+${diff.rewardCoins})")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_diff_${diff.name.lowercase()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalGold,
                                    selectedLabelColor = ObsidianBlack,
                                    containerColor = ElevatedOnyx,
                                    labelColor = IvoryText
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = CardBorderGold,
                                    selectedBorderColor = RoyalGold
                                )
                            )
                        }
                    }

                    Button(
                        onClick = { onPlayVsAi(selectedDifficulty) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("play_vs_ai_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGold,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.SportsEsports, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PLAY VS ${selectedDifficulty.label.uppercase()} AI",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 2 Player Carrom (Same Mobile) Card
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                border = BorderStroke(1.dp, CardBorderGold),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedOnyx),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            tint = ChampagneGold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "2 Player Carrom • Offline",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                        Text(
                            text = "Pass-and-play duel on the same mobile device",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onPlayPassAndPlay,
                        border = BorderStroke(1.dp, RoyalGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("play_2p_button")
                    ) {
                        Text("Play 2P", color = ChampagneGold)
                    }
                }
            }

            // 4 Player Carrom (Doubles Team Mode) Card
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                border = BorderStroke(1.dp, CardBorderGold),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BurnishedGoldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                contentDescription = null,
                                tint = RoyalGold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "4 Player Carrom • Team Doubles",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText
                            )
                            Text(
                                text = "South & North (White) vs East & West (Black) across all 4 baselines",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onPlayFourPlayerVsAi(selectedDifficulty) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("play_4p_ai_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalGold,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "4P vs ${selectedDifficulty.label} Bots",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = onPlayFourPlayerPassAndPlay,
                            border = BorderStroke(1.dp, RoyalGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("play_4p_pass_button")
                        ) {
                            Text("4P Same Device", color = ChampagneGold)
                        }
                    }
                }
            }

            // 2. ONLINE & TOURNAMENT SHORTCUTS
            SectionHeader(title = "Arena & Championships", badge = "Live Modes")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ArenaFeatureTile(
                    title = "Online Arena",
                    subtitle = "Friends, Random & Room Codes",
                    icon = Icons.Filled.Public,
                    accentColor = RoyalGold,
                    onClick = onOpenMultiplayer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_online_tile")
                )
                ArenaFeatureTile(
                    title = "Tournaments",
                    subtitle = "Free Entry Cups & Admin",
                    icon = Icons.Filled.EmojiEvents,
                    accentColor = CrimsonQueen,
                    onClick = onOpenTournaments,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_tournament_tile")
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenRankings)
                    .testTag("home_rankings_card"),
                colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                border = BorderStroke(1.dp, CardBorderGold),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Leaderboard,
                        contentDescription = null,
                        tint = EmeraldFairPlay,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Global Player Rankings",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                        Text(
                            text = "Climb from Knight to Royal Sovereign via ELO wins",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Rankings",
                        tint = RoyalGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showRulesDialog) {
        QueenRulesDialog(onDismiss = { showRulesDialog = false })
    }
}

@Composable
private fun ArenaFeatureTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = RoyalSlate),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = IvoryText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun QueenRulesDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalSlate,
        titleContentColor = ChampagneGold,
        textContentColor = IvoryText,
        title = {
            Text("Royal Carrom & Queen Rules", style = MaterialTheme.typography.headlineMedium)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. Objective: In 2P, Player 1 pockets White coins and Player 2 pockets Black coins. In 4P Team Carrom, South & North team up on White against East & West on Black.", style = MaterialTheme.typography.bodyMedium)
                Text("2. Queen (+3 pts): Pocketing the Crimson Queen grants an immediate bonus shot. Sink one of your team's coins on the same or immediate next shot to Cover the Queen.", style = MaterialTheme.typography.bodyMedium)
                Text("3. Uncovered Queen: If you miss the covering shot or foul, the Queen returns to the board center.", style = MaterialTheme.typography.bodyMedium)
                Text("4. Striker Foul: Pocketing the striker forfeits your turn and returns 1 of your pocketed coins to the center.", style = MaterialTheme.typography.bodyMedium)
                Text("5. Fair Play: Skill-only competition. Free-entry tournaments award virtual Royal Coins & trophies only.", style = MaterialTheme.typography.bodyMedium, color = EmeraldFairPlay)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got It", color = RoyalGold)
            }
        }
    )
}
