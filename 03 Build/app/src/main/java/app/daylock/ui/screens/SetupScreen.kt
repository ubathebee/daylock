package app.daylock.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.daylock.data.Rules
import app.daylock.ui.Perms
import app.daylock.ui.theme.DL
import app.daylock.ui.theme.HeadingFont

data class SetupState(
    val usage: Boolean,
    val overlay: Boolean,
    val accessibility: Boolean,
    val battery: Boolean,
    val notifications: Boolean,
    /** Honor and Huawei only. Other phones never see the App launch step. */
    val showBatteryStep: Boolean = true,
) {
    private val required: List<Boolean>
        get() = listOfNotNull(usage, overlay, accessibility, battery.takeIf { showBatteryStep })

    val complete: Boolean get() = required.all { it }
    val doneCount: Int get() = required.count { it }
    val stepCount: Int get() = required.size

    companion object {
        fun read(context: Context, rules: Rules) = SetupState(
            usage = Perms.usageAccess(context),
            overlay = Perms.overlay(context),
            accessibility = Perms.accessibility(context),
            battery = rules.batteryStepDone,
            notifications = Perms.notifications(context),
            showBatteryStep = Perms.needsAppLaunchStep(),
        )
    }
}

@Composable
fun SetupScreen(state: SetupState, onBatteryDone: () -> Unit, requestNotifications: () -> Unit) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(state.stepCount) { i ->
                    Box(
                        Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp))
                            .background(if (i < state.doneCount) DL.Cream else DL.Border)
                    )
                }
            }
            Text(
                "Give Ebb what it needs to lock your apps",
                fontFamily = HeadingFont, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 34.sp,
                color = DL.Text, modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                "Android asks you to switch these on by hand. Ebb only reads how long apps are open, never what is inside them, and it never goes online.",
                fontSize = 15.sp, lineHeight = 22.sp, color = DL.Muted,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Step(1, "Usage access", "Counts minutes in each watched app.", state.usage) {
                ActionButton("Open settings") { Perms.openUsageAccess(context) }
            }
            Step(2, "Display over other apps", "Shows the lock screen on top of a locked app.", state.overlay) {
                ActionButton("Open settings") { Perms.openOverlay(context) }
            }
            Step(
                3, "Accessibility service",
                "Notices the moment a locked app opens. Find Ebb under Installed apps or Downloaded apps and switch it on.",
                state.accessibility,
            ) {
                ActionButton("Open settings") { Perms.openAccessibility(context) }
                Text(
                    "Switch greyed out? Open App info, tap the menu in the top corner, choose Allow restricted settings, then try again.",
                    fontSize = 13.sp, lineHeight = 19.sp, color = DL.Muted,
                )
                SecondaryButton("Open App info") { Perms.openAppInfo(context) }
            }
            if (state.showBatteryStep) {
                Step(
                    4, "Keep Ebb running (Honor)",
                    "Battery > App launch > Ebb > Manage manually. Turn on all three switches, or MagicOS may close Ebb in the background.",
                    state.battery,
                ) {
                    ActionButton("Open App launch") { Perms.openHonorAppLaunch(context) }
                    SecondaryButton("I've done this", onBatteryDone)
                }
            }
            if (!state.notifications) {
                Step(state.stepCount + 1, "Warnings (optional)", "A notice at 10 and 2 minutes left.", false) {
                    SecondaryButton("Allow notifications", requestNotifications)
                }
            }
        }
    }
}

@Composable
private fun Step(number: Int, title: String, description: String, done: Boolean, actions: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(DL.Card)
            .then(if (!done) Modifier.border(1.dp, DL.Border, RoundedCornerShape(18.dp)) else Modifier)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (done) {
            Box(Modifier.size(32.dp).clip(CircleShape).background(DL.Cream), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Check, contentDescription = "Done", tint = DL.OnCream, modifier = Modifier.size(18.dp))
            }
        } else {
            Box(Modifier.size(32.dp).border(1.5.dp, DL.Text, CircleShape), contentAlignment = Alignment.Center) {
                Text("$number", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = DL.Text)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = DL.Text)
                Text(description, fontSize = 14.sp, lineHeight = 20.sp, color = DL.Muted)
            }
            if (!done) actions()
        }
    }
}

@Composable
private fun ActionButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 44.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = DL.Cream, contentColor = DL.OnCream),
    ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.Medium) }
}

@Composable
private fun SecondaryButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 44.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = DL.Text),
    ) { Text(text, fontSize = 15.sp) }
}
