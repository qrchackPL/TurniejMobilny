
package pl.turniejmobilny.app.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_2_3 = object : Migration(2, 3)
{
    override fun migrate(db: SupportSQLiteDatabase)
    {
        db.execSQL("""
            CREATE TABLE teamsInTournament_new (
                tournamentId INTEGER NOT NULL,
                teamId INTEGER NOT NULL,
                PRIMARY KEY (tournamentId, teamId),
                FOREIGN KEY (tournamentId)
                    REFERENCES tournaments(id)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY (teamId)
                    REFERENCES teams(id)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """)

        db.execSQL("""
            INSERT INTO teamsInTournament_new (tournamentId, teamId)
            SELECT tournamentId, teamId
            FROM teamsInTournament
        """)

        db.execSQL("DROP TABLE teamsInTournament")

        db.execSQL("""
            ALTER TABLE teamsInTournament_new
            RENAME TO teamsInTournament
        """)

        db.execSQL("""
            CREATE INDEX index_teamsInTournament_teamId
            ON teamsInTournament(teamId)
        """)
    }
}
