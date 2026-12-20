package pl.turniejmobilny.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import pl.turniejmobilny.app.data.entity.Match
import pl.turniejmobilny.app.data.entity.MatchStatus

data class MatchListItem(
    val id: Long,
    val homeTeam: String,
    val awayTeam: String,
    val durationMinutes: Int,
    val status: MatchStatus,
    val homeScore: Int?,
    val awayScore: Int?,
    val startTime: String?,
    val fieldName: String?
)

data class TournamentTableItem(
    val teamId: Long,
    val teamName: String,
    val matchesPlayed: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val goalsScored: Int,
    val goalsConceded: Int,
    val goalDifference: Int,
    val classificationPoints: Int
)
@Dao
interface MatchDao
{
    @Insert
    suspend fun insertMatch(match: Match): Long

    @Query("SELECT * FROM matches")
    suspend fun getAllMatches(): List<Match>

    @Query("SELECT * FROM matches WHERE id = :id")
    suspend fun getMatchById(id: Long): Match?

    @Query("""
    SELECT    matches.id,
              homeTeam.name AS homeTeam,
              awayTeam.name AS awayTeam,
              matches.durationMinutes,
              matches.status,
              matches.homeScore,
              matches.awayScore,
              reservations.startTime AS startTime,
              fields.name AS fieldName
    FROM      matches
    JOIN      teams AS homeTeam ON matches.homeTeamID = homeTeam.id
    JOIN      teams AS awayTeam ON matches.awayTeamID = awayTeam.id
    LEFT JOIN reservations      ON reservations.matchId = matches.id
    LEFT JOIN fields            ON fields.id = reservations.fieldId
    WHERE     matches.tournamentID = :tournamentId
""")
    suspend fun getMatchesForTournament(tournamentId: Long): List<MatchListItem>

    @Query("""
    SELECT    matches.id,
              homeTeam.name AS homeTeam,
              awayTeam.name AS awayTeam,
              matches.durationMinutes,
              matches.status,
              matches.homeScore,
              matches.awayScore,
              reservations.startTime AS startTime,
              fields.name AS fieldName
    FROM      matches
    JOIN      teams AS homeTeam ON matches.homeTeamID = homeTeam.id
    JOIN      teams AS awayTeam ON matches.awayTeamID = awayTeam.id
    JOIN      reservations ON reservations.matchId = matches.id
    JOIN      fields ON fields.id = reservations.fieldId
    WHERE     matches.tournamentID = :tournamentId
    ORDER BY  reservations.startTime ASC
""")
    suspend fun getMatchesWithReservations(tournamentId: Long): List<MatchListItem>

    @Query("""
    SELECT    teams.id AS teamId,
              teams.name AS teamName,
              COUNT(matchResults.teamId) AS matchesPlayed,
              COALESCE(SUM(CASE 
                             WHEN matchResults.goalsScored > matchResults.goalsConceded THEN 1 
                             ELSE 0
                           END), 0) AS wins,
              COALESCE(SUM(CASE
                             WHEN matchResults.goalsScored = matchResults.goalsConceded THEN 1
                             ELSE 0
                           END), 0) AS draws,
              COALESCE(SUM(CASE
                             WHEN matchResults.goalsScored < matchResults.goalsConceded THEN 1
                             ELSE 0
                           END), 0) AS losses,
              COALESCE(SUM(matchResults.goalsScored), 0) AS goalsScored,
              COALESCE(SUM(matchResults.goalsConceded), 0) AS goalsConceded,
              COALESCE(SUM(matchResults.goalsScored - matchResults.goalsConceded), 0 ) AS goalDifference,
              COALESCE(SUM(CASE
                             WHEN matchResults.goalsScored > matchResults.goalsConceded THEN 3
                             WHEN matchResults.goalsScored = matchResults.goalsConceded THEN 1
                             ELSE 0
                           END), 0) AS classificationPoints
    FROM      teams
    JOIN      TeamsInTournament ON TeamsInTournament.teamId = teams.id
    LEFT JOIN (
                SELECT   homeTeamID AS teamId,
                         homeScore  AS goalsScored,
                         awayScore  AS goalsConceded
                FROM     matches
                WHERE    tournamentID = :tournamentId
                     AND status = 'PLAYED'
                     AND homeScore IS NOT NULL
                     AND awayScore IS NOT NULL
              UNION ALL
                SELECT   awayTeamID AS teamId,
                         awayScore AS goalsScored,
                         homeScore AS goalsConceded
                FROM     matches
                WHERE    tournamentID = :tournamentId
                     AND status = 'PLAYED'
                     AND homeScore IS NOT NULL
                     AND awayScore IS NOT NULL
              ) AS matchResults ON matchResults.teamId = teams.id
    WHERE     TeamsInTournament.tournamentId = :tournamentId
    GROUP BY  teams.id, 
              teams.name
    ORDER BY  classificationPoints DESC,
              goalDifference DESC,
              goalsScored DESC
""")
    suspend fun getTournamentTable(tournamentId: Long): List<TournamentTableItem>

    @Query("""
    SELECT    matches.id,
              homeTeam.name AS homeTeam,
              awayTeam.name AS awayTeam,
              matches.durationMinutes,
              matches.status,
              matches.homeScore,
              matches.awayScore,
              reservations.startTime AS startTime,
              fields.name AS fieldName
    FROM      matches
    JOIN      teams AS homeTeam ON matches.homeTeamID = homeTeam.id
    JOIN      teams AS awayTeam ON matches.awayTeamID = awayTeam.id
    LEFT JOIN reservations      ON reservations.matchId = matches.id
    LEFT JOIN fields            ON fields.id = reservations.fieldId
    WHERE     matches.tournamentID = :tournamentId
          AND (matches.homeTeamID = :teamId OR matches.awayTeamID = :teamId)
    ORDER BY  CASE WHEN reservations.startTime IS NULL THEN 1 ELSE 0 END,
              reservations.startTime ASC
""")
    suspend fun getMatchesForTeam(
        tournamentId: Long,
        teamId: Long
    ): List<MatchListItem>
    @Update
    suspend fun updateMatch(match: Match)

    @Delete
    suspend fun deleteMatch(match: Match)
}