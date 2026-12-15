package pl.turniejmobilny.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Index

enum class MatchStatus
{
    SCHEDULED,
    PLAYED,
    CANCELLED
}

@Entity(tableName = "matches",
        indices = [
            Index(value = ["tournamentID"]),
            Index(value = ["homeTeamID"]),
            Index(value = ["awayTeamID"])
        ],
        foreignKeys = [
            ForeignKey(
                entity = Tournament::class,
                parentColumns = ["id"],
                childColumns = ["tournamentID"],
                onDelete = ForeignKey.CASCADE
            ),
            ForeignKey(
                entity = Team::class,
                parentColumns = ["id"],
                childColumns = ["homeTeamID"],
                onDelete = ForeignKey.RESTRICT
            ),
            ForeignKey(
                entity = Team::class,
                parentColumns = ["id"],
                childColumns = ["awayTeamID"],
                onDelete = ForeignKey.RESTRICT
            )
        ])
data class Match(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tournamentID: Long,
    val homeTeamID: Long,
    val awayTeamID: Long,
    val durationMinutes: Int = 120,
    val status: MatchStatus = MatchStatus.SCHEDULED,
    val homeScore: Int? = null,
    val awayScore: Int? = null
)