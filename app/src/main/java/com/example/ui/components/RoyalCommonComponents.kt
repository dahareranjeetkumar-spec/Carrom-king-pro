package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BurnishedGoldContainer
import com.example.ui.theme.CardBorderGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonQueen
import com.example.ui.theme.DeepGold
import com.example.ui.theme.ElevatedOnyx
import com.example.ui.theme.EmeraldFairPlay
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalSlate

data class RoyalAvatarMeta(
    val title: String,
    val icon: ImageVector,
    val primaryColor: Color,
    val secondaryColor: Color
)

val ROYAL_AVATARS = listOf(
    RoyalAvatarMeta("Gold Sovereign", Icons.Filled.EmojiEvents, RoyalGold, DeepGold),
    RoyalAvatarMeta("Crimson Queen", Icons.Filled.AutoAwesome, CrimsonQueen, Color(0xFF6B0F1E)),
    RoyalAvatarMeta("Emerald Knight", Icons.Filled.Shield, EmeraldFairPlay, Color(0xFF135E33)),
    RoyalAvatarMeta("Imperial Star", Icons.Filled.Star, ChampagneGold, Color(0xFF7D5D14)),
    RoyalAvatarMeta("Royal Arbiter", Icons.Filled.Gavel, Color(0xFF64B5F6), Color(0xFF1A4773)),
    RoyalAvatarMeta("Onyx Grand", Icons.Filled.VerifiedUser, Color(0xFFCE93D8), Color(0xFF4A148C))
)

@Composable
fun RoyalAvatarBadge(
    avatarIndex: Int,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val meta = ROYAL_AVATARS[avatarIndex.coerceIn(0, ROYAL_AVATARS.lastIndex)]
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(meta.primaryColor.copy(alpha = 0.28f), meta.secondaryColor.copy(alpha = 0.55f))
                )
            )
            .border(1.5.dp, meta.primaryColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = meta.icon,
            contentDescription = meta.title,
            tint = meta.primaryColor,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

@Composable
fun RoyalCoinPill(
    coins: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(50),
        color = BurnishedGoldContainer,
        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = "Royal Coins",
                tint = RoyalGold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "%,d".format(coins),
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGold
            )
        }
    }
}

@Composable
fun FairPlayBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = EmeraldFairPlay.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, EmeraldFairPlay.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.VerifiedUser,
                contentDescription = "Fair Play Verified",
                tint = EmeraldFairPlay,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "Fair Play • Free Entry • No Gambling",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldFairPlay,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun RoyalTopHeader(
    title: String,
    subtitle: String? = null,
    coins: Int,
    soundMuted: Boolean,
    hasDailyClaim: Boolean,
    onToggleSound: () -> Unit,
    onOpenDaily: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box {
                IconButton(
                    onClick = onOpenDaily,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ElevatedOnyx)
                        .border(1.dp, if (hasDailyClaim) RoyalGold else CardBorderGold, CircleShape)
                        .testTag("daily_reward_top_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = "Daily Rewards",
                        tint = if (hasDailyClaim) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (hasDailyClaim) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(CrimsonQueen)
                            .border(1.dp, ObsidianBlack, CircleShape)
                    )
                }
            }
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ElevatedOnyx)
                    .border(1.dp, CardBorderGold, CircleShape)
                    .testTag("sound_toggle_btn")
            ) {
                Icon(
                    imageVector = if (soundMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (soundMuted) "Unmute sound" else "Mute sound",
                    tint = if (soundMuted) MaterialTheme.colorScheme.onSurfaceVariant else RoyalGold,
                    modifier = Modifier.size(20.dp)
                )
            }
            RoyalCoinPill(coins = coins, onClick = onOpenDaily)
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    badge: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = IvoryText,
            fontWeight = FontWeight.Bold
        )
        if (badge != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = RoyalSlate,
                border = BorderStroke(1.dp, CardBorderGold)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
