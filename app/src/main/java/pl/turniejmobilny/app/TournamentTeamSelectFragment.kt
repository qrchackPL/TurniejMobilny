package pl.turniejmobilny.app

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import pl.turniejmobilny.app.data.DatabaseProvider
import pl.turniejmobilny.app.data.entity.TeamsInTournament

class TournamentTeamSelectFragment : Fragment(R.layout.fragment_tournament_team_select)
{
    companion object
    {
        private const val ARG_TOURNAMENT_ID = "tournament_id"

        fun newInstance(tournamentId: Long): TournamentTeamSelectFragment
        {
            return TournamentTeamSelectFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_TOURNAMENT_ID, tournamentId)
                }
            }
        }
    }

    private var tournamentId: Long = 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)

        tournamentId = requireArguments().getLong(ARG_TOURNAMENT_ID)
        view.findViewById<Button>(R.id.btnCancelTeamSelection)
            .setOnClickListener {
                parentFragmentManager.popBackStack()
            }
        val recyclerTeams = view.findViewById<RecyclerView>(
            R.id.recyclerAvailableTeams
        )

        recyclerTeams.layoutManager = LinearLayoutManager(requireContext())

        val txtSport = view.findViewById<TextView>(
            R.id.txtSelectTeamsSport
        )

        lifecycleScope.launch{
            val database = DatabaseProvider.getDatabase(requireContext())

            val tournament = database.tournamentDao()
                .getTournamentById(tournamentId)

            if (tournament != null)
            {
                txtSport.text = tournament.sport

                val teams = database.teamDao()
                    .getTeamsBySport(tournament.sport)

                val assignedTeams = database.teamsInTournamentDao()
                    .getTeamsForTournament(tournamentId)

                val assignedIds = assignedTeams.map { it.id }.toSet()
                val availableTeams = teams.filter { it.id !in assignedIds }

                val adapter = TeamSelectionAdapter(availableTeams)
                recyclerTeams.adapter = adapter
            }
        }
        view.findViewById<Button>(R.id.btnAddSelectedTeams).setOnClickListener{
            lifecycleScope.launch {
                val database = DatabaseProvider.getDatabase(requireContext())
                val adapter = recyclerTeams.adapter as TeamSelectionAdapter
                val selectedIds = adapter.getSelectedTeamIds()

                selectedIds.forEach { teamId ->
                    database.teamsInTournamentDao().addTeamToTournament(
                        TeamsInTournament(
                            tournamentId = tournamentId,
                            teamId = teamId
                        )
                    )
                }

                parentFragmentManager.popBackStack()
            }
        }
    }
}