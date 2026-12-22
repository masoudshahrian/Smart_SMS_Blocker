package ir.callblocker.app.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import ir.callblocker.app.core.Channel
import ir.callblocker.app.core.FilterEngine
import ir.callblocker.app.core.MatchType
import ir.callblocker.app.core.Matching
import ir.callblocker.app.core.RuleFile
import ir.callblocker.app.core.RuleSpec
import ir.callblocker.app.core.Verdict
import ir.callblocker.app.data.db.BlockedCallEntity
import ir.callblocker.app.data.db.BlockedSmsEntity
import ir.callblocker.app.data.db.BlockerDatabase
import ir.callblocker.app.data.db.RuleEntity
import ir.callblocker.app.data.db.WhitelistEntity
import ir.callblocker.app.data.prefs.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/** مخزن مرکز: دسترسی به Room و DataStore و منطق تصمیم */
class BlockerRepo(
    private val db: BlockerDatabase,
    val settings: Settings,
    private val context: Context
) {

    // ---------- جریان‌های قابل مشاهده برای UI ----------

    val rules: Flow<List<RuleEntity>> = db.ruleDao().observeAll()
    val whitelist: Flow<List<WhitelistEntity>> = db.whitelistDao().observeAll()
    val blockedCalls: Flow<List<BlockedCallEntity>> = db.historyDao().observeCalls()
    val blockedSms: Flow<List<BlockedSmsEntity>> = db.historyDao().observeSms()
    val callCount: Flow<Int> = db.historyDao().observeCallCount()
    val smsCount: Flow<Int> = db.historyDao().observeSmsCount()

    fun searchRules(q: String): Flow<List<RuleEntity>> =
        if (q.isBlank()) rules else db.ruleDao().search(q.trim())

    fun searchWhitelist(q: String): Flow<List<WhitelistEntity>> =
        if (q.isBlank()) whitelist else db.whitelistDao().search(q.trim())

    fun searchCalls(q: String): Flow<List<BlockedCallEntity>> =
        if (q.isBlank()) blockedCalls else db.historyDao().searchCalls(q.trim())

    fun searchSms(q: String): Flow<List<BlockedSmsEntity>> =
        if (q.isBlank()) blockedSms else db.historyDao().searchSms(q.trim())

    // ---------- لیست سیاه ----------

    suspend fun addRule(display: String, type: MatchType, channel: Channel): Boolean =
        withContext(Dispatchers.IO) {
            if (!Matching.validEntry(display)) return@withContext false
            val norm = Matching.normalize(display)
            if (db.ruleDao().countExact(norm, type.name, channel.name) > 0) return@withContext false
            db.ruleDao().insert(
                RuleEntity(
                    value = norm,
                    display = display.trim(),
                    matchType = type.name,
                    channel = channel.name
                )
            )
            true
        }

    suspend fun updateRule(entity: RuleEntity) = withContext(Dispatchers.IO) {
        if (Matching.validEntry(entity.display)) {
            db.ruleDao().update(
                entity.copy(value = Matching.normalize(entity.display))
            )
        }
    }

    suspend fun deleteRule(entity: RuleEntity) = withContext(Dispatchers.IO) {
        db.ruleDao().delete(entity)
    }

    suspend fun setRuleEnabled(entity: RuleEntity, enabled: Boolean) = withContext(Dispatchers.IO) {
        db.ruleDao().update(entity.copy(enabled = enabled))
    }

    suspend fun importRules(specs: List<RuleSpec>): Int = withContext(Dispatchers.IO) {
        var n = 0
        for (s in specs) {
            if (db.ruleDao().countExact(s.value, s.type.name, s.channel.name) == 0) {
                db.ruleDao().insert(
                    RuleEntity(
                        value = s.value,
                        display = s.value,
                        matchType = s.type.name,
                        channel = s.channel.name,
                        enabled = s.enabled
                    )
                )
                n++
            }
        }
        n
    }

    suspend fun exportRules(): List<RuleSpec> = withContext(Dispatchers.IO) {
        db.ruleDao().observeAll().first().map {
            RuleSpec(it.value, MatchType.valueOf(it.matchType), Channel.valueOf(it.channel), it.enabled)
        }
    }

    // ---------- لیست سفید ----------

    suspend fun addWhitelist(display: String, type: MatchType, channel: Channel = Channel.ANY): Boolean =
        withContext(Dispatchers.IO) {
            if (!Matching.validEntry(display)) return@withContext false
            val norm = Matching.normalize(display)
            if (db.whitelistDao().countExact(norm, type.name, channel.name) > 0) return@withContext false
            db.whitelistDao().insert(
                WhitelistEntity(
                    value = norm,
                    display = display.trim(),
                    matchType = type.name,
                    channel = channel.name
                )
            )
            true
        }

    suspend fun updateWhitelist(entity: WhitelistEntity) = withContext(Dispatchers.IO) {
        if (Matching.validEntry(entity.display)) {
            db.whitelistDao().update(entity.copy(value = Matching.normalize(entity.display)))
        }
    }

    suspend fun deleteWhitelist(entity: WhitelistEntity) = withContext(Dispatchers.IO) {
        db.whitelistDao().delete(entity)
    }

    suspend fun setWhitelistEnabled(entity: WhitelistEntity, enabled: Boolean) = withContext(Dispatchers.IO) {
        db.whitelistDao().update(entity.copy(enabled = enabled))
    }

    suspend fun importWhitelist(specs: List<RuleSpec>): Int = withContext(Dispatchers.IO) {
        var n = 0
        for (s in specs) {
            if (db.whitelistDao().countExact(s.value, s.type.name, s.channel.name) == 0) {
                db.whitelistDao().insert(
                    WhitelistEntity(
                        value = s.value,
                        display = s.value,
                        matchType = s.type.name,
                        channel = s.channel.name,
                        enabled = s.enabled
                    )
                )
                n++
            }
        }
        n
    }

    suspend fun exportWhitelist(): List<RuleSpec> = withContext(Dispatchers.IO) {
        db.whitelistDao().observeAll().first().map {
            RuleSpec(it.value, MatchType.valueOf(it.matchType), Channel.valueOf(it.channel), it.enabled)
        }
    }

    // ---------- تصمیم‌گیری ----------

    /**
     * تصمیم نهایی برای یک شماره در یک کانال.
     * ترتیب: مخاطبین (فقط تماس، در صورت فعال بودن گزینه و مجوز) ← لیست سفید ← قوانین بلاک.
     */
    suspend fun decide(rawNumber: String?, channel: Channel): Verdict = withContext(Dispatchers.IO) {
        val rules = db.ruleDao().enabled().map {
            RuleSpec(it.value, MatchType.valueOf(it.matchType), Channel.valueOf(it.channel), true)
        }
        val wl = db.whitelistDao().enabled().map {
            RuleSpec(it.value, MatchType.valueOf(it.matchType), Channel.valueOf(it.channel), true)
        }
        val blockUnknown = channel == Channel.CALL && settings.blockUnknownOnce()

        if (channel == Channel.CALL && !rawNumber.isNullOrBlank() &&
            settings.allowContactsOnce() && hasContact(rawNumber)
        ) {
            return@withContext Verdict(false, whitelisted = true)
        }

        FilterEngine.evaluate(rawNumber, channel, rules, wl, blockUnknown)
    }

    // ---------- تاریخچه ----------

    suspend fun recordBlockedCall(number: String, rule: String) = withContext(Dispatchers.IO) {
        db.historyDao().insertCall(
            BlockedCallEntity(number = number, rule = rule, timestamp = System.currentTimeMillis())
        )
    }

    suspend fun recordBlockedSms(number: String, rule: String, body: String?) =
        withContext(Dispatchers.IO) {
            db.historyDao().insertSms(
                BlockedSmsEntity(
                    number = number,
                    rule = rule,
                    timestamp = System.currentTimeMillis(),
                    body = body
                )
            )
        }

    suspend fun deleteBlockedCall(id: Long) = withContext(Dispatchers.IO) { db.historyDao().deleteCall(id) }
    suspend fun deleteBlockedSms(id: Long) = withContext(Dispatchers.IO) { db.historyDao().deleteSms(id) }
    suspend fun clearBlockedCalls() = withContext(Dispatchers.IO) { db.historyDao().clearCalls() }
    suspend fun clearBlockedSms() = withContext(Dispatchers.IO) { db.historyDao().clearSms() }

    // ---------- فایل وارد/صادر ----------

    fun parseRuleText(text: String, defaultType: MatchType, defaultChannel: Channel): List<RuleSpec> =
        RuleFile.parse(text, defaultType, defaultChannel)

    fun serializeRules(specs: List<RuleSpec>): String = RuleFile.serialize(specs)

    // ---------- مخاطبین ----------

    private suspend fun hasContact(number: String): Boolean =
        withContext(Dispatchers.IO) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                return@withContext false
            }
            val candidates = LinkedHashSet<String>()
            candidates.add(number.trim())
            candidates.add(Matching.normalize(number))
            for (cand in candidates) {
                if (cand.isBlank()) continue
                var cursor: Cursor? = null
                try {
                    val uri = Uri.withAppendedPath(
                        ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                        Uri.encode(cand)
                    )
                    cursor = context.contentResolver.query(
                        uri,
                        arrayOf(ContactsContract.PhoneLookup._ID),
                        null, null, null
                    )
                    if (cursor != null && cursor.moveToFirst()) return@withContext true
                } catch (e: Exception) {
                    // ادامه با کاندیدای بعدی
                } finally {
                    cursor?.close()
                }
            }
            false
        }
}
