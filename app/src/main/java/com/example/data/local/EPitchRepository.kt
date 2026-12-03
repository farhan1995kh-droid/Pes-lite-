package com.example.data.local

import android.content.Context
import android.net.Uri
import com.example.data.model.FormationType
import com.example.data.model.GameSettings
import com.example.data.model.LiveForm
import com.example.data.model.LiveUpdateResult
import com.example.data.model.Player
import com.example.data.model.Position
import com.example.data.model.Team
import com.example.data.model.TeamCategory
import com.example.data.model.TeamPlaystyle
import com.example.data.model.TournamentFixture
import com.example.data.model.TournamentState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class EPitchRepository(context: Context) {

    private val db = EPitchDatabase.getInstance(context)
    private val dao = db.footballDao()
    val settingsStore = SettingsStore(context)
    private val liveUpdateService = LiveUpdateService()
    private val customPackImporter = CustomPackImporter(context)

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val tournamentAdapter = moshi.adapter(TournamentState::class.java)

    val settingsFlow: Flow<GameSettings> = settingsStore.settingsFlow
    val economyAndTacticsFlow: Flow<UserEconomyAndTactics> = settingsStore.economyAndTacticsFlow

    val playersFlow: Flow<List<Player>> = dao.observeAllPlayers().map { list ->
        list.map { it.toDomain() }
    }

    val squadSlotsFlow: Flow<List<SquadSlotEntity>> = dao.observeSquadSlots()

    val teamsFlow: Flow<List<Team>> = dao.observeTeamCustomizations().map { customs ->
        val map = customs.associateBy { it.teamId }
        RosterSeedData.teams.map { team ->
            val c = map[team.id]
            if (c == null) team else team.copy(
                primaryHex = c.overridePrimaryHex ?: team.primaryHex,
                secondaryHex = c.overrideSecondaryHex ?: team.secondaryHex,
                customLogoPath = c.customLogoPath ?: team.customLogoPath,
                homeKit = team.homeKit.copy(
                    primaryHex = c.overridePrimaryHex ?: team.homeKit.primaryHex,
                    secondaryHex = c.overrideSecondaryHex ?: team.homeKit.secondaryHex,
                    customJerseyPath = c.customHomeJerseyPath ?: team.homeKit.customJerseyPath
                ),
                awayKit = team.awayKit.copy(
                    customJerseyPath = c.customAwayJerseyPath ?: team.awayKit.customJerseyPath
                )
            )
        }
    }

    val dreamSquadFlow: Flow<List<Player>> = combine(playersFlow, squadSlotsFlow) { players, slots ->
        val byId = players.associateBy { it.id }
        val ordered = slots.sortedBy { it.slotIndex }.mapNotNull { byId[it.playerId] }
        if (ordered.size >= 11) {
            ordered
        } else {
            RosterSeedData.defaultDreamSquadIds.mapNotNull { byId[it] }
                .ifEmpty { players.take(18) }
        }
    }

    val tournamentStateFlow: Flow<TournamentState> = dao.observeTournamentProgress().map { entity ->
        entity?.serializedJson?.let { json ->
            runCatching { tournamentAdapter.fromJson(json) }.getOrNull()
        } ?: TournamentState()
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val existingIds = dao.getAllPlayerIds().toHashSet()
        val missingSeedPlayers = RosterSeedData.initialPlayers
            .filterNot { it.id in existingIds }
            .map { it.toEntity() }
        if (missingSeedPlayers.isNotEmpty()) {
            dao.upsertPlayers(missingSeedPlayers)
        }
        if ("bar_joangarcia" !in existingIds || "arg_nicopaz" !in existingIds) {
            dao.deletePlayersByIds(listOf("bar_terstegen", "bar_lewandowski"))
            val updatedTeams = setOf("barcelona", "argentina", "uruguay", "inter_miami")
            val refreshed = RosterSeedData.initialPlayers
                .filter { it.teamId in updatedTeams || it.nationalTeamId == "argentina" }
                .map { it.toEntity() }
            if (refreshed.isNotEmpty()) {
                dao.upsertPlayers(refreshed)
            }
        }
        if (dao.getSquadSlotCount() == 0) {
            val slots = RosterSeedData.defaultDreamSquadIds.mapIndexed { idx, pid ->
                SquadSlotEntity(slotIndex = idx, playerId = pid)
            }
            dao.upsertSquadSlots(slots)
        }
    }

    suspend fun updateSettings(transform: (GameSettings) -> GameSettings) {
        settingsStore.updateSettings(transform)
    }

    suspend fun refillCurrencies() {
        settingsStore.refillCurrencies()
    }

    suspend fun updateFormation(formation: FormationType) {
        settingsStore.updateFormation(formation)
    }

    suspend fun updatePlaystyle(playstyle: TeamPlaystyle) {
        settingsStore.updatePlaystyle(playstyle)
    }

    suspend fun swapSquadSlots(slotA: Int, slotB: Int) = withContext(Dispatchers.IO) {
        if (slotA == slotB) return@withContext
        val current = dao.observeSquadSlots().first().sortedBy { it.slotIndex }.toMutableList()
        val a = current.firstOrNull { it.slotIndex == slotA } ?: return@withContext
        val b = current.firstOrNull { it.slotIndex == slotB } ?: return@withContext
        dao.upsertSquadSlots(
            listOf(
                SquadSlotEntity(slotIndex = slotA, playerId = b.playerId),
                SquadSlotEntity(slotIndex = slotB, playerId = a.playerId)
            )
        )
    }

    suspend fun putPlayerInSquadSlot(slotIndex: Int, playerId: String) = withContext(Dispatchers.IO) {
        val current = dao.observeSquadSlots().first().toMutableList()
        val existingSlot = current.firstOrNull { it.playerId == playerId }
        val targetSlot = current.firstOrNull { it.slotIndex == slotIndex }
        if (existingSlot != null && targetSlot != null) {
            swapSquadSlots(existingSlot.slotIndex, targetSlot.slotIndex)
        } else {
            dao.upsertSquadSlots(listOf(SquadSlotEntity(slotIndex = slotIndex, playerId = playerId)))
        }
    }

    suspend fun updatePlayer(player: Player) = withContext(Dispatchers.IO) {
        dao.upsertPlayer(player.toEntity())
    }

    suspend fun signPlayerToMyTeam(playerId: String): Player? = withContext(Dispatchers.IO) {
        val all = dao.observeAllPlayers().first()
        val entity = all.firstOrNull { it.id == playerId } ?: return@withContext null
        val updated = entity.copy(isOwnedInMyTeam = true)
        dao.upsertPlayer(updated)
        // If unlimited refill is enabled, guarantee counters stay 999,999,999
        val settings = settingsFlow.first()
        if (settings.unlimitedFreeRefill) {
            settingsStore.refillCurrencies()
        }
        updated.toDomain()
    }

    suspend fun runLiveUpdate(endpointOverride: String? = null): LiveUpdateResult = withContext(Dispatchers.IO) {
        val settings = settingsFlow.first()
        val url = endpointOverride ?: settings.liveUpdateEndpoint
        val existing = dao.observeAllPlayers().first()
        val existingById = existing.associateBy { it.id }

        val remoteResult = liveUpdateService.fetchFromEndpoint(url)
        val payload = remoteResult.getOrNull()
            ?: liveUpdateService.buildOfflineWeeklyConditionPatch(existing)
        val sourceLabel = if (remoteResult.isSuccess) {
            "Online Endpoint (${payload.version})"
        } else {
            "Offline Live Form Pack (${payload.version})"
        }

        var updatedCount = 0
        var transfersCount = 0
        val modified = mutableListOf<PlayerEntity>()
        for (patch in payload.players) {
            val base = existingById[patch.id] ?: continue
            val newTeam = patch.teamId?.takeIf { it.isNotBlank() } ?: base.teamId
            val newOvr = patch.ovr?.coerceIn(50, 108) ?: base.ovr
            val newForm = patch.liveForm?.let { code ->
                LiveForm.entries.firstOrNull { it.name.equals(code, ignoreCase = true) }?.name
            } ?: base.liveForm
            if (newTeam != base.teamId) transfersCount++
            if (newTeam != base.teamId || newOvr != base.ovr || newForm != base.liveForm) {
                updatedCount++
                modified.add(base.copy(teamId = newTeam, ovr = newOvr, liveForm = newForm))
            }
        }
        if (modified.isNotEmpty()) {
            dao.upsertPlayers(modified)
        }
        val now = System.currentTimeMillis()
        settingsStore.recordLiveUpdate(now, sourceLabel)
        LiveUpdateResult(
            success = true,
            sourceLabel = sourceLabel,
            updatedPlayersCount = updatedCount,
            transfersAppliedCount = transfersCount,
            timestampMillis = now,
            message = if (remoteResult.isSuccess) {
                "Synced $updatedCount players ($transfersCount transfers) from remote JSON."
            } else {
                "Offline mode: refreshed Live Form arrows (A–E) for $updatedCount players & cached locally."
            }
        )
    }

    suspend fun importCustomLogoPng(teamId: String, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        val copyRes = customPackImporter.copyImageAssetLocally(uri, "logo_$teamId")
        copyRes.onSuccess { path ->
            val current = dao.observeTeamCustomizations().first().firstOrNull { it.teamId == teamId }
                ?: TeamCustomizationEntity(teamId = teamId)
            dao.upsertTeamCustomization(current.copy(customLogoPath = path))
        }
        copyRes
    }

    suspend fun importCustomJerseyPng(teamId: String, isAway: Boolean, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        val copyRes = customPackImporter.copyImageAssetLocally(uri, if (isAway) "kit_away_$teamId" else "kit_home_$teamId")
        copyRes.onSuccess { path ->
            val current = dao.observeTeamCustomizations().first().firstOrNull { it.teamId == teamId }
                ?: TeamCustomizationEntity(teamId = teamId)
            dao.upsertTeamCustomization(
                if (isAway) current.copy(customAwayJerseyPath = path) else current.copy(customHomeJerseyPath = path)
            )
        }
        copyRes
    }

    suspend fun importCustomKitPackJson(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        val parsed = customPackImporter.parseKitPackJsonFromUri(uri)
        parsed.map { pack ->
            val existingMap = dao.observeTeamCustomizations().first().associateBy { it.teamId }
            var applied = 0
            for (override in pack.teams) {
                val base = existingMap[override.teamId] ?: TeamCustomizationEntity(teamId = override.teamId)
                val pHex = customPackImporter.parseHexColorOrNull(override.primaryHex)
                val sHex = customPackImporter.parseHexColorOrNull(override.secondaryHex)
                dao.upsertTeamCustomization(
                    base.copy(
                        overridePrimaryHex = pHex ?: base.overridePrimaryHex,
                        overrideSecondaryHex = sHex ?: base.overrideSecondaryHex
                    )
                )
                applied++
            }
            applied
        }
    }

    suspend fun clearCustomPacks() = withContext(Dispatchers.IO) {
        dao.clearTeamCustomizations()
    }

    suspend fun saveTournamentState(state: TournamentState) = withContext(Dispatchers.IO) {
        dao.upsertTournamentProgress(TournamentProgressEntity(1, tournamentAdapter.toJson(state)))
    }

    suspend fun startNewTournament(userTeamId: String, category: TeamCategory): TournamentState = withContext(Dispatchers.IO) {
        val pool = RosterSeedData.teams.filter { it.category == category }
        val opponents = pool.filter { it.id != userTeamId }.shuffled().take(7)
        val participants = listOf(userTeamId) + opponents.map { it.id }
        val qf = listOf(
            TournamentFixture(0, 0, participants[0], participants[1]),
            TournamentFixture(0, 1, participants[2], participants[3]),
            TournamentFixture(0, 2, participants[4], participants[5]),
            TournamentFixture(0, 3, participants[6], participants[7])
        )
        val cupName = if (category == TeamCategory.NATIONAL) {
            "ePitch World Nations Cup"
        } else {
            "ePitch Champions Club Cup"
        }
        val state = TournamentState(
            active = true,
            cupName = cupName,
            userTeamId = userTeamId,
            currentRound = 0,
            fixtures = qf,
            championTeamId = null
        )
        saveTournamentState(state)
        state
    }

    /**
     * Builds a balanced 11-player match lineup for any Club or National Team,
     * picking players matching the formation slots with authentic ratings.
     */
    fun getMatchLineupForTeam(
        team: Team,
        allPlayers: List<Player>,
        formation: FormationType = team.defaultFormation
    ): List<Player> {
        val pool = if (team.category == TeamCategory.NATIONAL) {
            allPlayers.filter { it.nationalTeamId == team.id || it.teamId == team.id }
        } else {
            allPlayers.filter { it.teamId == team.id }
        }.sortedByDescending { it.ovr }.toMutableList()

        val chosen = mutableListOf<Player>()
        for (slot in formation.slots) {
            val exact = pool.firstOrNull { it.position == slot.role }
            val alt = exact ?: pool.firstOrNull { slot.role in it.altPositions }
            val zoneMatch = alt ?: pool.firstOrNull { it.position.zone == slot.role.zone }
            val fallback = zoneMatch ?: pool.firstOrNull()
            if (fallback != null) {
                chosen.add(fallback)
                pool.remove(fallback)
            }
        }
        // Guarantee 11 players even after heavy manual user transfers
        var synthIdx = 1
        while (chosen.size < 11) {
            val slot = formation.slots[chosen.size]
            chosen.add(
                Player(
                    id = "${team.id}_academy_$synthIdx",
                    name = "${team.shortName} Academy #$synthIdx",
                    shortName = "ACADEMY $synthIdx",
                    teamId = team.id,
                    nationality = team.name,
                    position = slot.role,
                    ovr = (team.rating - 10).coerceIn(68, 82),
                    age = 19,
                    jerseyNumber = 30 + synthIdx,
                    stats = RosterSeedData.initialPlayers.first { it.position == Position.CMF }.stats.copy(
                        finishing = 72,
                        speed = 75,
                        gkAwareness = if (slot.role == Position.GK) 76 else 45
                    )
                )
            )
            synthIdx++
        }
        return chosen
    }
}
