package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CardTier
import com.example.data.model.LiveForm
import com.example.data.model.Player
import com.example.data.model.PlayerStats
import com.example.data.model.Position
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortName: String,
    val teamId: String,
    val nationalTeamId: String?,
    val nationality: String,
    val position: String,
    val altPositionsCsv: String,
    val ovr: Int,
    val age: Int,
    val preferredFoot: String,
    val jerseyNumber: Int,
    val cardTier: String,
    val liveForm: String,
    val ballControl: Int,
    val dribbling: Int,
    val tightPossession: Int,
    val finishing: Int,
    val curl: Int,
    val balance: Int,
    val offensiveAwareness: Int,
    val lowPass: Int,
    val loftedPass: Int,
    val speed: Int,
    val acceleration: Int,
    val kickingPower: Int,
    val stamina: Int,
    val defensiveAwareness: Int,
    val tackling: Int,
    val gkAwareness: Int,
    val isOwnedInMyTeam: Boolean,
    val isSpecialMessi: Boolean,
    val editionTag: String?
)

@Entity(tableName = "squad_slots")
data class SquadSlotEntity(
    @PrimaryKey val slotIndex: Int, // 0..10 Starting XI, 11..17 Bench
    val playerId: String
)

@Entity(tableName = "team_customizations")
data class TeamCustomizationEntity(
    @PrimaryKey val teamId: String,
    val customLogoPath: String? = null,
    val customHomeJerseyPath: String? = null,
    val customAwayJerseyPath: String? = null,
    val overridePrimaryHex: Long? = null,
    val overrideSecondaryHex: Long? = null
)

@Entity(tableName = "tournament_progress")
data class TournamentProgressEntity(
    @PrimaryKey val id: Int = 1,
    val serializedJson: String
)

fun PlayerEntity.toDomain(): Player = Player(
    id = id,
    name = name,
    shortName = shortName,
    teamId = teamId,
    nationalTeamId = nationalTeamId,
    nationality = nationality,
    position = Position.entries.firstOrNull { it.name == position } ?: Position.CMF,
    altPositions = altPositionsCsv.split(",")
        .filter { it.isNotBlank() }
        .mapNotNull { code -> Position.entries.firstOrNull { it.name == code } },
    ovr = ovr,
    age = age,
    preferredFoot = preferredFoot,
    jerseyNumber = jerseyNumber,
    cardTier = CardTier.entries.firstOrNull { it.name == cardTier } ?: CardTier.STANDARD,
    liveForm = LiveForm.entries.firstOrNull { it.name == liveForm } ?: LiveForm.B,
    stats = PlayerStats(
        ballControl = ballControl,
        dribbling = dribbling,
        tightPossession = tightPossession,
        finishing = finishing,
        curl = curl,
        balance = balance,
        offensiveAwareness = offensiveAwareness,
        lowPass = lowPass,
        loftedPass = loftedPass,
        speed = speed,
        acceleration = acceleration,
        kickingPower = kickingPower,
        stamina = stamina,
        defensiveAwareness = defensiveAwareness,
        tackling = tackling,
        gkAwareness = gkAwareness
    ),
    isOwnedInMyTeam = isOwnedInMyTeam,
    isSpecialMessi = isSpecialMessi,
    editionTag = editionTag
)

fun Player.toEntity(): PlayerEntity = PlayerEntity(
    id = id,
    name = name,
    shortName = shortName,
    teamId = teamId,
    nationalTeamId = nationalTeamId,
    nationality = nationality,
    position = position.name,
    altPositionsCsv = altPositions.joinToString(",") { it.name },
    ovr = ovr,
    age = age,
    preferredFoot = preferredFoot,
    jerseyNumber = jerseyNumber,
    cardTier = cardTier.name,
    liveForm = liveForm.name,
    ballControl = stats.ballControl,
    dribbling = stats.dribbling,
    tightPossession = stats.tightPossession,
    finishing = stats.finishing,
    curl = stats.curl,
    balance = stats.balance,
    offensiveAwareness = stats.offensiveAwareness,
    lowPass = stats.lowPass,
    loftedPass = stats.loftedPass,
    speed = stats.speed,
    acceleration = stats.acceleration,
    kickingPower = stats.kickingPower,
    stamina = stats.stamina,
    defensiveAwareness = stats.defensiveAwareness,
    tackling = stats.tackling,
    gkAwareness = stats.gkAwareness,
    isOwnedInMyTeam = isOwnedInMyTeam,
    isSpecialMessi = isSpecialMessi,
    editionTag = editionTag
)

@Dao
interface FootballDao {
    @Query("SELECT * FROM players ORDER BY ovr DESC, name ASC")
    fun observeAllPlayers(): Flow<List<PlayerEntity>>

    @Query("SELECT COUNT(*) FROM players")
    suspend fun getPlayerCount(): Int

    @Query("SELECT id FROM players")
    suspend fun getAllPlayerIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayers(players: List<PlayerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayer(player: PlayerEntity)

    @Query("DELETE FROM players WHERE id IN (:ids)")
    suspend fun deletePlayersByIds(ids: List<String>)

    @Query("SELECT * FROM squad_slots ORDER BY slotIndex ASC")
    fun observeSquadSlots(): Flow<List<SquadSlotEntity>>

    @Query("SELECT COUNT(*) FROM squad_slots")
    suspend fun getSquadSlotCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSquadSlots(slots: List<SquadSlotEntity>)

    @Query("SELECT * FROM team_customizations")
    fun observeTeamCustomizations(): Flow<List<TeamCustomizationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeamCustomization(customization: TeamCustomizationEntity)

    @Query("DELETE FROM team_customizations")
    suspend fun clearTeamCustomizations()

    @Query("SELECT * FROM tournament_progress WHERE id = 1")
    fun observeTournamentProgress(): Flow<TournamentProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTournamentProgress(progress: TournamentProgressEntity)
}

@Database(
    entities = [
        PlayerEntity::class,
        SquadSlotEntity::class,
        TeamCustomizationEntity::class,
        TournamentProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class EPitchDatabase : RoomDatabase() {
    abstract fun footballDao(): FootballDao

    companion object {
        @Volatile
        private var INSTANCE: EPitchDatabase? = null

        fun getInstance(context: Context): EPitchDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EPitchDatabase::class.java,
                    "epitch_offline_v1.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
