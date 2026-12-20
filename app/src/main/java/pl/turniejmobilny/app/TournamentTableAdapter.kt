package pl.turniejmobilny.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import pl.turniejmobilny.app.data.dao.TournamentTableItem

class TournamentTableAdapter(
    private val teams: List<TournamentTableItem>
) : RecyclerView.Adapter<TournamentTableAdapter.TableViewHolder>()
{
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TableViewHolder
    {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tournament_table, parent, false)

        return TableViewHolder(view)
    }

    override fun onBindViewHolder(holder: TableViewHolder, position: Int)
    {
        holder.bind(teams[position], position + 1)
    }

    override fun getItemCount(): Int = teams.size

    class TableViewHolder(view: View) : RecyclerView.ViewHolder(view)
    {
        fun bind(team: TournamentTableItem, position: Int)
        {
            itemView.findViewById<TextView>(R.id.txtTablePosition).text = "$position."
            itemView.findViewById<TextView>(R.id.txtTableTeam).text = team.teamName
            itemView.findViewById<TextView>(R.id.txtTableMatches).text = team.matchesPlayed.toString()
            itemView.findViewById<TextView>(R.id.txtTableWins).text = team.wins.toString()
            itemView.findViewById<TextView>(R.id.txtTableDraws).text = team.draws.toString()
            itemView.findViewById<TextView>(R.id.txtTableLosses).text = team.losses.toString()

            itemView.findViewById<TextView>(R.id.txtTableGoals).text =
                "${team.goalsScored}:${team.goalsConceded}"

            itemView.findViewById<TextView>(R.id.txtTablePoints).text =
                team.classificationPoints.toString()
        }
    }
}