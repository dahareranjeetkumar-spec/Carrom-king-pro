package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.audio.SoundEffectsManager
import com.example.data.RoyalCarromRepository
import com.example.data.local.RoyalCarromDatabase
import com.example.data.preferences.SettingsPreferences
import com.example.game.AiDifficulty
import com.example.game.MatchMode
import com.example.game.PlayerSide
import com.example.game.QueenStatus
import com.example.game.SeatPosition
import com.example.ui.components.RoyalTopHeader
import com.example.ui.navigation.CarromRoutes
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthLoginScreen
import com.example.ui.screens.DailyRewardsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatchArenaScreen
import com.example.ui.screens.MultiplayerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RankingsScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.theme.BurnishedGoldContainer
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedGoldText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalSlate
import com.example.ui.theme.VelvetCharcoal

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val MAIN_TABS = listOf(
    BottomNavTab(CarromRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(CarromRoutes.MULTIPLAYER, "Online", Icons.Filled.Public, Icons.Outlined.Public),
    BottomNavTab(CarromRoutes.TOURNAMENTS, "Cups", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    BottomNavTab(CarromRoutes.RANKINGS, "Ranks", Icons.Filled.Leaderboard, Icons.Outlined.Leaderboard),
    BottomNavTab(CarromRoutes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun RoyalCarromApp() {
    val context = LocalContext.current
    val soundManager = remember { SoundEffectsManager() }

    val hubViewModel: RoyalHubViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = RoyalCarromDatabase.getInstance(app)
                val prefs = SettingsPreferences(app)
                RoyalHubViewModel(RoyalCarromRepository(db.carromDao(), prefs), soundManager)
            }
        }
    )

    val matchViewModel: CarromMatchViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                CarromMatchViewModel(soundManager)
            }
        }
    )

    val activeUserId by hubViewModel.activeUserId.collectAsStateWithLifecycle()
    val allProfiles by hubViewModel.allProfiles.collectAsStateWithLifecycle()
    val activeProfile by hubViewModel.activeProfile.collectAsStateWithLifecycle()
    val soundMuted by hubViewModel.soundMuted.collectAsStateWithLifecycle()
    val leaderboard by hubViewModel.leaderboard.collectAsStateWithLifecycle()
    val tournaments by hubViewModel.tournaments.collectAsStateWithLifecycle()
    val tournamentMatches by hubViewModel.tournamentMatches.collectAsStateWithLifecycle()
    val matchHistory by hubViewModel.matchHistory.collectAsStateWithLifecycle()
    val rooms by hubViewModel.rooms.collectAsStateWithLifecycle()
    val activeRoom by hubViewModel.activeRoom.collectAsStateWithLifecycle()
    val activeRoomChat by hubViewModel.activeRoomChat.collectAsStateWithLifecycle()
    val isMatchmaking by hubViewModel.isMatchmaking.collectAsStateWithLifecycle()
    val snackMessage by hubViewModel.snackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackMessage) {
        val msg = snackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            hubViewModel.clearSnackMessage()
        }
    }

    if (activeUserId == null) {
        Scaffold(
            containerColor = ObsidianBlack,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = RoyalSlate,
                        contentColor = ChampagneGold
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                AuthLoginScreen(
                    existingProfiles = allProfiles,
                    onCreateAndLogin = { name, avatar ->
                        hubViewModel.loginOrCreateProfile(name, avatar)
                    },
                    onSignInExisting = { uid ->
                        hubViewModel.signInExisting(uid)
                    }
                )
            }
        }
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: CarromRoutes.HOME
    val isTabRoute = MAIN_TABS.any { it.route == currentRoute }

    var lastMatchEarnedCoins by remember { mutableStateOf<Int?>(null) }

    fun launchMatch(cfg: MatchConfig) {
        lastMatchEarnedCoins = null
        matchViewModel.startNewMatch(
            config = cfg,
            onScoreUpdated = { p1, p2, finished ->
                cfg.roomCode?.let { code ->
                    hubViewModel.syncRoomMatchScore(code, p1, p2, finished)
                }
            },
            onMatchFinished = { board, finishedCfg ->
                val userWon = board.winner == PlayerSide.PLAYER_ONE
                val queenByUser = board.queenStatus == QueenStatus.COVERED_P1
                val baseReward = when (finishedCfg.mode) {
                    MatchMode.PASS_AND_PLAY -> 40
                    MatchMode.FOUR_PLAYER_PASS_AND_PLAY -> 60
                    else -> finishedCfg.rewardCoins
                }
                hubViewModel.recordMatchOutcome(
                    modeTitle = finishedCfg.mode.title,
                    opponentName = finishedCfg.p2Name,
                    userScore = board.p1Score,
                    opponentScore = board.p2Score,
                    won = userWon,
                    queenCoveredByUser = queenByUser,
                    baseRewardCoins = baseReward,
                    tournamentMatchId = finishedCfg.tournamentMatchId
                ) { earned ->
                    lastMatchEarnedCoins = earned
                }
            }
        )
        navController.navigate(CarromRoutes.MATCH)
    }

    val canClaimDaily = hubViewModel.canClaimDailyToday(activeProfile)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp && isTabRoute

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = RoyalSlate,
                        contentColor = ChampagneGold
                    )
                }
            },
            bottomBar = {
                if (isTabRoute && !useRail) {
                    NavigationBar(
                        containerColor = VelvetCharcoal,
                        tonalElevation = 0.dp
                    ) {
                        MAIN_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute != tab.route) {
                                        navController.navigate(tab.route) {
                                            popUpTo(CarromRoutes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = RoyalGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = BurnishedGoldContainer,
                                    unselectedIconColor = MutedGoldText,
                                    unselectedTextColor = MutedGoldText
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = VelvetCharcoal,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MAIN_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute != tab.route) {
                                        navController.navigate(tab.route) {
                                            popUpTo(CarromRoutes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = RoyalGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = BurnishedGoldContainer,
                                    unselectedIconColor = MutedGoldText,
                                    unselectedTextColor = MutedGoldText
                                )
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (isTabRoute) {
                        val headerTitle = when (currentRoute) {
                            CarromRoutes.MULTIPLAYER -> "ONLINE ARENA"
                            CarromRoutes.TOURNAMENTS -> "TOURNAMENTS"
                            CarromRoutes.RANKINGS -> "LEADERBOARD"
                            CarromRoutes.PROFILE -> "ROYAL PROFILE"
                            else -> "ROYAL CARROM PRO"
                        }
                        RoyalTopHeader(
                            title = headerTitle,
                            subtitle = if (currentRoute == CarromRoutes.HOME) "Fair-Play • Queen Rules" else null,
                            coins = activeProfile?.coins ?: 0,
                            soundMuted = soundMuted,
                            hasDailyClaim = canClaimDaily,
                            onToggleSound = { hubViewModel.toggleSoundMuted() },
                            onOpenDaily = { navController.navigate(CarromRoutes.DAILY_REWARDS) }
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = CarromRoutes.HOME
                        ) {
                            composable(CarromRoutes.HOME) {
                                HomeScreen(
                                    profile = activeProfile,
                                    canClaimDaily = canClaimDaily,
                                    onPlayVsAi = { diff ->
                                        launchMatch(
                                            MatchConfig(
                                                mode = MatchMode.VS_COMPUTER,
                                                difficulty = diff,
                                                p1Name = activeProfile?.username ?: "You",
                                                p2Name = "${diff.label} Bot",
                                                rewardCoins = diff.rewardCoins
                                            )
                                        )
                                    },
                                    onPlayPassAndPlay = {
                                        launchMatch(
                                            MatchConfig(
                                                mode = MatchMode.PASS_AND_PLAY,
                                                p1Name = activeProfile?.username ?: "Player 1",
                                                p2Name = "Player 2",
                                                rewardCoins = 40
                                            )
                                        )
                                    },
                                    onPlayFourPlayerVsAi = { diff ->
                                        val userName = activeProfile?.username ?: "You"
                                        launchMatch(
                                            MatchConfig(
                                                mode = MatchMode.FOUR_PLAYER_VS_AI,
                                                difficulty = diff,
                                                p1Name = "Team White",
                                                p2Name = "Team Black Bots",
                                                seatNames = mapOf(
                                                    SeatPosition.BOTTOM to userName,
                                                    SeatPosition.RIGHT to "${diff.label} East Bot",
                                                    SeatPosition.TOP to "Partner Bot",
                                                    SeatPosition.LEFT to "${diff.label} West Bot"
                                                ),
                                                rewardCoins = diff.rewardCoins + 50
                                            )
                                        )
                                    },
                                    onPlayFourPlayerPassAndPlay = {
                                        val userName = activeProfile?.username ?: "Player 1"
                                        launchMatch(
                                            MatchConfig(
                                                mode = MatchMode.FOUR_PLAYER_PASS_AND_PLAY,
                                                p1Name = "Team White",
                                                p2Name = "East & West",
                                                seatNames = mapOf(
                                                    SeatPosition.BOTTOM to userName,
                                                    SeatPosition.RIGHT to "Player 2 (East)",
                                                    SeatPosition.TOP to "Player 3 (Partner)",
                                                    SeatPosition.LEFT to "Player 4 (West)"
                                                ),
                                                rewardCoins = 60
                                            )
                                        )
                                    },
                                    onOpenMultiplayer = {
                                        navController.navigate(CarromRoutes.MULTIPLAYER) {
                                            popUpTo(CarromRoutes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onOpenTournaments = {
                                        navController.navigate(CarromRoutes.TOURNAMENTS) {
                                            popUpTo(CarromRoutes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onOpenDailyRewards = { navController.navigate(CarromRoutes.DAILY_REWARDS) },
                                    onOpenRankings = {
                                        navController.navigate(CarromRoutes.RANKINGS) {
                                            popUpTo(CarromRoutes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }

                            composable(CarromRoutes.MULTIPLAYER) {
                                MultiplayerScreen(
                                    isMatchmaking = isMatchmaking,
                                    activeRoom = activeRoom,
                                    allRooms = rooms,
                                    chatMessages = activeRoomChat,
                                    onStartRandomMatchmaking = {
                                        hubViewModel.startRandomMatchmaking { matchedRoom ->
                                            launchMatch(
                                                MatchConfig(
                                                    mode = MatchMode.ONLINE_RANDOM,
                                                    difficulty = AiDifficulty.MEDIUM,
                                                    p1Name = matchedRoom.hostName,
                                                    p2Name = matchedRoom.guestName ?: "Ranked Rival",
                                                    roomCode = matchedRoom.roomCode,
                                                    rewardCoins = 150
                                                )
                                            )
                                        }
                                    },
                                    onCreatePrivateRoom = { label -> hubViewModel.createPrivateRoom(label) },
                                    onJoinRoomByCode = { code -> hubViewModel.joinRoomByCode(code) },
                                    onSelectRoom = { code -> hubViewModel.selectRoom(code) },
                                    onSimulateFriendJoin = { code -> hubViewModel.simulateFriendJoin(code) },
                                    onLaunchRoomMatch = { room ->
                                        val isHost = room.hostName == (activeProfile?.username ?: "You")
                                        val p1 = activeProfile?.username ?: "You"
                                        val p2 = if (isHost) (room.guestName ?: "Royal Challenger") else room.hostName
                                        launchMatch(
                                            MatchConfig(
                                                mode = MatchMode.ONLINE_FRIEND,
                                                difficulty = AiDifficulty.MEDIUM,
                                                p1Name = p1,
                                                p2Name = p2,
                                                roomCode = room.roomCode,
                                                rewardCoins = 125
                                            )
                                        )
                                    },
                                    onSendChat = { code, msg, opp -> hubViewModel.sendChatMessage(code, msg, opp) },
                                    onCopiedNotice = { msg -> hubViewModel.showMessage(msg) }
                                )
                            }

                            composable(CarromRoutes.TOURNAMENTS) {
                                TournamentsScreen(
                                    tournaments = tournaments,
                                    matches = tournamentMatches,
                                    leaderboard = leaderboard,
                                    isAdmin = activeProfile?.isAdmin == true,
                                    onToggleRegistration = { id -> hubViewModel.toggleTournamentRegistration(id) },
                                    onPlayTournamentMatch = { match, tour ->
                                        val myName = activeProfile?.username ?: "You"
                                        val opponent = if (match.player1Name.equals(myName, true) || match.player1Name == "You") {
                                            match.player2Name
                                        } else {
                                            match.player1Name
                                        }
                                        launchMatch(
                                            MatchConfig(
                                                mode = MatchMode.TOURNAMENT_MATCH,
                                                difficulty = AiDifficulty.HARD,
                                                p1Name = myName,
                                                p2Name = opponent,
                                                tournamentMatchId = match.id,
                                                rewardCoins = (tour?.prizePoolCoins ?: 1000) / 4
                                            )
                                        )
                                    },
                                    onOpenAdminDashboard = { navController.navigate(CarromRoutes.ADMIN_DASHBOARD) }
                                )
                            }

                            composable(CarromRoutes.RANKINGS) {
                                RankingsScreen(leaderboard = leaderboard)
                            }

                            composable(CarromRoutes.PROFILE) {
                                ProfileScreen(
                                    profile = activeProfile,
                                    matchHistory = matchHistory,
                                    soundMuted = soundMuted,
                                    onUpdateProfile = { name, av -> hubViewModel.updateProfile(name, av) },
                                    onToggleSound = { hubViewModel.toggleSoundMuted() },
                                    onToggleAdmin = { hubViewModel.toggleAdminRole() },
                                    onOpenDailyRewards = { navController.navigate(CarromRoutes.DAILY_REWARDS) },
                                    onOpenAdminDashboard = { navController.navigate(CarromRoutes.ADMIN_DASHBOARD) },
                                    onSignOut = { hubViewModel.signOut() }
                                )
                            }

                            composable(CarromRoutes.DAILY_REWARDS) {
                                DailyRewardsScreen(
                                    profile = activeProfile,
                                    canClaimToday = canClaimDaily,
                                    onClaimDailyReward = { hubViewModel.claimDailyReward() },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(CarromRoutes.ADMIN_DASHBOARD) {
                                AdminDashboardScreen(
                                    tournaments = tournaments,
                                    matches = tournamentMatches,
                                    onCreateTournament = { title, prize, maxP ->
                                        hubViewModel.adminCreateTournament(title, prize, maxP)
                                    },
                                    onAdvanceTournament = { t -> hubViewModel.adminAdvanceTournament(t) },
                                    onToggleFairPlay = { id -> hubViewModel.adminToggleFairPlay(id) },
                                    onDeclareMatchWinner = { id, p1 -> hubViewModel.adminDeclareMatchWinner(id, p1) },
                                    onDeleteTournament = { id -> hubViewModel.adminDeleteTournament(id) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(CarromRoutes.MATCH) {
                                val boardState by matchViewModel.boardState.collectAsStateWithLifecycle()
                                val matchCfg by matchViewModel.config.collectAsStateWithLifecycle()

                                MatchArenaScreen(
                                    boardState = boardState,
                                    config = matchCfg,
                                    isHumanTurn = matchViewModel.isHumanTurn(),
                                    soundMuted = soundMuted,
                                    chatMessages = activeRoomChat,
                                    earnedCoinsOnWin = lastMatchEarnedCoins,
                                    onMoveStriker = { x -> matchViewModel.moveStrikerOnBaseline(x) },
                                    onAimUpdate = { dx, dy -> matchViewModel.updateAim(dx, dy) },
                                    onAimCancel = { matchViewModel.cancelAim() },
                                    onReleaseShot = { matchViewModel.releaseHumanShot() },
                                    onRestartMatch = {
                                        lastMatchEarnedCoins = null
                                        matchViewModel.restartMatch()
                                    },
                                    onToggleSound = { hubViewModel.toggleSoundMuted() },
                                    onSendChat = { msg ->
                                        matchCfg.roomCode?.let { code ->
                                            hubViewModel.sendChatMessage(code, msg, matchCfg.p2Name)
                                        }
                                    },
                                    onExitMatch = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
