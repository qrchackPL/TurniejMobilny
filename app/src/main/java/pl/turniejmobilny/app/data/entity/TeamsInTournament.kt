package pl.turniejmobilny.app.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "teamsInTournament",
    primaryKeys = ["tournamentId", "teamId"],
    indices = [
        Index(value = ["teamId"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Tournament::class,
            parentColumns = ["id"],
            childColumns = ["tournamentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Team::class,
            parentColumns = ["id"],
            childColumns = ["teamId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TeamsInTournament(
    val tournamentId: Long,
    val teamId: Long
)