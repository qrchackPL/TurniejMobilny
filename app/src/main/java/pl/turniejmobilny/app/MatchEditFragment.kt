package pl.turniejmobilny.app

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import pl.turniejmobilny.app.data.AppDatabase
import pl.turniejmobilny.app.data.DatabaseProvider
import pl.turniejmobilny.app.data.entity.Field
import pl.turniejmobilny.app.data.entity.Match
import pl.turniejmobilny.app.data.entity.MatchStatus
import pl.turniejmobilny.app.data.entity.Reservation
import pl.turniejmobilny.app.data.entity.Team
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MatchEditFragment : Fragment(R.layout.fragment_match_edit)
{
    companion object
    {
        private const val ARG_TOURNAMENT_ID = "tournament_id"
        private const val ARG_MATCH_ID = "match_id"

        fun newInstance(tournamentId: Long): MatchEditFragment
        {
            return MatchEditFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_TOURNAMENT_ID, tournamentId)
                }
            }
        }
        fun newInstance(tournamentId: Long, matchId: Long): MatchEditFragment
        {
            return MatchEditFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_TOURNAMENT_ID, tournamentId)
                    putLong(ARG_MATCH_ID, matchId)
                }
            }
        }
    }

    // ==================================================
    // obsluga klikniecia editMatchDate
    // ==================================================
    private fun editMatchDate_OnClickListener(editMatchDate: EditText,
                                              dateFormatter: DateTimeFormatter)
    {
        val currentDate = if (editMatchDate.text.isNotEmpty())
        {
            LocalDate.parse(
                editMatchDate.text.toString(),
                dateFormatter
            )
        }
        else
        {
            LocalDate.now()
        }

        DatePickerDialog(requireContext(),
            { _, year, month, day ->
                val selectedDate = LocalDate.of(year, month + 1, day)
                editMatchDate.setText(selectedDate.format(dateFormatter))
            },
            currentDate.year,
            currentDate.monthValue - 1,
            currentDate.dayOfMonth
        ).show()
    }
    // ==================================================
    // obsluga klikniecia editMatchDate
    // ==================================================
    private fun editMatchTime_OnClickListener(editMatchTime: EditText,
                                              timeFormatter: DateTimeFormatter)
    {
        val currentTime = if (editMatchTime.text.isNotEmpty())
        {
            LocalTime.parse(
                editMatchTime.text.toString(),
                timeFormatter
            )
        }
        else
        {
            LocalTime.now()
        }

        TimePickerDialog(
            requireContext(),
            { _, hour, minute ->
                val selectedTime = LocalTime.of(hour, minute)

                editMatchTime.setText(
                    selectedTime.format(timeFormatter)
                )
            },
            currentTime.hour,
            currentTime.minute,
            true
        ).show()
    }

    // ==================================================
    // obsluga klikniecia btnSave
    // ==================================================
    private fun btnSave_onClickListener(editDuration: EditText,
                                        existingMatch: Match?,
                                        editMatchDate: EditText,
                                        dateFormatter: DateTimeFormatter,
                                        editMatchTime: EditText,
                                        timeFormatter: DateTimeFormatter,
                                        editHomeScore: EditText,
                                        editAwayScore: EditText,
                                        fields: List<Field>,
                                        spinnerField: Spinner,
                                        spinnerHome: Spinner,
                                        spinnerAway: Spinner,
                                        spinnerStatus: Spinner,
                                        homeTeams: MutableList<Team>,
                                        awayTeams: MutableList<Team>,
                                        tournamentId: Long,
                                        database: AppDatabase,
                                        existingReservation: Reservation? )
    {
        val duration = editDuration.text.toString().toIntOrNull()
        if (duration == null || duration <= 0)
        {
            Toast.makeText(requireContext(),
                           "Podaj prawidłowy czas trwania meczu",
                           Toast.LENGTH_SHORT ).show()
            return
        }
        var reservation: Reservation? = null

        if (existingMatch != null)
        {
            val dateText = editMatchDate.text.toString()
            val timeText = editMatchTime.text.toString()

            if (dateText.isNotEmpty() || timeText.isNotEmpty())
            {
                if (dateText.isEmpty() || timeText.isEmpty())
                {
                    Toast.makeText(requireContext(),
                                   "Wybierz zarówno datę, jak i godzinę",
                                   Toast.LENGTH_SHORT).show()
                    return
                }

                val selectedField = fields.getOrNull(spinnerField.selectedItemPosition)
                if (selectedField == null)
                {
                    Toast.makeText(requireContext(),
                                   "Wybierz boisko",
                                   Toast.LENGTH_SHORT).show()
                    return
                }

                val selectedDate = LocalDate.parse(dateText, dateFormatter )
                val selectedTime = LocalTime.parse(timeText, timeFormatter )
                val startTime = LocalDateTime.of(selectedDate, selectedTime)

                reservation = Reservation(
                    matchId = existingMatch.id,
                    fieldId = selectedField.id,
                    startTime = startTime.toString()
                )
            }
        }
        val homeTeam = homeTeams[spinnerHome.selectedItemPosition]
        val awayTeam = awayTeams[spinnerAway.selectedItemPosition]
        val selectedStatus = MatchStatus.values()[
            spinnerStatus.selectedItemPosition
        ]
        if (existingMatch?.status == MatchStatus.PLAYED &&
            selectedStatus == MatchStatus.CANCELLED)
        {
            Toast.makeText(
                requireContext(),
                "Nie można anulować rozegranego meczu",
                Toast.LENGTH_LONG
            ).show()

            return
        }
        if (selectedStatus == MatchStatus.PLAYED &&
            reservation == null &&
            existingReservation == null)
        {
            Toast.makeText(
                requireContext(),
                "Nie można rozegrać meczu bez rezerwacji boiska i terminu",
                Toast.LENGTH_LONG
            ).show()

            return
        }
        val homeScore = editHomeScore.text.toString().toIntOrNull()
        val awayScore = editAwayScore.text.toString().toIntOrNull()

        val match = Match(
            id = existingMatch?.id ?: 0,
            tournamentID = tournamentId,
            homeTeamID = homeTeam.id,
            awayTeamID = awayTeam.id,
            durationMinutes = duration,
            status = selectedStatus,
            homeScore = homeScore,
            awayScore = awayScore
        )
        viewLifecycleOwner.lifecycleScope.launch {
            if (reservation != null)
            {
                val conflicts = database.reservationDao().findFieldConflicts(
                    fieldId = reservation.fieldId,
                    startTime = reservation.startTime,
                    durationMinutes = duration,
                    excludedMatchId = existingMatch?.id ?: -1L
                )

                if (conflicts.isNotEmpty())
                {
                    val conflict = conflicts.first()

                    Toast.makeText(
                        requireContext(),
                        "Boisko zajęte: ${conflict.homeTeam} - ${conflict.awayTeam}",
                        Toast.LENGTH_LONG
                    ).show()

                    return@launch
                }
            }
            if (existingMatch == null)
            {
                database.matchDao().insertMatch(match)
                Toast.makeText(
                    requireContext(),
                    "Mecz dodany",
                    Toast.LENGTH_SHORT
                ).show()
            }
            else
            {
                database.matchDao().updateMatch(match)
                Toast.makeText(
                    requireContext(),
                    "Mecz zaktualizowany",
                    Toast.LENGTH_SHORT
                ).show()
            }
            if (existingMatch != null)
            {
                if (reservation == null && existingReservation != null)
                {
                    database.reservationDao().deleteReservation(existingReservation)
                }
                else if (reservation != null && existingReservation == null)
                {
                    database.reservationDao().insertReservation(reservation)
                }
                else if (reservation != null)
                {
                    database.reservationDao().updateReservation(reservation)
                }
            }
            parentFragmentManager.popBackStack()
        }
    }
    // ==================================================
    // INICJALIZACJA WIDOKU I DANYCH WEJŚCIOWYCH
    // ==================================================
    override fun onViewCreated(view: View, savedInstanceState: Bundle?)
    {
        super.onViewCreated(view, savedInstanceState)
        //obiekt reprezentujący bazę danych
        val database = DatabaseProvider.getDatabase(requireContext())
        //id turnieju
        val tournamentId = arguments?.getLong(ARG_TOURNAMENT_ID) ?: return
        //id meczi
        val matchId = arguments
            ?.takeIf { it.containsKey(ARG_MATCH_ID) }
            ?.getLong(ARG_MATCH_ID)

        //--------------------- KONTROLKI ----------------------
        val spinnerHome = view.findViewById<Spinner>(R.id.spinnerHomeTeam)
        val spinnerAway = view.findViewById<Spinner>(R.id.spinnerAwayTeam)
        val layoutAdvanced = view.findViewById<LinearLayout>(R.id.layoutMatchAdvanced)
            layoutAdvanced.visibility = if (matchId != null) View.VISIBLE else View.GONE
        val spinnerField = view.findViewById<Spinner>(R.id.spinnerMatchField)
        val editMatchDate = view.findViewById<EditText>(R.id.editMatchDate)
            val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
            editMatchDate.setOnClickListener {
                editMatchDate_OnClickListener(editMatchDate, dateFormatter )
            }
        val editMatchTime = view.findViewById<EditText>(R.id.editMatchTime)
            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
            editMatchTime.setOnClickListener {
                editMatchTime_OnClickListener(editMatchTime, timeFormatter )
            }
        val editHomeScore = view.findViewById<EditText>(R.id.editHomeScore)
        val editAwayScore = view.findViewById<EditText>(R.id.editAwayScore)
        val spinnerStatus = view.findViewById<Spinner>(R.id.spinnerMatchStatus)

        viewLifecycleOwner.lifecycleScope.launch {
            val existingMatch = matchId?.let { database.matchDao().getMatchById(it) }
            val existingReservation = matchId?.let { database.reservationDao().getReservationForMatch(it) }
            val canEnterScore = existingReservation != null

            editHomeScore.isEnabled = canEnterScore
            editAwayScore.isEnabled = canEnterScore

            val fields = database.fieldDao().getAllFields()
            val fieldNames = fields.map { it.name }

            val fieldAdapter = ArrayAdapter(requireContext(),
                                            android.R.layout.simple_spinner_item,
                                            fieldNames)
            fieldAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

            spinnerField.adapter = fieldAdapter
            if (existingReservation != null)
            {
                val fieldPosition = fields.indexOfFirst { it.id == existingReservation.fieldId }
                if (fieldPosition >= 0)
                {
                    spinnerField.setSelection(fieldPosition)
                }
                val dateTime = LocalDateTime.parse(existingReservation.startTime )
                editMatchDate.setText(dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy") ) )
                editMatchTime.setText(dateTime.format(DateTimeFormatter.ofPattern("HH:mm") ) )
            }
            val teams = database.teamsInTournamentDao().getTeamsForTournament(tournamentId)
            if (teams.size < 2)
            {
                Toast.makeText(
                    requireContext(),
                    "Turniej musi mieć przynajmniej dwie drużyny",
                    Toast.LENGTH_SHORT
                ).show()

                return@launch
            }
            var homeTeams = teams.toMutableList()
            val homeAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                homeTeams.map { it.name }
            )
            homeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

            var awayTeams = teams.toMutableList()
            val awayAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                awayTeams.map { it.name }
            )
            awayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

            val editDuration = view.findViewById<EditText>(R.id.editDuration)
            if (existingMatch != null)
            {
                editDuration.setText(existingMatch.durationMinutes.toString())

                editHomeScore.setText(existingMatch.homeScore?.toString() ?: "")
                editAwayScore.setText(existingMatch.awayScore?.toString() ?: "")
            }

            val statuses = MatchStatus.values()
            val statusNames = listOf(
                "ZAPLANOWANY",
                "ROZEGRANY",
                "ODWOŁANY"
            )

            val statusAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                statusNames
            )

            statusAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spinnerStatus.adapter = statusAdapter

            if (existingMatch != null)
            {
                val statusPosition = statuses.indexOf(existingMatch.status)
                if (statusPosition >= 0)
                {
                    spinnerStatus.setSelection(statusPosition)
                }
            }

            val scoreWatcher = object : TextWatcher
            {
                override fun beforeTextChanged(s: CharSequence?,
                                               start: Int,
                                               count: Int,
                                               after: Int)
                {
                    //nic nie rob
                }
                override fun onTextChanged(s: CharSequence?,
                                           start: Int,
                                           before: Int,
                                           count: Int )
                {
                    if (matchId == null) return
                    if (s.isNullOrEmpty()) return
                    if (existingReservation == null) return

                    val selectedStatus = MatchStatus.values()[
                        spinnerStatus.selectedItemPosition
                    ]

                    if (selectedStatus == MatchStatus.SCHEDULED)
                    {
                        val playedPosition = MatchStatus.values().indexOf(MatchStatus.PLAYED)
                        if (playedPosition >= 0)
                        {
                            spinnerStatus.setSelection(playedPosition)
                        }
                    }
                }

                override fun afterTextChanged(s: Editable?)
                {
                }
            }

            editHomeScore.addTextChangedListener(scoreWatcher)
            editAwayScore.addTextChangedListener(scoreWatcher)

            var isInitializing = true
            spinnerHome.adapter = homeAdapter
            spinnerAway.adapter = awayAdapter
            if (existingMatch != null)
            {
                val homePosition = homeTeams.indexOfFirst { it.id == existingMatch.homeTeamID }
                val awayPosition = awayTeams.indexOfFirst { it.id == existingMatch.awayTeamID }

                if (homePosition >= 0)
                {
                    spinnerHome.setSelection(homePosition)
                }

                if (awayPosition >= 0)
                {
                    spinnerAway.setSelection(awayPosition)
                }
            }
            spinnerHome.onItemSelectedListener = object : AdapterView.OnItemSelectedListener
            {
                override fun onItemSelected(parent: AdapterView<*>?,
                                            view: View?,
                                            position: Int,
                                            id: Long )
                {
                    if (isInitializing) return
                    val selectedAwayTeamId =
                        awayTeams.getOrNull(spinnerAway.selectedItemPosition)?.id

                    val selectedHomeTeam = homeTeams[position]

                    awayTeams.clear()
                    awayTeams.addAll(teams.filter { it.id != selectedHomeTeam.id })

                    awayAdapter.clear()
                    awayAdapter.addAll(awayTeams.map { it.name })

                    val newAwayPosition = awayTeams.indexOfFirst {
                        it.id == selectedAwayTeamId
                    }

                    spinnerAway.setSelection(
                        if (newAwayPosition >= 0) newAwayPosition else 0
                    )
                }

                override fun onNothingSelected(parent: AdapterView<*>?)
                {
                }
            }
            isInitializing = false
            val btnSave = view.findViewById<Button>(R.id.btnSaveMatch)

            btnSave.setOnClickListener {
                btnSave_onClickListener(editDuration,
                                        existingMatch,
                                        editMatchDate,
                                        dateFormatter,
                                        editMatchTime,
                                        timeFormatter,
                                        editHomeScore,
                                        editAwayScore,
                                        fields,
                                        spinnerField,
                                        spinnerHome,
                                        spinnerAway,
                                        spinnerStatus,
                                        homeTeams,
                                        awayTeams,
                                        tournamentId,
                                        database,
                                        existingReservation )
            }
            val isPlayed = existingMatch?.status == MatchStatus.PLAYED
            val isCancelled = existingMatch?.status == MatchStatus.CANCELLED

            spinnerHome.isEnabled = !isPlayed && !isCancelled
            spinnerAway.isEnabled = !isPlayed && !isCancelled

            editDuration.isEnabled = !isPlayed && !isCancelled

            spinnerField.isEnabled = !isPlayed && !isCancelled
            editMatchDate.isEnabled = !isPlayed && !isCancelled
            editMatchTime.isEnabled = !isPlayed && !isCancelled

            spinnerStatus.isEnabled = !isPlayed && !isCancelled

            editHomeScore.isEnabled = isPlayed || existingReservation != null
            editAwayScore.isEnabled = isPlayed || existingReservation != null

            btnSave.isEnabled = !isCancelled
        }
    }
}