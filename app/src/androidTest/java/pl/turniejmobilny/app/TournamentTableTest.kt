package pl.turniejmobilny.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import pl.turniejmobilny.app.data.AppDatabase
import pl.turniejmobilny.app.data.dao.TournamentTableItem
import pl.turniejmobilny.app.data.entity.Match
import pl.turniejmobilny.app.data.entity.MatchStatus
import pl.turniejmobilny.app.data.entity.Team
import pl.turniejmobilny.app.data.entity.TeamsInTournament
import pl.turniejmobilny.app.data.entity.Tournament

@RunWith(AndroidJUnit4::class)
class TournamentTableTest
{
    private lateinit var database: AppDatabase

    private var tournamentId: Long = 0
    private var teamAId: Long = 0
    private var teamBId: Long = 0
    private var teamCId: Long = 0

    @Before
    fun createDatabase() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).allowMainThreadQueries().build()

        val tournamentDao = database.tournamentDao()
        val teamDao = database.teamDao()
        val relationDao = database.teamsInTournamentDao()

        tournamentId = tournamentDao.insertTournament(
            Tournament(
                name = "Test",
                sport = "Pilka nozna",
                startDate = "2026-12-20",
                endDate = "2026-12-21"
            )
        )

        teamAId = teamDao.insertTeam(Team(name = "A", sport = "Pilka nozna"))
        teamBId = teamDao.insertTeam(Team(name = "B", sport = "Pilka nozna"))
        teamCId = teamDao.insertTeam(Team(name = "C", sport = "Pilka nozna"))

        relationDao.addTeamToTournament(TeamsInTournament(tournamentId, teamAId))
        relationDao.addTeamToTournament(TeamsInTournament(tournamentId, teamBId))
        relationDao.addTeamToTournament(TeamsInTournament(tournamentId, teamCId))
    }

    @After
    fun closeDatabase()
    {
        database.close()
    }

    @Test
    fun tableCalculatesWinDrawAndLossCorrectly() = runBlocking {
        val matchDao = database.matchDao()

        matchDao.insertMatch(
            Match(
                tournamentID = tournamentId,
                homeTeamID = teamAId,
                awayTeamID = teamBId,
                status = MatchStatus.PLAYED,
                homeScore = 3,
                awayScore = 1
            )
        )

        matchDao.insertMatch(
            Match(
                tournamentID = tournamentId,
                homeTeamID = teamBId,
                awayTeamID = teamCId,
                status = MatchStatus.PLAYED,
                homeScore = 2,
                awayScore = 2
            )
        )

        val table = matchDao.getTournamentTable(tournamentId)

        val teamA = table.first { it.teamId == teamAId }
        val teamB = table.first { it.teamId == teamBId }
        val teamC = table.first { it.teamId == teamCId }

        assertEquals(1, teamA.wins)
        assertEquals(3, teamA.classificationPoints)

        assertEquals(1, teamB.draws)
        assertEquals(1, teamB.losses)
        assertEquals(1, teamB.classificationPoints)

        assertEquals(1, teamC.draws)
        assertEquals(1, teamC.classificationPoints)
    }

    @Test
    fun tableRecalculatesAfterMatchResultUpdate() = runBlocking {
        val matchDao = database.matchDao()

        val matchId = matchDao.insertMatch(
            Match(
                tournamentID = tournamentId,
                homeTeamID = teamAId,
                awayTeamID = teamBId,
                status = MatchStatus.PLAYED,
                homeScore = 3,
                awayScore = 1
            )
        )

        var table = matchDao.getTournamentTable(tournamentId)

        var teamA = table.first { it.teamId == teamAId }
        var teamB = table.first { it.teamId == teamBId }

        assertEquals(3, teamA.classificationPoints)
        assertEquals(0, teamB.classificationPoints)

        val match = matchDao.getMatchById(matchId)!!

        matchDao.updateMatch(
            match.copy(
                homeScore = 1,
                awayScore = 2
            )
        )

        table = matchDao.getTournamentTable(tournamentId)

        teamA = table.first { it.teamId == teamAId }
        teamB = table.first { it.teamId == teamBId }

        assertEquals(0, teamA.classificationPoints)
        assertEquals(3, teamB.classificationPoints)
    }
}
