package pl.turniejmobilny.app.data
import android.content.Context
import androidx.room.Room

object DatabaseProvider
{
    private var INSTANCE: AppDatabase? = null

    @Synchronized
    fun getDatabase(context: Context): AppDatabase
    {
        if (INSTANCE == null)
        {
            INSTANCE = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "turniej_mobilny.db"
            )
                .addMigrations(MIGRATION_2_3)
                .build()
        }

        return INSTANCE!!
    }
}