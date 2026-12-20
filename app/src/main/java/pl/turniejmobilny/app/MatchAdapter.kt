package pl.turniejmobilny.app
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import pl.turniejmobilny.app.data.dao.MatchListItem
import pl.turniejmobilny.app.data.entity.MatchStatus

class MatchAdapter(
    private val matches: List<MatchListItem>,
    private val onMatchClicked: (Long) -> Unit
) : RecyclerView.Adapter<MatchAdapter.MatchViewHolder>()
{
    class MatchViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
    {
        val teams: TextView = itemView.findViewById(R.id.txtMatchTeams)
        val date: TextView = itemView.findViewById(R.id.txtMatchDate)
        val field: TextView = itemView.findViewById(R.id.txtMatchField)
        val duration: TextView = itemView.findViewById(R.id.txtMatchDuration)
        val score: TextView = itemView.findViewById(R.id.txtMatchScore)
        val status: TextView = itemView.findViewById(R.id.txtMatchStatus)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatchViewHolder
    {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_match, parent, false)

        return MatchViewHolder(view)
    }
    override fun onBindViewHolder(holder: MatchViewHolder, position: Int)
    {
        val match = matches[position]

        holder.teams.text = "${match.homeTeam} - ${match.awayTeam}"
        holder.duration.text = "${match.durationMinutes} minut"
        if (match.startTime != null && match.fieldName != null)
        {
            holder.date.visibility = View.VISIBLE
            holder.field.visibility = View.VISIBLE

            holder.date.text = match.startTime
            holder.field.text = match.fieldName
        }
        else
        {
            holder.date.visibility = View.GONE
            holder.field.visibility = View.GONE
        }
        if (match.homeScore != null && match.awayScore != null)
        {
            holder.score.visibility = View.VISIBLE
            holder.score.text = "${match.homeScore} : ${match.awayScore}"
        }
        else
        {
            holder.score.visibility = View.GONE
        }

        holder.status.text = when (match.status)
        {
            MatchStatus.SCHEDULED -> "ZAPLANOWANY"
            MatchStatus.PLAYED -> "ROZEGRANY"
            MatchStatus.CANCELLED -> "ODWOŁANY"
        }
        holder.itemView.setOnClickListener {
            onMatchClicked(match.id)
        }
    }
    override fun getItemCount(): Int
    {
        return matches.size
    }
}