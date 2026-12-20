package pl.turniejmobilny.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

import android.widget.Button
import android.widget.EditText
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import pl.turniejmobilny.app.data.DatabaseProvider
import pl.turniejmobilny.app.data.entity.Tournament

class TournamentEditFragment : Fragment()
{
    companion object
    {
        private const val ARG_TOURNAMENT_ID = "tournament_id"

        fun newInstance(tournamentId: Long? = null): TournamentEditFragment
        {
            return TournamentEditFragment().apply {
                arguments = Bundle().apply {
                    tournamentId?.let {
                        putLong(ARG_TOURNAMENT_ID, it)
                    }
                }
            }
        }
    }

    private var tournamentId: Long? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View
    {
        return inflater.inflate(
            R.layout.fragment_tournament_edit,
            container,
            false
        )
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)

        tournamentId = arguments?.let {
            if (it.containsKey(ARG_TOURNAMENT_ID))
                it.getLong(ARG_TOURNAMENT_ID)
            else
                null
        }
        val name = view.findViewById<EditText>(R.id.editTournamentName)
        val sport = view.findViewById<EditText>(R.id.editTournamentSport)
        val startDate = view.findViewById<EditText>(R.id.editTournamentStartDate)
        val endDate = view.findViewById<EditText>(R.id.editTournamentEndDate)
        val btnSave = view.findViewById<Button>(R.id.btnSaveTournament)

        if (tournamentId != null)
        {
            lifecycleScope.launch{
                val database = DatabaseProvider.getDatabase(requireContext())
                val tournament = database.tournamentDao()
                    .getTournamentById(tournamentId!!)

                if (tournament != null)
                {
                    name.setText(tournament.name)
                    sport.setText(tournament.sport)
                    startDate.setText(tournament.startDate)
                    endDate.setText(tournament.endDate)

                    val teamCount = database.teamsInTournamentDao()
                        .getTeamCountForTournament(tournamentId!!)

                    if (teamCount > 0)
                    {
                        sport.isEnabled = false
                    }
                }
            }
        }
        btnSave.setOnClickListener {
            lifecycleScope.launch {
                val tournament = Tournament(
                    id = tournamentId ?: 0,
                    name = name.text.toString(),
                    sport = sport.text.toString(),
                    startDate = startDate.text.toString(),
                    endDate = endDate.text.toString()
                )

                val database = DatabaseProvider.getDatabase(requireContext())

                if (tournamentId == null)
                    database.tournamentDao().insertTournament(tournament)
                else
                    database.tournamentDao().updateTournament(tournament)

                parentFragmentManager.popBackStack()
            }
        }
    }
}