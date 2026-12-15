package pl.turniejmobilny.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "teamsInTournament",
    primaryKeys = ["tournamentId", "teamId"]
)
data class TeamsInTournament(
    val tournamentId: Long,
    val teamId: Long
)