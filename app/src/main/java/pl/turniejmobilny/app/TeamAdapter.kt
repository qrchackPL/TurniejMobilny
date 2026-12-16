package pl.turniejmobilny.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import pl.turniejmobilny.app.data.entity.Team

class TeamAdapter(
    private val teams: List<Team>
) : RecyclerView.Adapter<TeamAdapter.TeamViewHolder>()
{
    class TeamViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
    {
        val name: TextView = itemView.findViewById(R.id.txtTeamName)
        val sport: TextView = itemView.findViewById(R.id.txtTeamSport)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeamViewHolder
    {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_team, parent, false)

        return TeamViewHolder(view)
    }

    override fun onBindViewHolder(holder: TeamViewHolder, position: Int)
    {
        val team = teams[position]

        holder.name.text = team.name
        holder.sport.text = team.sport
    }

    override fun getItemCount(): Int
    {
        return teams.size
    }
}