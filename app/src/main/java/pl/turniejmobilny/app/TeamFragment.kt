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
import android.widget.Toast

class TeamFragment : Fragment()
{
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View
    {
        return inflater.inflate(
            R.layout.fragment_team,
            container,
            false
        )
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerTeams)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        fun loadTeams()
        {
            lifecycleScope.launch{
                val database = DatabaseProvider.getDatabase(requireContext())
                val teams = database.teamDao().getAllTeams()

                recyclerView.adapter = TeamAdapter(teams) { team ->
                    lifecycleScope.launch{
                        try
                        {
                            database.teamDao().deleteTeam(team)

                            Toast.makeText(
                                requireContext(),
                                "Usunięto drużynę: ${team.name}",
                                Toast.LENGTH_SHORT
                            ).show()

                            loadTeams()
                        }
                        catch (e: Exception)
                        {
                            Toast.makeText(
                                requireContext(),
                                "Nie wolno usunąć drużyny zarejestrowanej w turnieju",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
        val btnAddTeam = view.findViewById<FloatingActionButton>(R.id.btnAddTeam)

        btnAddTeam.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, TeamEditFragment())
                .addToBackStack(null)
                .commit()
        }

        loadTeams()
    }
}