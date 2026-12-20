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
    SELECT COUNT(*)
    FROM teamsInTournament
    WHERE tournamentId = :tournamentId
""")
    suspend fun getTeamCountForTournament(tournamentId: Long): Int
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
    AND NOT EXISTS (
        SELECT 1
        FROM matches
        WHERE matches.tournamentID = :tournamentId
        AND (
            matches.homeTeamID = :teamId
            OR matches.awayTeamID = :teamId
        )
    )
""")
    suspend fun removeTeamFromTournament(
        tournamentId: Long,
        teamId: Long
    ): Int
}