package pl.turniejmobilny.app.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Transaction

import pl.turniejmobilny.app.data.entity.Tournament
import pl.turniejmobilny.app.data.entity.TournamentWithTeams

@Dao
interface TournamentDao
{
    @Query("SELECT * FROM tournaments")
    suspend fun getAllTournaments(): List<Tournament>
    @Query("SELECT * FROM tournaments WHERE id = :id")
    suspend fun getTournamentById(id: Long): Tournament?

    @Transaction @Query("SELECT * FROM tournaments")
    suspend fun getTournamentsWithTeams(): List<TournamentWithTeams>

    @Transaction @Query("SELECT * FROM tournaments WHERE id = :id")
    suspend fun getTournamentWithTeamsByID(id: Long): TournamentWithTeams?

    @Insert
    suspend fun insertTournament(tournament: Tournament): Long

    @Update
    suspend fun updateTournament(tournament: Tournament)

    @Delete
    suspend fun deleteTournament(tournament: Tournament)
}