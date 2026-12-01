package app.daylock.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import app.daylock.ui.screens.LockFlow
import app.daylock.ui.theme.DaylockTheme

/** Full-screen lock shown on top of a watched app once today's time is gone. */
class LockActivity : ComponentActivity() {

    private val pkg = mutableStateOf<String?>(null)

    /** Goes up each time the screen is left, which restarts the unlock wait. */
    private val visit = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pkg.value = intent.getStringExtra(EXTRA_PKG)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = goHome()
        })
        setContent {
            DaylockTheme {
                LockFlow(
                    pkg = pkg.value,
                    visit = visit.intValue,
                    onHome = ::goHome,
                    onUnlocked = ::finish,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        pkg.value = intent.getStringExtra(EXTRA_PKG)
    }

    override fun onStop() {
        super.onStop()
        visit.intValue++
    }

    private fun goHome() {
        startActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        finish()
    }

    companion object {
        private const val EXTRA_PKG = "pkg"

        fun show(context: Context, pkg: String) {
            context.startActivity(
                Intent(context, LockActivity::class.java)
                    .putExtra(EXTRA_PKG, pkg)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
        }
    }
}
