package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import com.example.data.local.UserProfileEntity
import com.example.ui.components.FairPlayBadge
import com.example.ui.components.ROYAL_AVATARS
import com.example.ui.components.RoyalAvatarBadge
import com.example.ui.components.RoyalCoinPill
import com.example.ui.theme.CardBorderGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElevatedOnyx
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalSlate
import com.example.ui.theme.VelvetCharcoal

@Composable
fun AuthLoginScreen(
    existingProfiles: List<UserProfileEntity>,
    onCreateAndLogin: (username: String, avatarIndex: Int) -> Unit,
    onSignInExisting: (userId: String) -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var selectedAvatar by rememberSaveable { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianBlack, VelvetCharcoal, ObsidianBlack)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Art Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, RoyalGold.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_royal_hero_banner),
                    contentDescription = "Royal Carrom Pro Board Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.92f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    FairPlayBadge()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ROYAL CARROM PRO",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ChampagneGold
                    )
                    Text(
                        text = "Precision Striker Physics • Queen Rules • Tournaments",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText.copy(alpha = 0.85f)
                    )
                }
            }

            // Existing Local Profiles
            if (existingProfiles.isNotEmpty()) {
                Text(
                    text = "CONTINUE AS ROYAL PLAYER",
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalGold
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    existingProfiles.forEach { profile ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSignInExisting(profile.id) }
                                .testTag("existing_profile_${profile.id}"),
                            colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                            border = BorderStroke(1.dp, CardBorderGold),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RoyalAvatarBadge(avatarIndex = profile.avatarIndex, size = 48.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile.username,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IvoryText
                                    )
                                    Text(
                                        text = "${profile.rankTitle} • ELO ${profile.eloRating}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                RoyalCoinPill(coins = profile.coins)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Login,
                                    contentDescription = "Sign In",
                                    tint = RoyalGold
                                )
                            }
                        }
                    }
                }
            }

            // Create New Player Account Card
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.PersonAdd,
                            contentDescription = null,
                            tint = RoyalGold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (existingProfiles.isEmpty()) "Enter the Royal Arena" else "Create New Player Profile",
                            style = MaterialTheme.typography.titleLarge,
                            color = ChampagneGold
                        )
                    }

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it.take(20) },
                        label = { Text("Player Name") },
                        placeholder = { Text("e.g., Royal Striker") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_username_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = CardBorderGold,
                            focusedLabelColor = RoyalGold,
                            cursorColor = RoyalGold,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        )
                    )

                    Text(
                        text = "Choose Your Royal Crest",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        itemsIndexed(ROYAL_AVATARS) { index, meta ->
                            val selected = index == selectedAvatar
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) ElevatedOnyx else Color.Transparent)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) RoyalGold else Color.Transparent,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { selectedAvatar = index }
                                    .padding(8.dp)
                                    .testTag("avatar_choice_$index")
                            ) {
                                RoyalAvatarBadge(avatarIndex = index, size = 46.dp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = meta.title.split(" ").first(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onCreateAndLogin(
                                username.ifBlank { "Royal Striker" },
                                selectedAvatar
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("enter_arena_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGold,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ENTER ROYAL ARENA (+1,500 COINS)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        color = ElevatedOnyx,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Note: Profiles, Coins, Tournaments & Rooms run in local persistence mode on this device (cloud sync requires Firebase).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}
