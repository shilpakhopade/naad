package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AbgmvLevelEntity::class,
        CurriculumItemEntity::class,
        StudentProfileEntity::class,
        RiyaazRoutineEntity::class,
        RiyaazLogEntity::class,
        HomeworkEntity::class,
        AssessmentEntity::class,
        QuizAttemptEntity::class,
        AudioRecordingEntity::class,
        RoleDraftEntity::class,
        PublicSubmissionEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class NaadDatabase : RoomDatabase() {
    abstract fun naadDao(): NaadDao

    companion object {
        @Volatile
        private var INSTANCE: NaadDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE curriculum_items ADD COLUMN contentSource TEXT NOT NULL DEFAULT 'SEED'")
                db.execSQL("ALTER TABLE curriculum_items ADD COLUMN contentVersion INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE curriculum_items ADD COLUMN contentStatus TEXT NOT NULL DEFAULT 'ACTIVE'")
                db.execSQL("ALTER TABLE curriculum_items ADD COLUMN updatedAtMs INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE riyaaz_routines ADD COLUMN guideAudioPath TEXT")
                db.execSQL("ALTER TABLE riyaaz_routines ADD COLUMN guideAudioTitle TEXT")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE audio_recordings ADD COLUMN compositionType TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE audio_recordings ADD COLUMN visibility TEXT NOT NULL DEFAULT 'PRIVATE'")
                db.execSQL("ALTER TABLE audio_recordings ADD COLUMN ownerRole TEXT NOT NULL DEFAULT 'STUDENT'")
                db.execSQL("ALTER TABLE audio_recordings ADD COLUMN ownerId TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE curriculum_items ADD COLUMN compositionsJson TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE curriculum_items ADD COLUMN translationsJson TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE curriculum_items ADD COLUMN photoUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE student_profiles ADD COLUMN email TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE student_profiles ADD COLUMN teacherEmail TEXT NOT NULL DEFAULT 'naadaguru@gmail.com'")
                db.execSQL("ALTER TABLE audio_recordings ADD COLUMN photoUri TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE student_profiles ADD COLUMN driveFolderId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE student_profiles ADD COLUMN driveFolderName TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): NaadDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NaadDatabase::class.java,
                    "naad_gurukul.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
