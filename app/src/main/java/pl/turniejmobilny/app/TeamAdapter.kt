package pl.turniejmobilny.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.constraintlayout.widget.Group
import androidx.recyclerview.widget.RecyclerView
import pl.turniejmobilny.app.data.entity.Team

class TeamAdapter(
    private val teams: List<Team>,
    private val onDeleteConfirmed: (Team) -> Unit
) : RecyclerView.Adapter<TeamAdapter.TeamViewHolder>()
{
    private var confirmingTeamId: Long? = null
    class TeamViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
    {
        val name: TextView = itemView.findViewById(R.id.txtTeamName)
        val sport: TextView = itemView.findViewById(R.id.txtTeamSport)

        val normalContent: Group = itemView.findViewById(R.id.teamContent)
        val deleteConfirmation: View = itemView.findViewById(R.id.deleteConfirmation)

        val deleteButton: ImageButton = itemView.findViewById(R.id.btnDeleteTeam)

        val confirmButton: ImageButton = itemView.findViewById(R.id.btnItemDeleteConf)
        val cancelButton: ImageButton = itemView.findViewById(R.id.btnItemDeleteCanc)

        val itemName: TextView = itemView.findViewById(R.id.txtItemName)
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
        holder.itemName.text = team.name

        val isConfirming = confirmingTeamId == team.id

        holder.normalContent.visibility =
            if (isConfirming) View.GONE else View.VISIBLE

        holder.deleteConfirmation.visibility =
            if (isConfirming) View.VISIBLE else View.GONE

        holder.deleteButton.setOnClickListener {
            val previousPosition = teams.indexOfFirst {
                it.id == confirmingTeamId
            }

            confirmingTeamId = team.id

            if (previousPosition >= 0)
                notifyItemChanged(previousPosition)

            notifyItemChanged(holder.bindingAdapterPosition)
        }

        holder.cancelButton.setOnClickListener {
            confirmingTeamId = null
            notifyItemChanged(holder.bindingAdapterPosition)
        }

        holder.confirmButton.setOnClickListener {
            confirmingTeamId = null
            notifyItemChanged(holder.bindingAdapterPosition)

            onDeleteConfirmed(team)
        }
    }

    override fun getItemCount(): Int
    {
        return teams.size
    }
}