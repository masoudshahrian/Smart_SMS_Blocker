package ir.callblocker.app

import android.app.Application
import android.content.Context
import androidx.room.Room
import ir.callblocker.app.core.Channel
import ir.callblocker.app.core.MatchType
import ir.callblocker.app.data.BlockerRepo
import ir.callblocker.app.data.db.BlockerDatabase
import ir.callblocker.app.data.db.RuleEntity
import ir.callblocker.app.data.prefs.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BlockerApp : Application() {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var db: BlockerDatabase
        private set

    lateinit var settings: Settings
        private set

    val repo: BlockerRepo by lazy { BlockerRepo(db, settings, this) }

    override fun onCreate() {
        super.onCreate()
        db = Room.databaseBuilder(this, BlockerDatabase::class.java, "smart_blocker.db").build()
        settings = Settings(this)
        seedDefaults()
    }

    /** قانون پیش‌فرض مطابق درخواست: پیش‌شماره 0942 برای تماس و پیامک (قابل تغییر/حذف) */
    private fun seedDefaults() {
        appScope.launch {
            if (db.ruleDao().count() == 0) {
                db.ruleDao().insert(
                    RuleEntity(
                        value = "0942",
                        display = "0942",
                        matchType = MatchType.PREFIX.name,
                        channel = Channel.ANY.name
                    )
                )
            }
        }
    }

    companion object {
        fun get(context: Context): BlockerApp = context.applicationContext as BlockerApp
    }
}
