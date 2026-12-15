package pl.turniejmobilny.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import pl.turniejmobilny.app.data.entity.*

@Dao
interface TeamsInTournamentDao
{
    @Insert
    suspend fun addTeamToTournament(relation: TeamsInTournament)

    @Query("""
    SELECT teams.*
    FROM   teams
    JOIN   teamsInTournament ON teams.id = teamsInTournament.teamId
    WHERE  teamsInTournament.tournamentId = :tournamentId
""")
    suspend fun getTeamsForTournament(tournamentId: Long): List<Team>

    @Query("""
    DELETE FROM teamsInTournament
    WHERE tournamentId = :tournamentId
    AND teamId = :teamId
""")
    suspend fun removeTeamFromTournament(tournamentId: Long, teamId: Long)
}