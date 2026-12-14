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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RoyalCarromRepository
import com.example.data.local.UserProfileEntity
import com.example.ui.components.RoyalCoinPill
import com.example.ui.theme.BurnishedGoldContainer
import com.example.ui.theme.CardBorderGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElevatedOnyx
import com.example.ui.theme.EmeraldFairPlay
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalSlate

@Composable
fun DailyRewardsScreen(
    profile: UserProfileEntity?,
    canClaimToday: Boolean,
    onClaimDailyReward: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val streak = profile?.dailyStreak ?: 0
    val nextDayIdx = if (canClaimToday) (streak % 7) else ((streak - 1).coerceAtLeast(0))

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
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("daily_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
                    }
                    Text("Daily Royal Rewards", style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
                }
                RoyalCoinPill(coins = profile?.coins ?: 0)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(30.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("7-Day Royal Check-In Streak", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                    }
                    Text(
                        text = "Check in daily to earn free virtual Royal Coins. Zero purchases or real-money wagers required.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RoyalCarromRepository.DAILY_REWARD_SCHEDULE.forEachIndexed { index, reward ->
                    val dayNum = index + 1
                    val isClaimed = index < streak && !(canClaimToday && streak == 7)
                    val isCurrent = canClaimToday && index == nextDayIdx

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isCurrent -> BurnishedGoldContainer
                                isClaimed -> ElevatedOnyx
                                else -> RoyalSlate
                            }
                        ),
                        border = BorderStroke(
                            width = if (isCurrent) 1.5.dp else 1.dp,
                            color = when {
                                isCurrent -> RoyalGold
                                isClaimed -> EmeraldFairPlay.copy(alpha = 0.5f)
                                else -> CardBorderGold
                            }
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isClaimed) Icons.Filled.CheckCircle else Icons.Filled.MonetizationOn,
                                    contentDescription = null,
                                    tint = if (isClaimed) EmeraldFairPlay else RoyalGold
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Day $dayNum" + if (dayNum == 7) " • Grand Royal Bonus" else "",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isCurrent) ChampagneGold else IvoryText
                                    )
                                    Text(
                                        text = when {
                                            isClaimed -> "Claimed"
                                            isCurrent -> "Available Today"
                                            else -> "Upcoming Streak Reward"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "+$reward Coins",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onClaimDailyReward,
                enabled = canClaimToday,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("claim_daily_reward_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalGold,
                    contentColor = ObsidianBlack,
                    disabledContainerColor = ElevatedOnyx,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.CardGiftcard, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (canClaimToday) "CLAIM +${RoyalCarromRepository.DAILY_REWARD_SCHEDULE[nextDayIdx]} COINS" else "ALREADY CLAIMED TODAY",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
