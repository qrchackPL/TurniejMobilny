package pl.turniejmobilny.app.data.entity

import androidx.room.Embedded
import androidx.room.Relation
import androidx.room.Junction

data class TournamentWithTeams(
    @Embedded
    val tournament: Tournament,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = TeamsInTournament::class,
            parentColumn = "tournamentId",
            entityColumn = "teamId"
        )
    )
    val teams: List<Team>
)