package pl.turniejmobilny.app

import pl.turniejmobilny.app.data.dao.MatchListItem
import java.time.LocalDate

sealed class TournamentScheduleItem
{
    data class DayHeader(
        val date: LocalDate
    ) : TournamentScheduleItem()

    data class MatchEntry(
        val match: MatchListItem
    ) : TournamentScheduleItem()
}