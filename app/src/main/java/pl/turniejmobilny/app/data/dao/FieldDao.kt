package pl.turniejmobilny.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import pl.turniejmobilny.app.data.entity.Field

@Dao
interface FieldDao
{
    @Insert
    suspend fun insertField(field: Field): Long

    @Query("SELECT * FROM fields")
    suspend fun getAllFields(): List<Field>

    @Query("SELECT * FROM fields WHERE id = :id")
    suspend fun getFieldById(id: Long): Field?

    @Update
    suspend fun updateField(field: Field)

    @Delete
    suspend fun deleteField(field: Field)
}