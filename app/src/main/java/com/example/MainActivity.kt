package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppScreen
import com.example.data.model.MatchMode
import com.example.data.model.MatchSetup
import com.example.ui.screens.ContractPacksScreen
import com.example.ui.screens.GamePlanScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MatchGameplayScreen
import com.example.ui.screens.MatchHubScreen
import com.example.ui.screens.MyTeamScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.EPitchTheme
import com.example.ui.theme.NavyDeepest
import com.example.viewmodel.EPitchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureImmersiveLandscapeBars()
        setContent {
            EPitchTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = NavyDeepest
                ) {
                    EPitchApp()
                }
            }
        }
    }

    private fun configureImmersiveLandscapeBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars())
    }
}

@Composable
fun EPitchApp(viewModel: EPitchViewModel = viewModel()) {
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val economy by viewModel.economyAndTactics.collectAsStateWithLifecycle()
    val players by viewModel.players.collectAsStateWithLifecycle()
    val teams by viewModel.teams.collectAsStateWithLifecycle()
    val dreamSquad by viewModel.dreamSquad.collectAsStateWithLifecycle()
    val matchSetup by viewModel.matchSetup.collectAsStateWithLifecycle()
    val tournament by viewModel.tournamentState.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncingLiveUpdate.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    Crossfade(
        targetState = screen,
        animationSpec = tween(durationMillis = 220),
        label = "screen_transition"
    ) { activeScreen ->
        when (activeScreen) {
            AppScreen.MAIN_MENU -> MainMenuScreen(
                economy = economy,
                dreamSquad = dreamSquad,
                isSyncingLiveUpdate = isSyncing,
                statusBanner = statusBanner,
                onDismissBanner = viewModel::dismissStatusBanner,
                onLiveUpdateClick = { viewModel.triggerLiveUpdate() },
                onNavigate = viewModel::navigateTo,
                onQuickPlay = {
                    viewModel.startMatch(
                        MatchSetup(
                            mode = MatchMode.EXHIBITION,
                            homeTeamId = "argentina",
                            awayTeamId = "real_madrid",
                            useMyDreamSquadForHome = true
                        )
                    )
                }
            )

            AppScreen.MATCH_HUB -> MatchHubScreen(
                economy = economy,
                settings = settings,
                teams = teams,
                setup = matchSetup,
                tournament = tournament,
                onUpdateSetup = viewModel::updateMatchSetup,
                onStartTournament = viewModel::startNewTournament,
                onKickOff = viewModel::startMatch,
                onBack = viewModel::goBackToMenu
            )

            AppScreen.GAME_PLAN -> GamePlanScreen(
                economy = economy,
                dreamSquad = dreamSquad,
                onFormationChange = viewModel::setFormation,
                onPlaystyleChange = viewModel::setPlaystyle,
                onSwapSlots = viewModel::swapSquadSlots,
                onBack = viewModel::goBackToMenu
            )

            AppScreen.MY_TEAM -> MyTeamScreen(
                economy = economy,
                players = players,
                teams = teams,
                onSavePlayerEdit = viewModel::savePlayerEdit,
                onSignPlayer = { pid -> viewModel.signPlayer(pid) },
                onBack = viewModel::goBackToMenu
            )

            AppScreen.CONTRACT_PACKS -> ContractPacksScreen(
                economy = economy,
                players = players,
                onSignPlayer = viewModel::signPlayer,
                onBack = viewModel::goBackToMenu
            )

            AppScreen.SETTINGS -> SettingsScreen(
                economy = economy,
                settings = settings,
                teams = teams,
                isSyncingLiveUpdate = isSyncing,
                onUpdateSettings = viewModel::updateSettings,
                onRefillNow = viewModel::refillCurrenciesNow,
                onTriggerLiveUpdate = { url -> viewModel.triggerLiveUpdate(url) },
                onImportLogo = viewModel::importCustomLogo,
                onImportJersey = viewModel::importCustomJersey,
                onImportJsonPack = viewModel::importCustomKitPackJson,
                onClearCustomPacks = viewModel::clearCustomPacks,
                onBack = viewModel::goBackToMenu
            )

            AppScreen.MATCH_GAMEPLAY -> {
                val homeTeam = teams.firstOrNull { it.id == matchSetup.homeTeamId } ?: teams.first()
                val awayTeam = teams.firstOrNull { it.id == matchSetup.awayTeamId } ?: teams.last()
                val homeXI = if (matchSetup.useMyDreamSquadForHome && dreamSquad.size >= 11) {
                    dreamSquad.take(11)
                } else {
                    viewModel.getLineupForTeam(homeTeam, economy.formation)
                }
                val homeBench = if (matchSetup.useMyDreamSquadForHome && dreamSquad.size > 11) {
                    dreamSquad.drop(11)
                } else {
                    players.filter { it.teamId == homeTeam.id && it.id !in homeXI.map { p -> p.id } }.take(7)
                }
                val awayXI = viewModel.getLineupForTeam(awayTeam, awayTeam.defaultFormation)

                MatchGameplayScreen(
                    homeTeam = homeTeam,
                    awayTeam = awayTeam,
                    homeStartingXI = homeXI,
                    homeBench = homeBench,
                    awayStartingXI = awayXI,
                    initialFormation = economy.formation,
                    initialPlaystyle = economy.playstyle,
                    settings = settings,
                    setup = matchSetup,
                    audioEngine = viewModel.audioEngine,
                    onMatchFinished = { hg, ag, pkWin ->
                        viewModel.recordTournamentResult(hg, ag, pkWin)
                    },
                    onExitToMenu = viewModel::goBackToMenu
                )
            }
        }
    }
}
