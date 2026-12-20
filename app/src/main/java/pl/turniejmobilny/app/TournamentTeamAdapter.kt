package pl.turniejmobilny.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import pl.turniejmobilny.app.data.entity.Team

class TournamentTeamAdapter(
    private val teams: List<Team>,
    private val onRemoveTeamClicked: (Team) -> Unit,
    private val onTeamClicked: (Team) -> Unit
) : RecyclerView.Adapter<TournamentTeamAdapter.TeamViewHolder>()
{
    class TeamViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
    {
        val name: TextView = itemView.findViewById(R.id.txtTeamName)
        val sport: TextView = itemView.findViewById(R.id.txtTeamSport)
        val btnRemoveTeam: ImageButton =
            itemView.findViewById(R.id.btnRemoveTeam)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeamViewHolder
    {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tournament_team, parent, false)

        return TeamViewHolder(view)
    }

    override fun onBindViewHolder(holder: TeamViewHolder, position: Int)
    {
        val team = teams[position]

        holder.name.text = team.name
        holder.sport.text = team.sport

        holder.btnRemoveTeam.setOnClickListener {
            onRemoveTeamClicked(team)
        }

        holder.itemView.setOnClickListener {
            onTeamClicked(team)
        }
    }

    override fun getItemCount(): Int
    {
        return teams.size
    }
}