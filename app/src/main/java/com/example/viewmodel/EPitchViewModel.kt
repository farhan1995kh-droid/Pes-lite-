package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MatchAudioEngine
import com.example.data.local.EPitchRepository
import com.example.data.local.RosterSeedData
import com.example.data.local.UserEconomyAndTactics
import com.example.data.model.AppScreen
import com.example.data.model.FormationType
import com.example.data.model.GameSettings
import com.example.data.model.LiveUpdateResult
import com.example.data.model.MatchMode
import com.example.data.model.MatchSetup
import com.example.data.model.Player
import com.example.data.model.Team
import com.example.data.model.TeamCategory
import com.example.data.model.TeamPlaystyle
import com.example.data.model.TournamentFixture
import com.example.data.model.TournamentState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class EPitchViewModel(application: Application) : AndroidViewModel(application) {

    val repository = EPitchRepository(application)
    val audioEngine = MatchAudioEngine(application)

    val settings: StateFlow<GameSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GameSettings())

    val economyAndTactics: StateFlow<UserEconomyAndTactics> = repository.economyAndTacticsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserEconomyAndTactics())

    val players: StateFlow<List<Player>> = repository.playersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RosterSeedData.initialPlayers)

    val teams: StateFlow<List<Team>> = repository.teamsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RosterSeedData.teams)

    val dreamSquad: StateFlow<List<Player>> = repository.dreamSquadFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tournamentState: StateFlow<TournamentState> = repository.tournamentStateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TournamentState())

    private val _currentScreen = MutableStateFlow(AppScreen.MAIN_MENU)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _matchSetup = MutableStateFlow(MatchSetup())
    val matchSetup: StateFlow<MatchSetup> = _matchSetup.asStateFlow()

    private val _isSyncingLiveUpdate = MutableStateFlow(false)
    val isSyncingLiveUpdate: StateFlow<Boolean> = _isSyncingLiveUpdate.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _lastLiveUpdateResult = MutableStateFlow<LiveUpdateResult?>(null)
    val lastLiveUpdateResult: StateFlow<LiveUpdateResult?> = _lastLiveUpdateResult.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            settings.collect { s ->
                audioEngine.masterVolume = s.masterVolume
                audioEngine.sfxVolume = s.sfxVolume
                audioEngine.crowdVolume = s.crowdVolume
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        audioEngine.playUiTap()
        _currentScreen.value = screen
    }

    fun goBackToMenu() {
        audioEngine.playUiTap()
        _currentScreen.value = AppScreen.MAIN_MENU
    }

    fun dismissStatusBanner() {
        _statusBanner.value = null
    }

    fun updateMatchSetup(transform: (MatchSetup) -> MatchSetup) {
        _matchSetup.update(transform)
    }

    fun startMatch(setup: MatchSetup) {
        audioEngine.playWhistle(false)
        _matchSetup.value = setup
        _currentScreen.value = AppScreen.MATCH_GAMEPLAY
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        viewModelScope.launch {
            repository.updateSettings(transform)
        }
    }

    fun refillCurrenciesNow() {
        viewModelScope.launch {
            repository.refillCurrencies()
            _statusBanner.value = "Refilled! Coins: 999,999,999 • GP: 999,999,999"
        }
    }

    fun setFormation(formation: FormationType) {
        audioEngine.playUiTap()
        viewModelScope.launch {
            repository.updateFormation(formation)
        }
    }

    fun setPlaystyle(playstyle: TeamPlaystyle) {
        audioEngine.playUiTap()
        viewModelScope.launch {
            repository.updatePlaystyle(playstyle)
        }
    }

    fun swapSquadSlots(slotA: Int, slotB: Int) {
        audioEngine.playUiTap()
        viewModelScope.launch {
            repository.swapSquadSlots(slotA, slotB)
        }
    }

    fun assignPlayerToSlot(slotIndex: Int, playerId: String) {
        audioEngine.playUiTap()
        viewModelScope.launch {
            repository.putPlayerInSquadSlot(slotIndex, playerId)
            _statusBanner.value = "Squad slot updated!"
        }
    }

    fun savePlayerEdit(updated: Player) {
        viewModelScope.launch {
            repository.updatePlayer(updated)
            _statusBanner.value = "Saved changes for ${updated.name} (${updated.ovr} OVR)"
        }
    }

    fun signPlayer(playerId: String, onSigned: (Player) -> Unit = {}) {
        viewModelScope.launch {
            val signed = repository.signPlayerToMyTeam(playerId)
            if (signed != null) {
                audioEngine.playGoalRoar(signed.isSpecialMessi)
                _statusBanner.value = "Signed ${signed.name} (${signed.ovr} OVR) for 0 Coins! Unlimited mode active."
                onSigned(signed)
            }
        }
    }

    fun triggerLiveUpdate(customEndpoint: String? = null) {
        if (_isSyncingLiveUpdate.value) return
        viewModelScope.launch {
            _isSyncingLiveUpdate.value = true
            val res = repository.runLiveUpdate(customEndpoint)
            _lastLiveUpdateResult.value = res
            _statusBanner.value = res.message
            _isSyncingLiveUpdate.value = false
        }
    }

    fun importCustomLogo(teamId: String, uri: Uri) {
        viewModelScope.launch {
            val res = repository.importCustomLogoPng(teamId, uri)
            _statusBanner.value = res.fold(
                onSuccess = { "Custom team logo imported & cached offline!" },
                onFailure = { "Failed to import logo: ${it.message}" }
            )
        }
    }

    fun importCustomJersey(teamId: String, isAway: Boolean, uri: Uri) {
        viewModelScope.launch {
            val res = repository.importCustomJerseyPng(teamId, isAway, uri)
            _statusBanner.value = res.fold(
                onSuccess = { "Custom ${if (isAway) "Away" else "Home"} kit imported & cached offline!" },
                onFailure = { "Failed to import kit: ${it.message}" }
            )
        }
    }

    fun importCustomKitPackJson(uri: Uri) {
        viewModelScope.launch {
            val res = repository.importCustomKitPackJson(uri)
            _statusBanner.value = res.fold(
                onSuccess = { count -> "Imported custom JSON pack for $count teams!" },
                onFailure = { "Failed to import JSON pack: ${it.message}" }
            )
        }
    }

    fun clearCustomPacks() {
        viewModelScope.launch {
            repository.clearCustomPacks()
            _statusBanner.value = "Restored default vector crests & authentic kits."
        }
    }

    fun startNewTournament(userTeamId: String, category: TeamCategory) {
        viewModelScope.launch {
            repository.startNewTournament(userTeamId, category)
            _statusBanner.value = "Tournament Cup bracket generated!"
        }
    }

    fun recordTournamentResult(homeGoals: Int, awayGoals: Int, homeWonOnPenalties: Boolean?) {
        val current = tournamentState.value
        val setup = _matchSetup.value
        if (!current.active || setup.mode != MatchMode.TOURNAMENT_CUP) return

        viewModelScope.launch {
            val round = current.currentRound
            val updatedFixtures = current.fixtures.toMutableList()
            val roundFixtures = updatedFixtures.filter { it.round == round }

            val roundWinners = mutableListOf<String>()
            for (fx in roundFixtures) {
                val idx = updatedFixtures.indexOfFirst { it.round == fx.round && it.slot == fx.slot }
                val isUserFixture = fx.homeTeamId == current.userTeamId || fx.awayTeamId == current.userTeamId
                val resolved = if (isUserFixture) {
                    val userWon = when {
                        homeGoals > awayGoals -> fx.homeTeamId == current.userTeamId
                        awayGoals > homeGoals -> fx.awayTeamId == current.userTeamId
                        else -> homeWonOnPenalties == true
                    }
                    val winner = if (userWon) current.userTeamId else {
                        if (fx.homeTeamId == current.userTeamId) fx.awayTeamId else fx.homeTeamId
                    }
                    fx.copy(homeGoals = homeGoals, awayGoals = awayGoals, winnerTeamId = winner)
                } else {
                    val hg = Random.nextInt(0, 4)
                    var ag = Random.nextInt(0, 4)
                    if (hg == ag) ag = (ag + 1) % 4
                    val winner = if (hg > ag) fx.homeTeamId else fx.awayTeamId
                    fx.copy(homeGoals = hg, awayGoals = ag, winnerTeamId = winner)
                }
                if (idx >= 0) updatedFixtures[idx] = resolved
                roundWinners.add(resolved.winnerTeamId ?: resolved.homeTeamId)
            }

            val userStillIn = current.userTeamId in roundWinners
            val nextState = when {
                round >= 2 -> current.copy(
                    fixtures = updatedFixtures,
                    championTeamId = roundWinners.firstOrNull(),
                    active = false
                )
                !userStillIn -> current.copy(
                    fixtures = updatedFixtures,
                    active = false
                )
                else -> {
                    val nextRound = round + 1
                    val nextFixtures = roundWinners.chunked(2).mapIndexed { slot, pair ->
                        TournamentFixture(
                            round = nextRound,
                            slot = slot,
                            homeTeamId = pair[0],
                            awayTeamId = pair.getOrElse(1) { pair[0] }
                        )
                    }
                    current.copy(
                        currentRound = nextRound,
                        fixtures = updatedFixtures + nextFixtures
                    )
                }
            }
            repository.saveTournamentState(nextState)
        }
    }

    fun getLineupForTeam(team: Team, formation: FormationType = team.defaultFormation): List<Player> {
        return repository.getMatchLineupForTeam(team, players.value, formation)
    }
}
