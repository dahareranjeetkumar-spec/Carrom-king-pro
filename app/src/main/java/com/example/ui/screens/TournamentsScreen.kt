package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LeaderboardPlayerEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentMatchEntity
import com.example.ui.components.FairPlayBadge
import com.example.ui.components.RoyalAvatarBadge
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
fun TournamentsScreen(
    tournaments: List<TournamentEntity>,
    matches: List<TournamentMatchEntity>,
    leaderboard: List<LeaderboardPlayerEntity>,
    isAdmin: Boolean,
    onToggleRegistration: (String) -> Unit,
    onPlayTournamentMatch: (TournamentMatchEntity, TournamentEntity?) -> Unit,
    onOpenAdminDashboard: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Cups", "Schedule", "Standings", "Winners")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Championship Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, RoyalGold.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_tournament_banner),
                    contentDescription = "Royal Tournament Trophy",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.94f), ObsidianBlack.copy(alpha = 0.45f))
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
                        if (isAdmin) {
                            OutlinedButton(
                                onClick = onOpenAdminDashboard,
                                border = BorderStroke(1.dp, RoyalGold),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("open_admin_dashboard_btn")
                            ) {
                                Icon(
                                    Icons.Filled.AdminPanelSettings,
                                    contentDescription = "Admin Dashboard",
                                    tint = RoyalGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Admin", color = ChampagneGold, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Column {
                        Text(
                            text = "ROYAL CHAMPIONSHIPS",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChampagneGold
                        )
                        Text(
                            text = "Free Entry Tournaments • Skill Brackets • Virtual Coins",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryText.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Tab Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val selected = selectedTab == idx
                    FilterChip(
                        selected = selected,
                        onClick = { selectedTab = idx },
                        label = { Text(label) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tournament_tab_$idx"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalGold,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = RoyalSlate,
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

            when (selectedTab) {
                0 -> {
                    // Free Entry Tournaments & Registration
                    tournaments.forEach { t ->
                        val userLiveMatch = matches.firstOrNull {
                            it.tournamentId == t.id && it.involvesUser && it.status == "LIVE"
                        }
                        TournamentCard(
                            tournament = t,
                            userLiveMatch = userLiveMatch,
                            onToggleRegistration = { onToggleRegistration(t.id) },
                            onPlayMatch = { match -> onPlayTournamentMatch(match, t) }
                        )
                    }
                }
                1 -> {
                    // Match Schedule
                    if (matches.isEmpty()) {
                        Text("No matches scheduled yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        matches.forEach { match ->
                            val parent = tournaments.firstOrNull { it.id == match.tournamentId }
                            TournamentMatchCard(
                                tournamentTitle = parent?.title ?: "Royal Cup",
                                match = match,
                                onPlay = { onPlayTournamentMatch(match, parent) }
                            )
                        }
                    }
                }
                2 -> {
                    // Tournament & Global Leaderboard
                    leaderboard.forEachIndexed { idx, player ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (player.isCurrentUser) BurnishedGoldContainer else RoyalSlate
                            ),
                            border = BorderStroke(1.dp, if (player.isCurrentUser) RoyalGold else CardBorderGold),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (idx < 3) RoyalGold else IvoryText,
                                    modifier = Modifier.width(34.dp)
                                )
                                RoyalAvatarBadge(avatarIndex = player.avatarIndex, size = 38.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (player.isCurrentUser) "${player.username} (You)" else player.username,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (player.isCurrentUser) ChampagneGold else IvoryText
                                    )
                                    Text(
                                        text = "${player.wins} Wins • ${player.coins} Coins",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "ELO ${player.eloRating}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalGold
                                )
                            }
                        }
                    }
                }
                3 -> {
                    // Winner Results
                    val completedTournaments = tournaments.filter { it.status == "COMPLETED" || it.winnerName != null }
                    val completedMatches = matches.filter { it.status == "COMPLETED" }

                    if (completedTournaments.isEmpty() && completedMatches.isEmpty()) {
                        Text("No completed championships yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    completedTournaments.forEach { t ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BurnishedGoldContainer),
                            border = BorderStroke(1.5.dp, RoyalGold),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.EmojiEvents,
                                    contentDescription = "Champion",
                                    tint = RoyalGold,
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(t.title, style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                                    Text(
                                        text = "Champion: ${t.winnerName ?: "TBD"}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IvoryText
                                    )
                                    Text(
                                        text = "Virtual Prize Pool: ${t.prizePoolCoins} Royal Coins",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = EmeraldFairPlay
                                    )
                                }
                            }
                        }
                    }
                    completedMatches.forEach { m ->
                        TournamentMatchCard(
                            tournamentTitle = tournaments.firstOrNull { it.id == m.tournamentId }?.title ?: "Championship",
                            match = m,
                            onPlay = {}
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TournamentCard(
    tournament: TournamentEntity,
    userLiveMatch: TournamentMatchEntity?,
    onToggleRegistration: () -> Unit,
    onPlayMatch: (TournamentMatchEntity) -> Unit
) {
    val statusColor = when (tournament.status) {
        "LIVE" -> CrimsonQueen
        "COMPLETED" -> EmeraldFairPlay
        else -> RoyalGold
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = RoyalSlate),
        border = BorderStroke(1.dp, CardBorderGold),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, statusColor)
                ) {
                    Text(
                        text = "${tournament.status} • ${tournament.currentRound}",
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (tournament.fairPlayVerified) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = EmeraldFairPlay, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("FREE ENTRY", style = MaterialTheme.typography.labelSmall, color = EmeraldFairPlay)
                    }
                }
            }

            Text(tournament.title, style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
            Text(tournament.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Players: ${tournament.registeredCount}/${tournament.maxPlayers}",
                        style = MaterialTheme.typography.labelSmall,
                        color = IvoryText
                    )
                    Text(
                        "Prize: ${tournament.prizePoolCoins} Royal Coins",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalGold
                    )
                }
                LinearProgressIndicator(
                    progress = { (tournament.registeredCount.toFloat() / tournament.maxPlayers.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = RoyalGold,
                    trackColor = ElevatedOnyx
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (tournament.status != "COMPLETED") {
                    Button(
                        onClick = onToggleRegistration,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("register_tournament_${tournament.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (tournament.isUserRegistered) ElevatedOnyx else RoyalGold,
                            contentColor = if (tournament.isUserRegistered) EmeraldFairPlay else ObsidianBlack
                        ),
                        border = if (tournament.isUserRegistered) BorderStroke(1.dp, EmeraldFairPlay) else null,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (tournament.isUserRegistered) Icons.Filled.CheckCircle else Icons.Filled.MilitaryTech,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (tournament.isUserRegistered) "Registered (Free)" else "Register Free",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (userLiveMatch != null) {
                    Button(
                        onClick = { onPlayMatch(userLiveMatch) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("play_tournament_match_${userLiveMatch.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonQueen,
                            contentColor = IvoryText
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Play Match", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TournamentMatchCard(
    tournamentTitle: String,
    match: TournamentMatchEntity,
    onPlay: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RoyalSlate),
        border = BorderStroke(1.dp, if (match.status == "LIVE") CrimsonQueen else CardBorderGold),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$tournamentTitle • ${match.roundLabel}",
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalGold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(match.scheduledTimeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(match.player1Name, style = MaterialTheme.typography.titleMedium, color = ChampagneGold, modifier = Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(8.dp), color = ElevatedOnyx) {
                    Text(
                        text = if (match.status == "COMPLETED") "${match.player1Score} - ${match.player2Score}" else "VS",
                        style = MaterialTheme.typography.labelMedium,
                        color = IvoryText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = match.player2Name,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }

            if (match.winnerName != null) {
                Text(
                    text = "Winner: ${match.winnerName}",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldFairPlay
                )
            } else if (match.status == "LIVE" && match.involvesUser) {
                Button(
                    onClick = onPlay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianBlack)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Enter Live Bracket Match", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
