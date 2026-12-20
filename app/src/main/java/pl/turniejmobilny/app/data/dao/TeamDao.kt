package pl.turniejmobilny.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import pl.turniejmobilny.app.data.entity.Team

@Dao
interface TeamDao
{
    @Insert
    suspend fun insertTeam(team: Team): Long

    @Query("SELECT * FROM teams")
    suspend fun getAllTeams(): List<Team>

    @Query("SELECT * FROM teams WHERE sport = :sport")
    suspend fun getTeamsBySport(sport: String): List<Team>

    @Query("SELECT * FROM teams WHERE id = :id")
    suspend fun getTeamById(id: Long): Team?

    @Update
    suspend fun updateTeam(team: Team)

    @Delete
    suspend fun deleteTeam(team: Team)
}