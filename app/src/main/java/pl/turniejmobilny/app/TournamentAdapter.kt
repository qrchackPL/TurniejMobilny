package pl.turniejmobilny.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import pl.turniejmobilny.app.data.entity.Tournament

class TournamentAdapter(
    private val tournaments: List<Tournament>
) : RecyclerView.Adapter<TournamentAdapter.TournamentViewHolder>()
{
    class TournamentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
    {
        val name: TextView = itemView.findViewById(R.id.txtTournamentName)
        val sport: TextView = itemView.findViewById(R.id.txtTournamentSport)
        val dates: TextView = itemView.findViewById(R.id.txtTournamentDates)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TournamentViewHolder
    {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tournament, parent, false)

        return TournamentViewHolder(view)
    }

    override fun onBindViewHolder(holder: TournamentViewHolder, position: Int)
    {
        val tournament = tournaments[position]

        holder.name.text = tournament.name
        holder.sport.text = tournament.sport
        holder.dates.text = "${tournament.startDate} – ${tournament.endDate}"
    }

    override fun getItemCount(): Int
    {
        return tournaments.size
    }
}