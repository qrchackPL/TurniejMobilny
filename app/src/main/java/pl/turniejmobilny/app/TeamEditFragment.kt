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
import pl.turniejmobilny.app.data.entity.Team

class TeamEditFragment : Fragment()
{
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View
    {
        return inflater.inflate(
            R.layout.fragment_team_edit,
            container,
            false
        )
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)

        val name = view.findViewById<EditText>(R.id.editTeamName)
        val sport = view.findViewById<EditText>(R.id.editTeamSport)
        val btnSave = view.findViewById<Button>(R.id.btnSaveTeam)

        btnSave.setOnClickListener {
            lifecycleScope.launch {
                val team = Team(
                    name = name.text.toString(),
                    sport = sport.text.toString()
                )

                val database = DatabaseProvider.getDatabase(requireContext())
                database.teamDao().insertTeam(team)

                parentFragmentManager.popBackStack()
            }
        }
    }
}