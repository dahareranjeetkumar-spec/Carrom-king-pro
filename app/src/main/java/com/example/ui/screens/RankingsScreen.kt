package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.LeaderboardPlayerEntity
import com.example.ui.components.FairPlayBadge
import com.example.ui.components.RoyalAvatarBadge
import com.example.ui.components.RoyalCoinPill
import com.example.ui.theme.BurnishedGoldContainer
import com.example.ui.theme.CardBorderGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElevatedOnyx
import com.example.ui.theme.IvoryText
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalSlate

@Composable
fun RankingsScreen(
    leaderboard: List<LeaderboardPlayerEntity>
) {
    val topThree = leaderboard.take(3)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Leaderboard, contentDescription = null, tint = RoyalGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Royal Global Rankings", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                        }
                        FairPlayBadge()
                    }

                    // Top 3 Royal Podium
                    if (topThree.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            topThree.forEachIndexed { idx, p ->
                                val medalColor = when (idx) {
                                    0 -> RoyalGold
                                    1 -> Color(0xFFD0D5DD)
                                    else -> Color(0xFFCD7F32)
                                }
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("podium_rank_${idx + 1}"),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (p.isCurrentUser) BurnishedGoldContainer else RoyalSlate
                                    ),
                                    border = BorderStroke(1.2.dp, medalColor),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.EmojiEvents,
                                            contentDescription = "Rank ${idx + 1}",
                                            tint = medalColor,
                                            modifier = Modifier.size(if (idx == 0) 26.dp else 20.dp)
                                        )
                                        RoyalAvatarBadge(avatarIndex = p.avatarIndex, size = if (idx == 0) 50.dp else 42.dp)
                                        Text(
                                            text = p.username,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ChampagneGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(shape = RoundedCornerShape(50), color = ElevatedOnyx) {
                                            Text(
                                                text = "ELO ${p.eloRating}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = medalColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            itemsIndexed(leaderboard, key = { _, item -> item.id }) { idx, player ->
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
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(36.dp)
                        )
                        RoyalAvatarBadge(avatarIndex = player.avatarIndex, size = 40.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (player.isCurrentUser) "${player.username} (You)" else player.username,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (player.isCurrentUser) ChampagneGold else IvoryText
                            )
                            Text(
                                text = "${player.wins} Wins • ELO ${player.eloRating}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        RoyalCoinPill(coins = player.coins)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
