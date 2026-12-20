package pl.turniejmobilny.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import pl.turniejmobilny.app.data.entity.Reservation

data class FieldConflict(
    val matchId: Long,
    val homeTeam: String,
    val awayTeam: String,
    val startTime: String,
    val endTime: String
)
@Dao
interface ReservationDao
{
    @Insert
    suspend fun insertReservation(reservation: Reservation)

    @Query("SELECT * FROM reservations")
    suspend fun getAllReservations(): List<Reservation>

    @Query("SELECT * FROM reservations WHERE matchId = :matchId")
    suspend fun getReservationForMatch(matchId: Long): Reservation?

    @Update
    suspend fun updateReservation(reservation: Reservation)

    @Delete
    suspend fun deleteReservation(reservation: Reservation)

    @Query("""
    SELECT   M.id AS matchId,
             H.name AS homeTeam,
             A.name AS awayTeam,
             R.startTime AS startTime,
             datetime(R.startTime, '+' || M.durationMinutes || ' minutes') AS endTime
    FROM     reservations R
    JOIN     matches      M ON M.id = R.matchId
    JOIN     teams        H ON M.homeTeamID = H.id
    JOIN     teams        A ON M.awayTeamID = A.id
    WHERE    R.fieldId = :fieldId
         AND R.matchId != :excludedMatchId
         AND datetime(R.startTime) < datetime(:startTime, '+' || :durationMinutes || ' minutes')
         AND datetime(R.startTime, '+' || M.durationMinutes || ' minutes') > datetime(:startTime)
""")
    suspend fun findFieldConflicts(
        fieldId: Long,
        startTime: String,
        durationMinutes: Int,
        excludedMatchId: Long
    ): List<FieldConflict>
}