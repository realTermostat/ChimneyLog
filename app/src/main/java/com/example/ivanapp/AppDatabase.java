package com.example.ivanapp;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {User.class, CleaningRecord.class}, version = 6, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    public abstract UserDao userDao();
    public abstract CleaningRecordDao cleaningRecordDao();

    static final Migration MIGRATION_5_6 = new Migration(5,6)
    {
        @Override
        public void migrate(SupportSQLiteDatabase database)
        {
            database.execSQL("CREATE TABLE CleaningRecord_new (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "userId INTEGER NOT NULL, " +
                    "dimnjak INTEGER NOT NULL, " +
                    "dimnjak_centralni INTEGER NOT NULL, " +
                    "dimnjak_plinski INTEGER NOT NULL, " +
                    "dimnjak_plinski_centralni INTEGER NOT NULL, " +
                    "pec_centralna INTEGER NOT NULL, " +
                    "stednjak INTEGER NOT NULL, " +
                    "odbija_kontrolu INTEGER NOT NULL, " +  // ← novi stupac
                    "FOREIGN KEY(userId) REFERENCES User(id) ON DELETE CASCADE)");

            // 2. Kopiramo stare podatke (kontrola_lozista → odbija_kontrolu)
            database.execSQL("INSERT INTO CleaningRecord_new (" +
                    "id, userId, dimnjak, dimnjak_centralni, dimnjak_plinski, " +
                    "dimnjak_plinski_centralni, pec_centralna, stednjak, odbija_kontrolu) " +
                    "SELECT id, userId, dimnjak, dimnjak_centralni, dimnjak_plinski, " +
                    "dimnjak_plinski_centralni, pec_centralna, stednjak, kontrola_lozista " +
                    "FROM CleaningRecord");

            // 3. Brišemo staru tablicu
            database.execSQL("DROP TABLE CleaningRecord");

            // 4. Preimenujemo novu u staro ime
            database.execSQL("ALTER TABLE CleaningRecord_new RENAME TO CleaningRecord");
        }
    };
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "ivanapp_database"
                    ).fallbackToDestructiveMigration(true).build();
                }
            }
        }
        return INSTANCE;
    }

    public static void closeInstance() {
        if (INSTANCE != null) {
            INSTANCE.close();
            INSTANCE = null;
        }
    }
}
