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

        val name = view.findViewById<EditText>(R.id.editTournamentName)
        val sport = view.findViewById<EditText>(R.id.editTournamentSport)
        val startDate = view.findViewById<EditText>(R.id.editTournamentStartDate)
        val endDate = view.findViewById<EditText>(R.id.editTournamentEndDate)
        val btnSave = view.findViewById<Button>(R.id.btnSaveTournament)

        btnSave.setOnClickListener {
            lifecycleScope.launch {
                val tournament = Tournament(
                    name = name.text.toString(),
                    sport = sport.text.toString(),
                    startDate = startDate.text.toString(),
                    endDate = endDate.text.toString()
                )

                val database = DatabaseProvider.getDatabase(requireContext())
                database.tournamentDao().insertTournament(tournament)

                parentFragmentManager.popBackStack()
            }
        }
    }
}