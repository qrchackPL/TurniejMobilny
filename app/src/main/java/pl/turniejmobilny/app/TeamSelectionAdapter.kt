package pl.turniejmobilny.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.recyclerview.widget.RecyclerView
import pl.turniejmobilny.app.data.entity.Team


class TeamSelectionAdapter(
    private val teams: List<Team>
) : RecyclerView.Adapter<TeamSelectionAdapter.TeamViewHolder>()
{
    private val selectedTeamIds = mutableSetOf<Long>()

    class TeamViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
    {
        val checkBox: CheckBox = itemView.findViewById(R.id.checkSelectTeam)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeamViewHolder
    {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_team_selection, parent, false)

        return TeamViewHolder(view)
    }

    override fun onBindViewHolder(holder: TeamViewHolder, position: Int)
    {
        val team = teams[position]

        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.text = team.name
        holder.checkBox.isChecked = selectedTeamIds.contains(team.id)

        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked)
                selectedTeamIds.add(team.id)
            else
                selectedTeamIds.remove(team.id)
        }
    }

    override fun getItemCount(): Int
    {
        return teams.size
    }

    fun getSelectedTeamIds(): Set<Long>
    {
        return selectedTeamIds
    }
}
