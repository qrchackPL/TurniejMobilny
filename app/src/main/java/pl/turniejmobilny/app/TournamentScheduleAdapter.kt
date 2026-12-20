package pl.turniejmobilny.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import pl.turniejmobilny.app.data.entity.MatchStatus
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class TournamentScheduleAdapter(
    private val items: List<TournamentScheduleItem>,
    private val onMatchClicked: (Long) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>()
{
    companion object
    {
        private const val TYPE_DAY = 0
        private const val TYPE_MATCH = 1
    }

    override fun getItemViewType(position: Int): Int
    {
        return when (items[position])
        {
            is TournamentScheduleItem.DayHeader -> TYPE_DAY
            is TournamentScheduleItem.MatchEntry -> TYPE_MATCH
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder
    {
        val inflater = LayoutInflater.from(parent.context)

        return when (viewType)
        {
            TYPE_DAY ->
            {
                val view = inflater.inflate(
                    R.layout.item_schedule_day,
                    parent,
                    false
                )
                DayViewHolder(view)
            }

            else ->
            {
                val view = inflater.inflate(
                    R.layout.item_schedule_match,
                    parent,
                    false
                )
                MatchViewHolder(view, onMatchClicked)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int)
    {
        when (val item = items[position])
        {
            is TournamentScheduleItem.DayHeader ->
            {
                (holder as DayViewHolder).bind(item)
            }

            is TournamentScheduleItem.MatchEntry ->
            {
                (holder as MatchViewHolder).bind(item)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    class DayViewHolder(view: View) : RecyclerView.ViewHolder(view)
    {
        fun bind(item: TournamentScheduleItem.DayHeader)
        {
            val textDate = itemView.findViewById<TextView>(R.id.txtScheduleDay)

            textDate.text = item.date.format(
                DateTimeFormatter.ofPattern("EEEE, dd.MM.yyyy", Locale("pl", "PL"))
            ).uppercase(Locale("pl", "PL"))
        }
    }

    class MatchViewHolder(
        view: View,
        private val onMatchClicked: (Long) -> Unit
    ) : RecyclerView.ViewHolder(view)
    {
        fun bind(item: TournamentScheduleItem.MatchEntry)
        {
            val match = item.match

            val txtTime = itemView.findViewById<TextView>(R.id.txtScheduleTime)
            val txtTeams = itemView.findViewById<TextView>(R.id.txtScheduleTeams)
            val txtField = itemView.findViewById<TextView>(R.id.txtScheduleField)
            val txtResult = itemView.findViewById<TextView>(R.id.txtScheduleResult)

            txtTime.text = match.startTime?.let {
                LocalDateTime.parse(it)
                    .format(DateTimeFormatter.ofPattern("HH:mm"))
            } ?: "--:--"

            txtTeams.text = "${match.homeTeam} – ${match.awayTeam}"
            txtField.text = match.fieldName ?: ""

            txtResult.text = when (match.status)
            {
                MatchStatus.PLAYED ->
                    "${match.homeScore ?: "-"} : ${match.awayScore ?: "-"}"

                MatchStatus.CANCELLED ->
                    "ODWOŁANY"

                MatchStatus.SCHEDULED ->
                    ""
            }

            itemView.setOnClickListener {
                onMatchClicked(match.id)
            }
        }
    }
}