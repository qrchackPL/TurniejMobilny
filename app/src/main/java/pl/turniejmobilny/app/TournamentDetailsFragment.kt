package pl.turniejmobilny.app

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import pl.turniejmobilny.app.data.DatabaseProvider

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

    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)

        tournamentId = requireArguments().getLong(ARG_TOURNAMENT_ID)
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
    }
}