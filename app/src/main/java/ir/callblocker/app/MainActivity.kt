package ir.callblocker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ir.callblocker.app.ui.BlockerTheme
import ir.callblocker.app.ui.CallHistoryScreen
import ir.callblocker.app.ui.DashboardScreen
import ir.callblocker.app.ui.RulesScreen
import ir.callblocker.app.ui.SettingsScreen
import ir.callblocker.app.ui.SmsHistoryScreen
import ir.callblocker.app.ui.WizardScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // رابط کاربری کاملاً راست‌به‌چپ (فارسی)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                BlockerTheme {
                    AppRoot()
                }
            }
        }
    }
}

@Composable
fun AppRoot() {
    val app = LocalContext.current.applicationContext as BlockerApp
    val wizardDone by app.settings.wizardDone.collectAsStateWithLifecycle(initialValue = null)

    // صبر برای خواندن تنظیمات DataStore
    if (wizardDone == null) return

    val nav = rememberNavController()
    NavHost(
        navController = nav,
        startDestination = if (wizardDone == true) "dashboard" else "wizard"
    ) {
        composable("dashboard") { DashboardScreen(nav) }
        composable("blacklist") { RulesScreen(nav, white = false) }
        composable("whitelist") { RulesScreen(nav, white = true) }
        composable("callHistory") { CallHistoryScreen(nav) }
        composable("smsHistory") { SmsHistoryScreen(nav) }
        composable("settings") { SettingsScreen(nav) }
        composable("wizard") { WizardScreen(nav) }
    }
}
