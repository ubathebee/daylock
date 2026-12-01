package app.daylock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.daylock.data.DayStatus
import app.daylock.data.Daylock
import app.daylock.data.InstalledApps
import app.daylock.data.Rules
import app.daylock.ui.CreamButton
import app.daylock.ui.ProgressRing
import app.daylock.ui.minutesOf
import app.daylock.ui.theme.DL
import app.daylock.ui.theme.HeadingFont
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun LockFlow(pkg: String?, visit: Int, onHome: () -> Unit, onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val daylock = remember { Daylock.get(context) }
    var showUnlock by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<DayStatus?>(null) }

    // Leaving the screen sends you back to the lock, so the unlock wait starts again.
    LaunchedEffect(visit) {
        showUnlock = false
        while (true) {
            status = withContext(Dispatchers.IO) { daylock.status() }
            delay(30_000)
        }
    }
    // If time is available again (new day, or a lower limit was undone tomorrow), get out of the way.
    LaunchedEffect(status) {
        if (status?.locked == false) onUnlocked()
    }

    val s = status ?: return
    Box(Modifier.fillMaxSize().background(DL.BgLock).systemBarsPadding()) {
        if (showUnlock) {
            UnlockScreen(
                onBack = { showUnlock = false },
                onUnlock = {
                    if (daylock.useUnlock()) onUnlocked() else showUnlock = false
                },
            )
        } else {
            LockedScreen(
                status = s,
                appLabel = remember(pkg) { pkg?.let { InstalledApps.label(context, it) } ?: "This app" },
                labelOf = { InstalledApps.label(context, it) },
                onHome = onHome,
                onEmergency = { showUnlock = true },
            )
        }
    }
}

@Composable
private fun LockedScreen(
    status: DayStatus,
    appLabel: String,
    labelOf: (String) -> String,
    onHome: () -> Unit,
    onEmergency: () -> Unit,
) {
    val leftToMidnight = (status.nextMidnight - status.now).coerceAtLeast(0L)
    val hours = leftToMidnight / 3_600_000L
    val minutes = (leftToMidnight / 60_000L) % 60
    val summary = status.perApp.entries
        .sortedByDescending { it.value }
        .joinToString(" · ") { "${labelOf(it.key)} ${minutesOf(it.value)}" }

    Column(
        Modifier.fillMaxSize().padding(start = 24.dp, end = 24.dp, top = 80.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        Box(
            Modifier.size(88.dp).border(1.dp, DL.Border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = DL.Cream, modifier = Modifier.size(36.dp))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "$appLabel is locked for today",
                fontFamily = HeadingFont, fontWeight = FontWeight.SemiBold, fontSize = 28.sp,
                lineHeight = 34.sp, color = DL.Text, textAlign = TextAlign.Center,
            )
            Text(
                "You've used all ${status.budgetMinutes} ${if (status.budgetMinutes == 1) "minute" else "minutes"} across your watched apps.",
                fontSize = 15.sp, color = DL.Muted, textAlign = TextAlign.Center,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "%d:%02d".format(hours, minutes),
                fontFamily = HeadingFont, fontWeight = FontWeight.SemiBold, fontSize = 52.sp, color = DL.Text,
            )
            Text("hours until midnight", fontSize = 14.sp, color = DL.Muted)
        }
        if (summary.isNotEmpty()) {
            Text("Today: $summary min", fontSize = 13.sp, color = DL.Muted, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CreamButton("Back to home screen", onHome)
            if (status.unlockAvailable) {
                Text(
                    "Emergency unlock · 1 left today",
                    fontSize = 14.sp, color = DL.Muted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = onEmergency)
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                )
            } else {
                Text("Emergency unlock used today", fontSize = 14.sp, color = DL.Disabled, modifier = Modifier.padding(12.dp))
            }
        }
    }
}

@Composable
private fun UnlockScreen(onBack: () -> Unit, onUnlock: () -> Unit) {
    var remaining by remember { mutableIntStateOf(Rules.UNLOCK_WAIT_SECONDS) }
    var typed by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (remaining > 0) {
            delay(1_000)
            remaining--
        }
    }
    val waiting = remaining > 0
    val matches = typed.trim() == Rules.UNLOCK_SENTENCE

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back to lock screen", tint = DL.Text)
            }
            Text("Emergency unlock", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = DL.Text)
        }
        Text(
            "Adds ${Rules.UNLOCK_BONUS_MINUTES} minutes to all watched apps. One a day, and it takes a while on purpose.",
            fontSize = 15.sp, color = DL.Muted,
        )
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ProgressRing(
                fraction = 1f - remaining / Rules.UNLOCK_WAIT_SECONDS.toFloat(),
                size = 160.dp, stroke = 6.dp, track = DL.Card,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "%02d:%02d".format(remaining / 60, remaining % 60),
                        fontFamily = HeadingFont, fontWeight = FontWeight.SemiBold, fontSize = 36.sp, color = DL.Text,
                    )
                    Text("Step 1 · wait", fontSize = 12.sp, color = DL.Muted)
                }
            }
            Text("Leaving this screen restarts the wait.", fontSize = 13.sp, color = DL.Muted)
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(DL.Bg).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Step 2 · type this exactly", fontSize = 13.sp, color = DL.Muted)
            Text(Rules.UNLOCK_SENTENCE, fontSize = 15.sp, color = DL.Text)
            OutlinedTextField(
                value = typed,
                onValueChange = { typed = it },
                enabled = !waiting,
                minLines = 3,
                placeholder = { Text(if (waiting) "Opens when the wait is over" else "Type the sentence") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = DL.Text,
                    unfocusedTextColor = DL.Text,
                    focusedBorderColor = DL.Cream,
                    unfocusedBorderColor = DL.Border,
                    disabledBorderColor = DL.Border,
                    cursorColor = DL.Cream,
                ),
            )
        }
        CreamButton("Unlock ${Rules.UNLOCK_BONUS_MINUTES} minutes", onUnlock, enabled = !waiting && matches)
        Text(
            "The next one is available tomorrow.",
            fontSize = 13.sp, color = DL.Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
        )
    }
}
