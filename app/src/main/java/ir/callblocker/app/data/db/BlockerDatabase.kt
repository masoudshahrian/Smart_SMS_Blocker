package ir.callblocker.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        RuleEntity::class,
        WhitelistEntity::class,
        BlockedCallEntity::class,
        BlockedSmsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BlockerDatabase : RoomDatabase() {
    abstract fun ruleDao(): RuleDao
    abstract fun whitelistDao(): WhitelistDao
    abstract fun historyDao(): HistoryDao
}
