package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ChatMessageEntity
import com.example.data.local.MultiplayerRoomEntity
import com.example.ui.components.SectionHeader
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
fun MultiplayerScreen(
    isMatchmaking: Boolean,
    activeRoom: MultiplayerRoomEntity?,
    allRooms: List<MultiplayerRoomEntity>,
    chatMessages: List<ChatMessageEntity>,
    onStartRandomMatchmaking: () -> Unit,
    onCreatePrivateRoom: (modeLabel: String) -> Unit,
    onJoinRoomByCode: (String) -> Unit,
    onSelectRoom: (String?) -> Unit,
    onSimulateFriendJoin: (String) -> Unit,
    onLaunchRoomMatch: (MultiplayerRoomEntity) -> Unit,
    onSendChat: (roomCode: String, text: String, opponentName: String) -> Unit,
    onCopiedNotice: (String) -> Unit
) {
    var joinCodeInput by rememberSaveable { mutableStateOf("") }
    var chatDraft by rememberSaveable { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sync mode disclosure pill
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ElevatedOnyx,
                border = BorderStroke(1.dp, CardBorderGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Public, contentDescription = null, tint = RoyalGold)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Interactive Room Lobby & Bot-Synced Matchmaking (enable Firebase for cross-device cloud sync).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1. Random Online Matchmaking
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Random Online Matchmaking",
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneGold
                    )
                    Text(
                        text = "Instant ELO-matched duel with live score synchronization & in-match chat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onStartRandomMatchmaking,
                        enabled = !isMatchmaking,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("random_matchmaking_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGold,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isMatchmaking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = ObsidianBlack,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Finding Ranked Opponent...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Filled.Public, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("FIND ONLINE MATCH (+150 COINS)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 2. Play with Friends & Private Room with Room Code
            SectionHeader(title = "Play with Friends & Private Rooms", badge = "Room Code")

            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                border = BorderStroke(1.dp, CardBorderGold),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onCreatePrivateRoom("Play with Friends") },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("create_friend_room_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BurnishedGoldContainer,
                                contentColor = ChampagneGold
                            ),
                            border = BorderStroke(1.dp, RoyalGold),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Invite Friend")
                        }
                        Button(
                            onClick = { onCreatePrivateRoom("Private Room") },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("create_private_room_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElevatedOnyx,
                                contentColor = IvoryText
                            ),
                            border = BorderStroke(1.dp, CardBorderGold),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Private Code")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = joinCodeInput,
                            onValueChange = { joinCodeInput = it.uppercase().take(8) },
                            label = { Text("Enter Room Code") },
                            placeholder = { Text("e.g., RC7K2M") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("room_code_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalGold,
                                unfocusedBorderColor = CardBorderGold,
                                focusedLabelColor = RoyalGold,
                                focusedTextColor = IvoryText,
                                unfocusedTextColor = IvoryText
                            )
                        )
                        Button(
                            onClick = {
                                if (joinCodeInput.isNotBlank()) {
                                    onJoinRoomByCode(joinCodeInput)
                                    joinCodeInput = ""
                                }
                            },
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("join_room_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalGold,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.MeetingRoom, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Join")
                        }
                    }
                }
            }

            // 3. Active Room Lobby + Live Score + Chat
            if (activeRoom != null) {
                val opponentName = if (activeRoom.guestName != null) activeRoom.guestName else "Royal Challenger"
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                    border = BorderStroke(1.5.dp, RoyalGold),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${activeRoom.modeLabel} • ${activeRoom.roomCode}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ChampagneGold
                                )
                                Text(
                                    text = "Status: ${activeRoom.status} • Live Score ${activeRoom.hostScore} - ${activeRoom.guestScore}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldFairPlay
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(activeRoom.roomCode))
                                        onCopiedNotice("Room code ${activeRoom.roomCode} copied")
                                    },
                                    modifier = Modifier.testTag("copy_room_code_btn")
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Room Code", tint = RoyalGold)
                                }
                                IconButton(
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "Join my Royal Carrom Pro match! Room Code: ${activeRoom.roomCode}"
                                            )
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Invite Friend"))
                                    },
                                    modifier = Modifier.testTag("share_room_code_btn")
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = "Share Room Code", tint = ChampagneGold)
                                }
                            }
                        }

                        // Players Row
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedOnyx,
                            border = BorderStroke(1.dp, CardBorderGold)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Host: ${activeRoom.hostName}", color = ChampagneGold, style = MaterialTheme.typography.titleMedium)
                                Text("VS", color = RoyalGold, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = activeRoom.guestName ?: "Waiting for Friend...",
                                    color = if (activeRoom.guestName != null) EmeraldFairPlay else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (activeRoom.guestName == null) {
                                OutlinedButton(
                                    onClick = { onSimulateFriendJoin(activeRoom.roomCode) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("simulate_friend_join_btn"),
                                    border = BorderStroke(1.dp, RoyalGold)
                                ) {
                                    Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = RoyalGold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Friend Join", color = ChampagneGold)
                                }
                            }
                            Button(
                                onClick = { onLaunchRoomMatch(activeRoom) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("launch_room_match_btn"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalGold,
                                    contentColor = ObsidianBlack
                                )
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Start Match", fontWeight = FontWeight.Bold)
                            }
                        }

                        // Room Lobby Live Chat
                        Text("Room Lobby Chat", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianBlack.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, CardBorderGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        ) {
                            LazyColumn(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(chatMessages, key = { it.id }) { msg ->
                                    Text(
                                        text = "${msg.senderName}: ${msg.text}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (msg.isFromSelf) ChampagneGold else IvoryText
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = chatDraft,
                                onValueChange = { chatDraft = it.take(140) },
                                placeholder = { Text("Message room...") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lobby_chat_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RoyalGold,
                                    unfocusedBorderColor = CardBorderGold,
                                    focusedTextColor = IvoryText,
                                    unfocusedTextColor = IvoryText
                                )
                            )
                            IconButton(
                                onClick = {
                                    if (chatDraft.isNotBlank()) {
                                        onSendChat(activeRoom.roomCode, chatDraft, opponentName)
                                        chatDraft = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(RoyalGold)
                                    .testTag("lobby_chat_send")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = ObsidianBlack)
                            }
                        }
                    }
                }
            }

            if (allRooms.isNotEmpty()) {
                SectionHeader(title = "Recent Rooms", badge = "${allRooms.size}")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    allRooms.take(5).forEach { room ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectRoom(room.roomCode) },
                            colors = CardDefaults.cardColors(containerColor = RoyalSlate),
                            border = BorderStroke(1.dp, CardBorderGold),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${room.roomCode} • ${room.modeLabel}", color = ChampagneGold, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${room.hostName} vs ${room.guestName ?: "Open Slot"} • Score ${room.hostScore}-${room.guestScore}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Text(room.status, color = RoyalGold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
