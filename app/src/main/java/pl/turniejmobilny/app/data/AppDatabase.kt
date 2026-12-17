package pl.turniejmobilny.app.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import pl.turniejmobilny.app.data.entity.*
import pl.turniejmobilny.app.data.dao.*
@Database(
    entities = [
        Field::class,
        Match::class,
        Reservation::class,
        Team::class,
        TeamsInTournament::class,
        Tournament::class
    ],
    version = 3,
)
@TypeConverters(Converters::class)

abstract class AppDatabase : RoomDatabase()
{
    abstract fun tournamentDao(): TournamentDao
    abstract fun teamDao(): TeamDao
    abstract fun teamsInTournamentDao(): TeamsInTournamentDao
    abstract fun fieldDao(): FieldDao
    abstract fun matchDao(): MatchDao
    abstract fun reservationDao(): ReservationDao
}

