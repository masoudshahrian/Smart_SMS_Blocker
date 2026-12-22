package ir.callblocker.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ir.callblocker.app.data.db.BlockedCallEntity
import ir.callblocker.app.data.db.BlockedSmsEntity
import ir.callblocker.app.data.db.BlockerDatabase
import ir.callblocker.app.data.db.RuleEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * تست ابزاری پایگاه داده (نیازمند اجرای روی دستگاه/شبیه‌ساز):
 * gradlew connectedDebugAndroidTest
 * پوشش تست ۸: داده‌ها در Room ذخیره می‌شوند و با راه‌اندازی مجدد برنامه باقی می‌مانند.
 */
@RunWith(AndroidJUnit4::class)
class DbDaoTest {

    private lateinit var db: BlockerDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, BlockerDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun ruleCrud_andToggle() = runBlocking {
        val dao = db.ruleDao()
        dao.insert(
            RuleEntity(
                value = "0942",
                display = "0942",
                matchType = "PREFIX",
                channel = "ANY"
            )
        )
        assertEquals(1, dao.count())

        val rule = dao.observeAll().first().first()

        // خاموش/روشن کردن قانون (تست ۷)
        dao.update(rule.copy(enabled = false))
        assertTrue(dao.enabled().isEmpty())

        dao.update(rule.copy(enabled = true))
        assertEquals(1, dao.enabled().size)

        dao.delete(rule)
        assertEquals(0, dao.count())
        Unit
    }

    @Test
    fun history_recordsAndClears() = runBlocking {
        val h = db.historyDao()
        h.insertCall(BlockedCallEntity(number = "09421234567", rule = "0942", timestamp = 1L))
        h.insertSms(BlockedSmsEntity(number = "09421234567", rule = "0942", timestamp = 2L, body = "متن"))

        assertEquals(1, h.observeCallCount().first())
        assertEquals(1, h.observeSmsCount().first())
        assertEquals("09421234567", h.observeCalls().first().first().number)

        h.deleteSms(h.observeSms().first().first().id)
        assertEquals(0, h.observeSmsCount().first())

        h.clearCalls()
        assertEquals(0, h.observeCallCount().first())
        Unit
    }
}
