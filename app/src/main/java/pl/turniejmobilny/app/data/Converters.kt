package pl.turniejmobilny.app.data

import androidx.room.TypeConverter
import pl.turniejmobilny.app.data.entity.MatchStatus

class Converters
{
    @TypeConverter
    fun fromMatchStatus(status: MatchStatus): String
    {
        return status.name
    }

    @TypeConverter
    fun toMatchStatus(status: String): MatchStatus
    {
        return MatchStatus.valueOf(status)
    }
}