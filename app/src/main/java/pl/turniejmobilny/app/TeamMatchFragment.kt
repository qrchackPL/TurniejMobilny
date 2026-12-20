package pl.turniejmobilny.app

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import pl.turniejmobilny.app.data.DatabaseProvider

class TeamMatchFragment : Fragment(R.layout.fragment_team_match)
{
    companion object
    {
        private const val ARG_TOURNAMENT_ID = "tournament_id"
        private const val ARG_TEAM_ID = "team_id"
        private const val ARG_TEAM_NAME = "team_name"

        fun newInstance(
            tournamentId: Long,
            teamId: Long,
            teamName: String
        ): TeamMatchFragment
        {
            return TeamMatchFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_TOURNAMENT_ID, tournamentId)
                    putLong(ARG_TEAM_ID, teamId)
                    putString(ARG_TEAM_NAME, teamName)
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)

        val tournamentId = requireArguments().getLong(ARG_TOURNAMENT_ID)
        val teamId = requireArguments().getLong(ARG_TEAM_ID)
        val teamName = requireArguments().getString(ARG_TEAM_NAME)

        view.findViewById<TextView>(R.id.txtTeamMatchName).text = teamName

        val recyclerMatches = view.findViewById<RecyclerView>(
            R.id.recyclerTeamMatches
        )

        recyclerMatches.layoutManager = LinearLayoutManager(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            val database = DatabaseProvider.getDatabase(requireContext())

            val matches = database.matchDao()
                .getMatchesForTeam(tournamentId, teamId)

            recyclerMatches.adapter = MatchAdapter(matches)
            { matchId ->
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
}