package ir.callblocker.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

object SettingsKeys {
    val BLOCK_UNKNOWN = booleanPreferencesKey("block_unknown_calls")
    val SILENCE_ONLY = booleanPreferencesKey("silence_only")
    val STORE_SMS_BODY = booleanPreferencesKey("store_sms_body")
    val ALLOW_CONTACTS = booleanPreferencesKey("allow_contacts")
    val WIZARD_DONE = booleanPreferencesKey("wizard_done")
}

/** تنظیمات برنامه با DataStore Preferences */
class Settings(private val context: Context) {

    val blockUnknown: Flow<Boolean> =
        context.dataStore.data.map { it[SettingsKeys.BLOCK_UNKNOWN] ?: false }
    val silenceOnly: Flow<Boolean> =
        context.dataStore.data.map { it[SettingsKeys.SILENCE_ONLY] ?: false }
    val storeSmsBody: Flow<Boolean> =
        context.dataStore.data.map { it[SettingsKeys.STORE_SMS_BODY] ?: true }
    val allowContacts: Flow<Boolean> =
        context.dataStore.data.map { it[SettingsKeys.ALLOW_CONTACTS] ?: true }
    val wizardDone: Flow<Boolean> =
        context.dataStore.data.map { it[SettingsKeys.WIZARD_DONE] ?: false }

    /** خواندن لحظه‌ای برای سرویس‌های سیستمی */
    suspend fun blockUnknownOnce(): Boolean = blockUnknown.first()
    suspend fun silenceOnlyOnce(): Boolean = silenceOnly.first()
    suspend fun storeSmsBodyOnce(): Boolean = storeSmsBody.first()
    suspend fun allowContactsOnce(): Boolean = allowContacts.first()
    suspend fun wizardDoneOnce(): Boolean = wizardDone.first()

    suspend fun setBlockUnknown(v: Boolean) {
        context.dataStore.edit { it[SettingsKeys.BLOCK_UNKNOWN] = v }
    }

    suspend fun setSilenceOnly(v: Boolean) {
        context.dataStore.edit { it[SettingsKeys.SILENCE_ONLY] = v }
    }

    suspend fun setStoreSmsBody(v: Boolean) {
        context.dataStore.edit { it[SettingsKeys.STORE_SMS_BODY] = v }
    }

    suspend fun setAllowContacts(v: Boolean) {
        context.dataStore.edit { it[SettingsKeys.ALLOW_CONTACTS] = v }
    }

    suspend fun setWizardDone(v: Boolean) {
        context.dataStore.edit { it[SettingsKeys.WIZARD_DONE] = v }
    }
}
