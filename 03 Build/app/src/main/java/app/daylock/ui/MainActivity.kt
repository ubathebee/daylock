package app.daylock.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import app.daylock.data.Daylock
import app.daylock.ui.screens.AppsScreen
import app.daylock.ui.screens.LimitScreen
import app.daylock.ui.screens.SetupScreen
import app.daylock.ui.screens.SetupState
import app.daylock.ui.screens.TodayScreen
import app.daylock.ui.theme.DL
import app.daylock.ui.theme.DaylockTheme

class MainActivity : ComponentActivity() {

    /** Goes up every time the app comes back to the front, so permission checks refresh. */
    private val resumeTick = mutableIntStateOf(0)

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { resumeTick.intValue++ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DaylockTheme {
                DaylockRoot(
                    tick = resumeTick.intValue,
                    requestNotifications = {
                        if (Build.VERSION.SDK_INT >= 33) {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumeTick.intValue++
    }
}

@Composable
private fun DaylockRoot(tick: Int, requestNotifications: () -> Unit) {
    val context = LocalContext.current
    val daylock = remember { Daylock.get(context) }
    var localTick by remember { mutableIntStateOf(0) }
    val setup = remember(tick, localTick) { SetupState.read(context, daylock.rules) }

    Box(Modifier.fillMaxSize().background(DL.Bg).systemBarsPadding()) {
        if (!setup.complete) {
            SetupScreen(
                state = setup,
                onBatteryDone = {
                    daylock.rules.batteryStepDone = true
                    localTick++
                },
                requestNotifications = requestNotifications,
            )
        } else {
            var tab by rememberSaveable { mutableStateOf(Tab.Today) }
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) {
                    when (tab) {
                        Tab.Today -> TodayScreen(daylock, tick)
                        Tab.Apps -> AppsScreen(daylock)
                        Tab.Limit -> LimitScreen(daylock)
                    }
                }
                BottomBar(tab) { tab = it }
            }
        }
    }
}
