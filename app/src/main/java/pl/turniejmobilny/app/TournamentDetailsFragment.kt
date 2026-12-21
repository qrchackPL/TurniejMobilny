package pl.turniejmobilny.app

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import android.widget.TextView
import android.widget.Button
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import kotlinx.coroutines.launch
import pl.turniejmobilny.app.data.DatabaseProvider
import java.time.LocalDate
import java.time.LocalDateTime

class TournamentDetailsFragment : Fragment(R.layout.fragment_tournament_details)
{
    companion object
    {
        private const val ARG_TOURNAMENT_ID = "tournament_id"

        fun newInstance(tournamentId: Long): TournamentDetailsFragment
        {
            return TournamentDetailsFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_TOURNAMENT_ID, tournamentId)
                }
            }
        }
    }

    private var tournamentId: Long = 0
    private var selectedPanelId: Int = R.id.panelTeams

    private fun loadTeams()
    {
        lifecycleScope.launch {
            val database = DatabaseProvider.getDatabase(requireContext())

            val teams = database.teamsInTournamentDao()
                .getTeamsForTournament(tournamentId)

            val recyclerTeams = view?.findViewById<RecyclerView>(
                R.id.recyclerTournamentTeams
            ) ?: return@launch

            recyclerTeams.adapter = TournamentTeamAdapter(
                teams,
                { team ->
                    lifecycleScope.launch {
                        val result = database.teamsInTournamentDao()
                            .removeTeamFromTournament(tournamentId, team.id)
                        if (result > 0)
                        {
                            Toast.makeText(
                                requireContext(),
                                "Drużyna usunięta z turnieju",
                                Toast.LENGTH_SHORT
                            ).show()

                            loadTeams()
                        }
                        else
                        {
                            Toast.makeText(
                                requireContext(),
                                "Nie można usunąć drużyny — jest przypisana do meczu",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },
                { team ->
                    parentFragmentManager.beginTransaction()
                        .replace(
                            R.id.fragment_container,
                            TeamMatchFragment.newInstance(tournamentId, team.id, team.name)
                        )
                        .addToBackStack(null)
                        .commit()
                }
            )
        }
    }
    private fun loadMatches()
    {
        lifecycleScope.launch {
            val database = DatabaseProvider.getDatabase(requireContext())

            val matches = database.matchDao()
                .getMatchesForTournament(tournamentId)

            val recyclerMatches = requireView()
                .findViewById<RecyclerView>(R.id.recyclerTournamentMatches)

            recyclerMatches.adapter = MatchAdapter(matches) { matchId ->
                parentFragmentManager.beginTransaction()
                    .replace(
                        R.id.fragment_container,
                        MatchEditFragment.newInstance(tournamentId, matchId)
                    )
                    .addToBackStack(null)
                    .commit()
            }
        }
    }
    private fun loadSchedule()
    {
        lifecycleScope.launch {
            val database = DatabaseProvider.getDatabase(requireContext())
            val matches = database.matchDao().getMatchesWithReservations(tournamentId)

            val items = mutableListOf<TournamentScheduleItem>()
            var previousDate: LocalDate? = null

            for (match in matches)
            {
                val startTime = match.startTime ?: continue
                val date = LocalDateTime.parse(startTime).toLocalDate()

                if (date != previousDate)
                {
                    items.add(TournamentScheduleItem.DayHeader(date))
                    previousDate = date
                }

                items.add(TournamentScheduleItem.MatchEntry(match))
            }

            val recyclerSchedule = requireView()
                .findViewById<RecyclerView>(R.id.recyclerTournamentSchedule)

            recyclerSchedule.adapter = TournamentScheduleAdapter(items)
            {
                    matchId ->
                parentFragmentManager.beginTransaction()
                    .replace(
                        R.id.fragment_container,
                        MatchEditFragment.newInstance(tournamentId, matchId)
                    )
                    .addToBackStack(null)
                    .commit()
            }
        }
    }
    private fun loadTable()
    {
        lifecycleScope.launch        {
            val database = DatabaseProvider.getDatabase(requireContext())
            val teams = database.matchDao().getTournamentTable(tournamentId)

            val recyclerTable = requireView()
                .findViewById<RecyclerView>(R.id.recyclerTournamentTable)

            recyclerTable.adapter = TournamentTableAdapter(teams)
        }
    }
    private fun showPanel(view: View, panelId: Int)
    {
        selectedPanelId = panelId

        val panels = listOf(
            R.id.panelTeams,
            R.id.panelMatches,
            R.id.panelSchedule,
            R.id.panelTable
        )

        val tabs = mapOf(
            R.id.panelTeams to R.id.btnTabTeams,
            R.id.panelMatches to R.id.btnTabMatches,
            R.id.panelSchedule to R.id.btnTabSchedule,
            R.id.panelTable to R.id.btnTabTable
        )

        for (id in panels)
        {
            view.findViewById<View>(id).visibility =
                if (id == panelId) View.VISIBLE else View.GONE

            val button = view.findViewById<Button>(tabs[id]!!)

            if (id == panelId)
            {
                button.setBackgroundResource(R.drawable.bg_tab_active)
                button.backgroundTintList = null
                button.setTextColor(Color.WHITE)
            }
            else
            {
                button.setBackgroundResource(R.drawable.bg_tab_inactive)
                button.backgroundTintList = null
                button.setTextColor(
                    MaterialColors.getColor(button, com.google.android.material.R.attr.colorPrimary)
                )
            }
        }
    }

    private fun testTournamentTable()
    {
        lifecycleScope.launch  {
            val database = DatabaseProvider.getDatabase(requireContext())
            val table = database.matchDao().getTournamentTable(tournamentId)

            for (team in table)
            {
                Log.d(
                    "TournamentTable",
                    "${team.teamName}: " +
                            "M=${team.matchesPlayed}, " +
                            "W=${team.wins}, " +
                            "R=${team.draws}, " +
                            "P=${team.losses}, " +
                            "B=${team.goalsScored}:${team.goalsConceded}, " +
                            "Bilans=${team.goalDifference}, " +
                            "Pkt=${team.classificationPoints}"
                )
            }
        }
    }

    override fun onResume()
    {
        super.onResume()

        loadTable()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)
        tournamentId = requireArguments().getLong(ARG_TOURNAMENT_ID)

        val recyclerTeams = view.findViewById<RecyclerView>(
            R.id.recyclerTournamentTeams
        )

        view.findViewById<Button>(R.id.btnTabTeams)
            .setOnClickListener {
                showPanel(view, R.id.panelTeams)
        }
        view.findViewById<Button>(R.id.btnTabMatches)
            .setOnClickListener {
                showPanel(view, R.id.panelMatches)
        }
        view.findViewById<Button>(R.id.btnTabSchedule)
            .setOnClickListener {
                showPanel(view, R.id.panelSchedule)
        }
        view.findViewById<Button>(R.id.btnTabTable)
            .setOnClickListener {
                showPanel(view, R.id.panelTable)
        }
        recyclerTeams.layoutManager = LinearLayoutManager(requireContext())

        val recyclerMatches = view.findViewById<RecyclerView>(R.id.recyclerTournamentMatches)
        recyclerMatches.layoutManager = LinearLayoutManager(requireContext())

        val recyclerSchedule = view.findViewById<RecyclerView>(R.id.recyclerTournamentSchedule)
        recyclerSchedule.layoutManager = LinearLayoutManager(requireContext())

        val recyclerTable = view.findViewById<RecyclerView>(R.id.recyclerTournamentTable)
        recyclerTable.layoutManager = LinearLayoutManager(requireContext())

        view.findViewById<Button>(R.id.btnEditTournament)
            .setOnClickListener {
                parentFragmentManager.beginTransaction()
                    .replace(
                        R.id.fragment_container,
                        TournamentEditFragment.newInstance(tournamentId)
                    )
                    .addToBackStack(null)
                    .commit()
            }
        view.findViewById<Button>(R.id.btnAddTeamToTournament)
            .setOnClickListener {
                parentFragmentManager.beginTransaction()
                    .replace(
                        R.id.fragment_container,
                        TournamentTeamSelectFragment.newInstance(tournamentId)
                    )
                    .addToBackStack(null)
                    .commit()
            }
        view.findViewById<Button>(R.id.btnAddMatch)
            .setOnClickListener {
                parentFragmentManager.beginTransaction()
                    .replace(
                        R.id.fragment_container,
                        MatchEditFragment.newInstance(tournamentId)
                    )
                    .addToBackStack(null)
                    .commit()
            }
        lifecycleScope.launch {
            val database = DatabaseProvider.getDatabase(requireContext())
            val tournament = database.tournamentDao()
                .getTournamentById(tournamentId)

            if (tournament != null)
            {
                view.findViewById<TextView>(R.id.txtTournamentName).text =
                    tournament.name

                view.findViewById<TextView>(R.id.txtTournamentSport).text =
                    tournament.sport

                view.findViewById<TextView>(R.id.txtTournamentDates).text =
                    "${tournament.startDate} – ${tournament.endDate}"
            }
        }
        showPanel(view, selectedPanelId)
        loadTeams()
        loadMatches()
        loadSchedule()
        //loadTable()
        //testTournamentTable()
    }
}