package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ChatMessageEntity
import com.example.game.BoardState
import com.example.game.CarromConstants
import com.example.game.MatchMode
import com.example.game.PlayerSide
import com.example.game.QueenStatus
import com.example.ui.MatchConfig
import com.example.ui.components.CarromBoardCanvas
import com.example.ui.theme.BlackCoinTop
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
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WhiteCoinTop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchArenaScreen(
    boardState: BoardState,
    config: MatchConfig,
    isHumanTurn: Boolean,
    soundMuted: Boolean,
    chatMessages: List<ChatMessageEntity>,
    earnedCoinsOnWin: Int?,
    onMoveStriker: (Float) -> Unit,
    onAimUpdate: (Float, Float) -> Unit,
    onAimCancel: () -> Unit,
    onReleaseShot: () -> Unit,
    onRestartMatch: () -> Unit,
    onToggleSound: () -> Unit,
    onSendChat: (String) -> Unit,
    onExitMatch: () -> Unit
) {
    var showExitConfirm by rememberSaveable { mutableStateOf(false) }
    var showRules by rememberSaveable { mutableStateOf(false) }
    var showChatSheet by rememberSaveable { mutableStateOf(false) }

    val hasChat = config.mode == MatchMode.ONLINE_FRIEND || config.mode == MatchMode.ONLINE_RANDOM

    BackHandler {
        if (boardState.winner != null) onExitMatch() else showExitConfirm = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Match Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = {
                        if (boardState.winner != null) onExitMatch() else showExitConfirm = true
                    },
                    modifier = Modifier.testTag("match_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Exit Match",
                        tint = ChampagneGold
                    )
                }
                Column {
                    Text(
                        text = config.mode.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (config.roomCode != null) {
                        Text(
                            text = "Room: ${config.roomCode} • Live Score",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldFairPlay
                        )
                    } else if (config.mode == MatchMode.VS_COMPUTER) {
                        Text(
                            text = "${config.difficulty.label} AI • +${config.rewardCoins} Coins",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                if (hasChat) {
                    IconButton(
                        onClick = { showChatSheet = true },
                        modifier = Modifier.testTag("match_chat_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (chatMessages.isNotEmpty()) {
                                    Badge(containerColor = RoyalGold, contentColor = ObsidianBlack) {
                                        Text("${chatMessages.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = "Open Live Chat",
                                tint = RoyalGold
                            )
                        }
                    }
                }
                IconButton(onClick = { showRules = true }, modifier = Modifier.testTag("match_rules_button")) {
                    Icon(Icons.Filled.Info, contentDescription = "Rules", tint = ChampagneGold)
                }
                IconButton(onClick = onToggleSound, modifier = Modifier.testTag("match_sound_button")) {
                    Icon(
                        imageVector = if (soundMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Toggle Sound",
                        tint = if (soundMuted) MaterialTheme.colorScheme.onSurfaceVariant else RoyalGold
                    )
                }
                IconButton(onClick = onRestartMatch, modifier = Modifier.testTag("match_restart_button")) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Restart Match", tint = ChampagneGold)
                }
            }
        }

        // Responsive Arena Body
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            val isWide = maxWidth >= 680.dp && maxWidth > maxHeight
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CarromBoardCanvas(
                        boardState = boardState,
                        isHumanTurn = isHumanTurn,
                        onMoveStriker = onMoveStriker,
                        onAimUpdate = onAimUpdate,
                        onAimCancel = onAimCancel,
                        onReleaseShot = onReleaseShot,
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight()
                    )
                    Column(
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ScoreboardCard(boardState = boardState)
                        TurnAndEventCard(boardState = boardState)
                        StrikerPrecisionSlider(
                            sliderPos = boardState.striker.sliderPos,
                            isHorizontal = boardState.currentSeat.isHorizontal,
                            overlapping = boardState.striker.overlapping,
                            enabled = isHumanTurn,
                            onMoveStriker = onMoveStriker
                        )
                        if (hasChat) {
                            InlineChatPanel(
                                messages = chatMessages,
                                onSendChat = onSendChat,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ScoreboardCard(boardState = boardState)
                    TurnAndEventCard(boardState = boardState)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CarromBoardCanvas(
                            boardState = boardState,
                            isHumanTurn = isHumanTurn,
                            onMoveStriker = onMoveStriker,
                            onAimUpdate = onAimUpdate,
                            onAimCancel = onAimCancel,
                            onReleaseShot = onReleaseShot,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    StrikerPrecisionSlider(
                        sliderPos = boardState.striker.sliderPos,
                        isHorizontal = boardState.currentSeat.isHorizontal,
                        overlapping = boardState.striker.overlapping,
                        enabled = isHumanTurn,
                        onMoveStriker = onMoveStriker
                    )
                }
            }
        }
    }

    if (boardState.winner != null) {
        MatchVictoryDialog(
            boardState = boardState,
            earnedCoins = earnedCoinsOnWin,
            onPlayAgain = onRestartMatch,
            onExit = onExitMatch
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = RoyalSlate,
            title = { Text("Leave Current Match?", color = ChampagneGold) },
            text = { Text("Your current board progress will be lost.", color = IvoryText) },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onExitMatch()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonQueen)
                ) {
                    Text("Leave Match", color = IvoryText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("Keep Playing", color = RoyalGold)
                }
            }
        )
    }

    if (showRules) {
        QueenRulesDialog(onDismiss = { showRules = false })
    }

    if (showChatSheet) {
        ModalBottomSheet(
            onDismissRequest = { showChatSheet = false },
            containerColor = VelvetCharcoal
        ) {
            InlineChatPanel(
                messages = chatMessages,
                onSendChat = onSendChat,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun ScoreboardCard(boardState: BoardState) {
    val queenLabel = when (boardState.queenStatus) {
        QueenStatus.ON_BOARD -> "Queen: On Board"
        QueenStatus.PENDING_COVER_P1 -> "Queen: Cover White!"
        QueenStatus.PENDING_COVER_P2 -> "Queen: Cover Black!"
        QueenStatus.COVERED_P1 -> "Queen: White (+3)"
        QueenStatus.COVERED_P2 -> "Queen: Black (+3)"
    }
    val queenColor = when (boardState.queenStatus) {
        QueenStatus.PENDING_COVER_P1, QueenStatus.PENDING_COVER_P2 -> CrimsonQueen
        QueenStatus.COVERED_P1, QueenStatus.COVERED_P2 -> RoyalGold
        QueenStatus.ON_BOARD -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val team1Label = if (boardState.isFourPlayer) {
        val s = boardState.seatNames[com.example.game.SeatPosition.BOTTOM] ?: "You"
        val n = boardState.seatNames[com.example.game.SeatPosition.TOP] ?: "Partner"
        "$s & $n"
    } else boardState.p1Name

    val team2Label = if (boardState.isFourPlayer) {
        val e = boardState.seatNames[com.example.game.SeatPosition.RIGHT] ?: "East"
        val w = boardState.seatNames[com.example.game.SeatPosition.LEFT] ?: "West"
        "$e & $w"
    } else boardState.p2Name

    Card(
        colors = CardDefaults.cardColors(containerColor = RoyalSlate),
        border = BorderStroke(1.dp, CardBorderGold),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PlayerScoreBadge(
                    name = team1Label,
                    score = boardState.p1Score,
                    pocketed = boardState.whitePocketed,
                    isActive = boardState.currentTurn == PlayerSide.PLAYER_ONE && boardState.winner == null,
                    pieceColor = WhiteCoinTop,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = ElevatedOnyx,
                    border = BorderStroke(1.dp, queenColor.copy(alpha = 0.6f)),
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Text(
                        text = queenLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = queenColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                PlayerScoreBadge(
                    name = team2Label,
                    score = boardState.p2Score,
                    pocketed = boardState.blackPocketed,
                    isActive = boardState.currentTurn == PlayerSide.PLAYER_TWO && boardState.winner == null,
                    pieceColor = BlackCoinTop,
                    alignEnd = true,
                    modifier = Modifier.weight(1f)
                )
            }

            if (boardState.isFourPlayer) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    com.example.game.SeatPosition.entries.forEach { seat ->
                        val isSeatActive = boardState.currentSeat == seat && boardState.winner == null
                        val seatName = boardState.seatNames[seat] ?: seat.displayName
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSeatActive) BurnishedGoldContainer else ElevatedOnyx,
                            border = BorderStroke(1.dp, if (isSeatActive) RoyalGold else CardBorderGold.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "${seat.displayName.first()}: $seatName",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSeatActive) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerScoreBadge(
    name: String,
    score: Int,
    pocketed: Int,
    isActive: Boolean,
    pieceColor: Color,
    alignEnd: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) BurnishedGoldContainer else Color.Transparent)
            .border(
                width = if (isActive) 1.dp else 0.dp,
                color = if (isActive) RoyalGold else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start
    ) {
        if (!alignEnd) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(pieceColor)
                    .border(1.5.dp, RoyalGold, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge,
                color = if (isActive) ChampagneGold else IvoryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$score pts ($pocketed/9)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (alignEnd) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(pieceColor)
                    .border(1.5.dp, RoyalGold, CircleShape)
            )
        }
    }
}

@Composable
private fun TurnAndEventCard(boardState: BoardState) {
    val bannerText = boardState.lastEventBanner ?: boardState.turnBanner
    val isWarning = boardState.striker.overlapping ||
        (boardState.lastEventBanner?.contains("fouled", ignoreCase = true) == true)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isWarning) CrimsonQueen.copy(alpha = 0.2f) else ElevatedOnyx,
        border = BorderStroke(1.dp, if (isWarning) CrimsonQueen else CardBorderGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = if (boardState.striker.overlapping) {
                "Overlap detected — slide striker to an open spot on the baseline!"
            } else {
                bannerText
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (isWarning) IvoryText else ChampagneGold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun StrikerPrecisionSlider(
    sliderPos: Float,
    isHorizontal: Boolean,
    overlapping: Boolean,
    enabled: Boolean,
    onMoveStriker: (Float) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RoyalSlate),
        border = BorderStroke(1.dp, if (overlapping) CrimsonQueen else CardBorderGold),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (enabled) {
                        val axis = if (isHorizontal) "Horizontally" else "Vertically"
                        "Slide Striker $axis • Pull Back on Board to Shoot"
                    } else {
                        "Waiting for Shot..."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (enabled) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Slider(
                value = sliderPos.coerceIn(CarromConstants.BASELINE_MIN_X, CarromConstants.BASELINE_MAX_X),
                onValueChange = onMoveStriker,
                valueRange = CarromConstants.BASELINE_MIN_X..CarromConstants.BASELINE_MAX_X,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("striker_position_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = if (overlapping) CrimsonQueen else RoyalGold,
                    activeTrackColor = RoyalGold,
                    inactiveTrackColor = ElevatedOnyx
                )
            )
        }
    }
}

@Composable
private fun InlineChatPanel(
    messages: List<ChatMessageEntity>,
    onSendChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by rememberSaveable { mutableStateOf("") }
    val quickReplies = listOf("Good Luck!", "Nice Shot!", "Queen Time!", "Well Played!")

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(RoyalSlate)
            .border(1.dp, CardBorderGold, RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Live Match Chat",
            style = MaterialTheme.typography.titleMedium,
            color = ChampagneGold
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(quickReplies) { quick ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ElevatedOnyx,
                    border = BorderStroke(1.dp, CardBorderGold),
                    modifier = Modifier.clickable { onSendChat(quick) }
                ) {
                    Text(
                        text = quick,
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromSelf) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (msg.isFromSelf) BurnishedGoldContainer else ElevatedOnyx,
                        border = BorderStroke(1.dp, if (msg.isFromSelf) RoyalGold.copy(alpha = 0.5f) else Color.Transparent)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text(
                                text = msg.senderName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isFromSelf) RoyalGold else EmeraldFairPlay
                            )
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryText
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.take(120) },
                placeholder = { Text("Send message...") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("match_chat_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalGold,
                    unfocusedBorderColor = CardBorderGold,
                    focusedTextColor = IvoryText,
                    unfocusedTextColor = IvoryText
                )
            )
            IconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSendChat(draft)
                        draft = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(RoyalGold)
                    .testTag("match_chat_send")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send Chat",
                    tint = ObsidianBlack
                )
            }
        }
    }
}

@Composable
private fun MatchVictoryDialog(
    boardState: BoardState,
    earnedCoins: Int?,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit
) {
    val team1Label = if (boardState.isFourPlayer) "Team White (S & N)" else boardState.p1Name
    val team2Label = if (boardState.isFourPlayer) "Team Black (E & W)" else boardState.p2Name
    val winnerName = if (boardState.winner == PlayerSide.PLAYER_ONE) team1Label else team2Label
    AlertDialog(
        onDismissRequest = {},
        containerColor = RoyalSlate,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = RoyalGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("$winnerName Wins!", color = ChampagneGold, style = MaterialTheme.typography.headlineMedium)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = boardState.winReason ?: "Match completed",
                    style = MaterialTheme.typography.bodyLarge,
                    color = IvoryText
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ElevatedOnyx,
                    border = BorderStroke(1.dp, CardBorderGold)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("$team1Label: ${boardState.p1Score} pts", color = ChampagneGold)
                        Text("$team2Label: ${boardState.p2Score} pts", color = IvoryText)
                    }
                }
                if (earnedCoins != null && earnedCoins > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BurnishedGoldContainer,
                        border = BorderStroke(1.dp, RoyalGold)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = RoyalGold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "+$earnedCoins Royal Coins Awarded",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onPlayAgain,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianBlack),
                modifier = Modifier.testTag("victory_play_again_btn")
            ) {
                Text("Play Again")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onExit,
                border = BorderStroke(1.dp, CardBorderGold),
                modifier = Modifier.testTag("victory_exit_btn")
            ) {
                Text("Back to Lobby", color = ChampagneGold)
            }
        }
    )
}
