package pl.turniejmobilny.app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.util.Log
import androidx.lifecycle.lifecycleScope
import androidx.room.withTransaction
import kotlinx.coroutines.launch
import pl.turniejmobilny.app.data.DatabaseProvider
import pl.turniejmobilny.app.data.entity.*
class MainActivity : AppCompatActivity()
{
    override fun onCreate(savedInstanceState: Bundle?)
    {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        lifecycleScope.launch {
            val database = DatabaseProvider.getDatabase(this@MainActivity)

            val tournamentDao = database.tournamentDao()
            val teamDao = database.teamDao()
            val relationDao = database.teamsInTournamentDao()
            val matchDao = database.matchDao()

            var tournamentId = 0L
            var matchId = 0L

            try
            {
                database.withTransaction {

                    // Tworzymy turniej
                    tournamentId = tournamentDao.insertTournament(
                        Tournament(
                            name = "Test FK",
                            sport = "Piłka nożna",
                            startDate = "2026-12-20",
                            endDate = "2026-12-22"
                        )
                    )

                    // Tworzymy drużyny
                    val team1Id = teamDao.insertTeam(
                        Team(name = "GKS Katowice", sport = "Piłka nożna")
                    )

                    val team2Id = teamDao.insertTeam(
                        Team(name = "Ruch Chorzów", sport = "Piłka nożna")
                    )

                    // Przypisujemy drużyny do turnieju
                    relationDao.addTeamToTournament(
                        TeamsInTournament(tournamentId, team1Id)
                    )

                    relationDao.addTeamToTournament(
                        TeamsInTournament(tournamentId, team2Id)
                    )

                    // Tworzymy mecz
                    matchId = matchDao.insertMatch(
                        Match(
                            tournamentID = tournamentId,
                            homeTeamID = team1Id,
                            awayTeamID = team2Id
                        )
                    )
                }

                Log.d("TournamentTest", "Transakcja zakończona pomyślnie")
                Log.d("TournamentTest", "Turniej ID: $tournamentId")
                Log.d("TournamentTest", "Mecz ID: $matchId")

                // Odczytujemy zapisany mecz
                val match = matchDao.getMatchById(matchId)

                if (match != null)
                {
                    Log.d(
                        "TournamentTest",
                        "Mecz: ${match.homeTeamID} : ${match.awayTeamID}"
                    )
                }
            }
            catch (e: Exception)
            {
                Log.e("TournamentTest", "Błąd transakcji", e)
            }

// Pobieramy turniej wraz z drużynami

            val tournaments =
                tournamentDao.getAllTournaments()

            for (tournament in tournaments)
            {
                val tint = relationDao.getTeamsForTournament(tournament.id)
                for (team in tint)
                    Log.d("TournamentTest", "turniej: ${tournament.name}, druzyna: ${team.name}(${team.id})")
            }
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main))
        { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}