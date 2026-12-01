package app.daylock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.ui.res.painterResource
import app.daylock.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.daylock.data.AppEntry
import app.daylock.data.DayStatus
import app.daylock.data.Daylock
import app.daylock.data.InstalledApps
import app.daylock.ui.AppIcon
import app.daylock.ui.ProgressRing
import app.daylock.ui.minutesOf
import app.daylock.ui.theme.DL
import app.daylock.ui.theme.HeadingFont
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(daylock: Daylock, tick: Int) {
    val context = LocalContext.current
    var status by remember { mutableStateOf<DayStatus?>(null) }
    var apps by remember { mutableStateOf<Map<String, AppEntry>>(emptyMap()) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { InstalledApps.load(context).associateBy { it.pkg } }
    }
    LaunchedEffect(tick) {
        while (true) {
            status = withContext(Dispatchers.IO) { daylock.status() }
            delay(30_000)
        }
    }

    val s = status ?: return
    val used = minutesOf(s.usedMs)
    val left = s.budgetMinutes - used

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 28.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painterResource(R.drawable.daylock_logo),
                contentDescription = null,
                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)),
            )
            Text(
                "Daylock", fontFamily = HeadingFont, fontWeight = FontWeight.SemiBold, fontSize = 20.sp,
                color = DL.Text, modifier = Modifier.padding(start = 10.dp).weight(1f),
            )
            Text(LocalDate.now().format(DateTimeFormatter.ofPattern("EEE d MMM")), fontSize = 14.sp, color = DL.Muted)
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Time left today", fontSize = 14.sp, color = DL.Muted)
            Text(
                if (left > 0) "$left min" else "None",
                fontFamily = HeadingFont, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, color = DL.Text,
            )
        }

        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(DL.Card).padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ProgressRing(fraction = s.usedFraction, size = 196.dp, stroke = 10.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        buildAnnotatedString {
                            append("$used")
                            withStyle(SpanStyle(fontSize = 20.sp, color = DL.Muted)) { append("/${s.budgetMinutes}") }
                        },
                        fontFamily = HeadingFont, fontWeight = FontWeight.SemiBold, fontSize = 44.sp, color = DL.Text,
                    )
                    Text("minutes used", fontSize = 13.sp, color = DL.Muted)
                }
            }
            val note = buildString {
                append("All watched apps lock at ${s.budgetMinutes}. Resets at midnight.")
                if (s.bonusMinutes > 0) append(" Includes ${s.bonusMinutes} emergency minutes.")
            }
            Text(note, fontSize = 13.sp, lineHeight = 19.sp, color = DL.Muted, textAlign = TextAlign.Center)
        }

        Column {
            Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("By app", fontFamily = HeadingFont, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = DL.Text, modifier = Modifier.weight(1f))
                Text("${s.watched.size} apps", fontSize = 13.sp, color = DL.Muted)
            }
            if (s.watched.isEmpty()) {
                Text("No watched apps yet. Add some in Apps.", fontSize = 15.sp, color = DL.Muted, modifier = Modifier.padding(vertical = 12.dp))
            }
            val rows = s.watched.map { it to (s.perApp[it] ?: 0L) }.sortedByDescending { it.second }
            rows.forEachIndexed { index, (pkg, ms) ->
                val entry = apps[pkg]
                val label = entry?.label ?: pkg
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(entry?.icon, label)
                    Text(label, fontSize = 16.sp, color = DL.Text, modifier = Modifier.padding(start = 14.dp).weight(1f))
                    Text("${minutesOf(ms)} min", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = DL.Text)
                }
                if (index < rows.lastIndex) HorizontalDivider(color = DL.Divider)
            }
        }
    }
}
