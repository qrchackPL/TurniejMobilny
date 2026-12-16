package pl.turniejmobilny.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import pl.turniejmobilny.app.data.DatabaseProvider
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.widget.Button
class TournamentFragment : Fragment()
{
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View
    {
        return inflater.inflate(
            R.layout.fragment_tournament,
            container,
            false
        )
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerTournaments)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val btnAddTournament = view.findViewById<FloatingActionButton>(R.id.btnAddTournament)
        btnAddTournament.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, TournamentEditFragment())
                .addToBackStack(null)
                .commit()
        }

        val btnTeams = view.findViewById<Button>(R.id.btnTeams)
        btnTeams.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, TeamFragment())
                .addToBackStack(null)
                .commit()
        }

        lifecycleScope.launch{
            val database = DatabaseProvider.getDatabase(requireContext())
            val tournaments = database.tournamentDao().getAllTournaments()

            recyclerView.adapter = TournamentAdapter(tournaments)
        }
    }
}