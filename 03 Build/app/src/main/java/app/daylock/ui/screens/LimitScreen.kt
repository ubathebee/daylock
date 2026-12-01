package app.daylock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.daylock.data.Daylock
import app.daylock.data.Rules
import app.daylock.ui.CreamButton
import app.daylock.ui.ScreenTitle
import app.daylock.ui.theme.DL
import app.daylock.ui.theme.HeadingFont

@Composable
fun LimitScreen(daylock: Daylock) {
    val rules = daylock.rules
    var version by remember { mutableIntStateOf(0) }
    val (current, pending) = remember(version) {
        daylock.today()
        rules.limit to rules.pendingLimit
    }
    val saved = if (pending > 0) pending else current
    var value by remember(version) { mutableIntStateOf(saved) }
    var message by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        ScreenTitle("Daily allowance", "One budget for all watched apps together.")

        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(DL.Card).padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                StepButton(Icons.Outlined.Remove, "$STEP_LABEL less") { value = (value - Rules.STEP).coerceAtLeast(Rules.MIN_LIMIT) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$value", fontFamily = HeadingFont, fontWeight = FontWeight.SemiBold, fontSize = 64.sp, color = DL.Text)
                    Text("minutes a day", fontSize = 14.sp, color = DL.Muted)
                }
                StepButton(Icons.Outlined.Add, "$STEP_LABEL more") { value = (value + Rules.STEP).coerceAtMost(Rules.MAX_LIMIT) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (pick in listOf(30, 45, 60, 90)) {
                    val selected = pick == value
                    Button(
                        onClick = { value = pick },
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) DL.Cream else DL.Raised,
                            contentColor = if (selected) DL.OnCream else DL.Text,
                        ),
                    ) { Text("$pick", fontSize = 15.sp, fontWeight = FontWeight.Medium) }
                }
            }
        }

        Column {
            RuleRow("Today's limit", "$current min")
            if (pending > 0) RuleRow("From tomorrow", "$pending min")
            RuleRow("Resets at", "Midnight, 00:00")
            RuleRow("Warn me at", "10 and 2 min left")
            RuleRow("Emergency unlocks", "1 a day, +${Rules.UNLOCK_BONUS_MINUTES} min", last = true)
        }

        Row(
            Modifier.fillMaxWidth().border(1.dp, DL.Border, RoundedCornerShape(14.dp)).padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = DL.Cream, modifier = Modifier.size(18.dp))
            Text(
                "Lowering the limit works straight away. Raising it only starts tomorrow, so a bad moment today can't buy you more time.",
                fontSize = 13.sp, lineHeight = 19.sp, color = Color_C9,
            )
        }

        CreamButton("Save", enabled = value != saved, onClick = {
            val now = rules.setLimit(value)
            message = if (now) "Saved. $value minutes applies now." else "Saved. $value minutes starts tomorrow. Today stays at $current."
            version++
        })
        message?.let { Text(it, fontSize = 14.sp, color = DL.Muted) }
    }
}

private const val STEP_LABEL = "15 minutes"
private val Color_C9 = androidx.compose.ui.graphics.Color(0xFFC9CBD3)

@Composable
private fun StepButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(52.dp).border(1.dp, DL.Border, CircleShape),
    ) {
        Icon(icon, contentDescription = label, tint = DL.Text)
    }
}

@Composable
private fun RuleRow(label: String, value: String, last: Boolean = false) {
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 15.sp, color = DL.Muted, modifier = Modifier.weight(1f))
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = DL.Text)
    }
    if (!last) HorizontalDivider(color = DL.Divider)
}
