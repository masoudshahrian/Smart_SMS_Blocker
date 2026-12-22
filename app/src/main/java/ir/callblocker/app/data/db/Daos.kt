package ir.callblocker.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RuleDao {
    @Query("SELECT * FROM rules ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<RuleEntity>>

    @Query("SELECT * FROM rules WHERE enabled = 1")
    suspend fun enabled(): List<RuleEntity>

    @Query("SELECT * FROM rules WHERE (value LIKE '%' || :q || '%' OR display LIKE '%' || :q || '%') ORDER BY createdAt DESC")
    fun search(q: String): Flow<List<RuleEntity>>

    @Query("SELECT COUNT(*) FROM rules")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM rules WHERE value = :v AND matchType = :t AND channel = :c")
    suspend fun countExact(v: String, t: String, c: String): Int

    @Insert
    suspend fun insert(rule: RuleEntity): Long

    @Update
    suspend fun update(rule: RuleEntity)

    @Delete
    suspend fun delete(rule: RuleEntity)
}

@Dao
interface WhitelistDao {
    @Query("SELECT * FROM whitelist ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<WhitelistEntity>>

    @Query("SELECT * FROM whitelist WHERE enabled = 1")
    suspend fun enabled(): List<WhitelistEntity>

    @Query("SELECT * FROM whitelist WHERE (value LIKE '%' || :q || '%' OR display LIKE '%' || :q || '%') ORDER BY createdAt DESC")
    fun search(q: String): Flow<List<WhitelistEntity>>

    @Query("SELECT COUNT(*) FROM whitelist WHERE value = :v AND matchType = :t AND channel = :c")
    suspend fun countExact(v: String, t: String, c: String): Int

    @Insert
    suspend fun insert(entry: WhitelistEntity): Long

    @Update
    suspend fun update(entry: WhitelistEntity)

    @Delete
    suspend fun delete(entry: WhitelistEntity)
}

@Dao
interface HistoryDao {
    @Insert
    suspend fun insertCall(call: BlockedCallEntity): Long

    @Insert
    suspend fun insertSms(sms: BlockedSmsEntity): Long

    @Query("SELECT * FROM blocked_calls ORDER BY timestamp DESC LIMIT 500")
    fun observeCalls(): Flow<List<BlockedCallEntity>>

    @Query("SELECT * FROM blocked_sms ORDER BY timestamp DESC LIMIT 500")
    fun observeSms(): Flow<List<BlockedSmsEntity>>

    @Query("SELECT * FROM blocked_calls WHERE number LIKE '%' || :q || '%' ORDER BY timestamp DESC LIMIT 500")
    fun searchCalls(q: String): Flow<List<BlockedCallEntity>>

    @Query("SELECT * FROM blocked_sms WHERE (number LIKE '%' || :q || '%' OR body LIKE '%' || :q || '%') ORDER BY timestamp DESC LIMIT 500")
    fun searchSms(q: String): Flow<List<BlockedSmsEntity>>

    @Query("SELECT COUNT(*) FROM blocked_calls")
    fun observeCallCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM blocked_sms")
    fun observeSmsCount(): Flow<Int>

    @Query("DELETE FROM blocked_calls WHERE id = :id")
    suspend fun deleteCall(id: Long)

    @Query("DELETE FROM blocked_sms WHERE id = :id")
    suspend fun deleteSms(id: Long)

    @Query("DELETE FROM blocked_calls")
    suspend fun clearCalls()

    @Query("DELETE FROM blocked_sms")
    suspend fun clearSms()
}
