package pl.turniejmobilny.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import pl.turniejmobilny.app.data.entity.Tournament

class TournamentAdapter(
    private val tournaments: List<Tournament>,
    private val onTournamentClicked: (Tournament) -> Unit,
    private val onDeleteConfirmed: (Tournament) -> Unit
) : RecyclerView.Adapter<TournamentAdapter.TournamentViewHolder>()
{
    private var confirmingTournamentId: Long? = null
    class TournamentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
    {
        val name: TextView = itemView.findViewById(R.id.txtTournamentName)
        val sport: TextView = itemView.findViewById(R.id.txtTournamentSport)
        val dates: TextView = itemView.findViewById(R.id.txtTournamentDates)

        val normalContent: androidx.constraintlayout.widget.Group =
            itemView.findViewById(R.id.tournamentContent)

        val deleteConfirmation: View =
            itemView.findViewById(R.id.deleteConfirmation)

        val deleteButton: ImageButton =
            itemView.findViewById(R.id.btnDeleteTournament)

        val confirmButton: ImageButton =
            itemView.findViewById(R.id.btnItemDeleteConf)

        val cancelButton: ImageButton =
            itemView.findViewById(R.id.btnItemDeleteCanc)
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

        holder.normalContent.visibility =
            if (confirmingTournamentId == tournament.id) View.GONE else View.VISIBLE

        holder.deleteConfirmation.visibility =
            if (confirmingTournamentId == tournament.id) View.VISIBLE else View.GONE

        holder.deleteButton.setOnClickListener {
            val previousPosition = tournaments.indexOfFirst {
                it.id == confirmingTournamentId
            }

            confirmingTournamentId = tournament.id

            if (previousPosition >= 0)
                notifyItemChanged(previousPosition)

            notifyItemChanged(holder.bindingAdapterPosition)
        }

        holder.cancelButton.setOnClickListener {
            confirmingTournamentId = null
            notifyItemChanged(holder.bindingAdapterPosition)
        }

        holder.confirmButton.setOnClickListener {
            confirmingTournamentId = null
            notifyItemChanged(holder.bindingAdapterPosition)

            onDeleteConfirmed(tournament)
        }
        holder.itemView.setOnClickListener {
            onTournamentClicked(tournament)
        }
    }

    override fun getItemCount(): Int
    {
        return tournaments.size
    }
}