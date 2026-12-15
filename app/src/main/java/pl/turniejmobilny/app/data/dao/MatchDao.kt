package pl.turniejmobilny.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import pl.turniejmobilny.app.data.entity.Match

@Dao
interface MatchDao
{
    @Insert
    suspend fun insertMatch(match: Match): Long

    @Query("SELECT * FROM matches")
    suspend fun getAllMatches(): List<Match>

    @Query("SELECT * FROM matches WHERE id = :id")
    suspend fun getMatchById(id: Long): Match?

    @Update
    suspend fun updateMatch(match: Match)

    @Delete
    suspend fun deleteMatch(match: Match)
}