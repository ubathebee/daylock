package app.daylock.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.daylock.data.AppEntry
import app.daylock.data.Daylock
import app.daylock.data.InstalledApps
import app.daylock.ui.AppIcon
import app.daylock.ui.ScreenTitle
import app.daylock.ui.SectionLabel
import app.daylock.ui.theme.DL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AppsScreen(daylock: Daylock) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<AppEntry>?>(null) }
    var version by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { InstalledApps.load(context) }
    }

    val rules = daylock.rules
    val (watched, pending, limit) = remember(version) {
        daylock.today()
        Triple(rules.watched(), rules.pendingRemoval(), rules.limit)
    }

    val all = apps.orEmpty()
    val filtered = if (query.isBlank()) all else all.filter { it.label.contains(query.trim(), ignoreCase = true) }
    val (mine, others) = filtered.partition { it.pkg in watched }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            Column(Modifier.padding(top = 28.dp, bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                ScreenTitle("Watched apps", "These share one $limit-minute daily allowance.")
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Search installed apps") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = DL.Muted) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = DL.Card,
                        unfocusedContainerColor = DL.Card,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = DL.Text,
                        unfocusedTextColor = DL.Text,
                        cursorColor = DL.Cream,
                    ),
                )
            }
        }
        if (apps == null) {
            item { Text("Loading apps...", fontSize = 15.sp, color = DL.Muted) }
        }
        item { SectionLabel("Watching · ${mine.size}") }
        items(mine, key = { "w:" + it.pkg }) { app ->
            val leaving = app.pkg in pending
            AppRow(app, checked = !leaving, note = if (leaving) "Stops being watched tomorrow" else null) { on ->
                if (on) rules.watch(app.pkg) else rules.unwatch(app.pkg)
                version++
            }
        }
        item { SectionLabel("Other apps") }
        items(others, key = { "o:" + it.pkg }) { app ->
            AppRow(app, checked = false, note = null, dimmed = true) { on ->
                if (on) rules.watch(app.pkg)
                version++
            }
        }
        item {
            Text(
                "Adding an app starts counting now. Removing one only takes effect tomorrow, so you can't untick your way out of a lock.",
                fontSize = 13.sp, lineHeight = 19.sp, color = DL.Muted,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp),
            )
        }
    }
}

@Composable
private fun AppRow(app: AppEntry, checked: Boolean, note: String?, dimmed: Boolean = false, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AppIcon(app.icon, app.label, dimmed)
        Column(Modifier.weight(1f)) {
            Text(app.label, fontSize = 16.sp, color = if (dimmed) Color(0xFFC9CBD3) else DL.Text)
            if (note != null) Text(note, fontSize = 12.sp, color = DL.Muted)
        }
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(
                checkedColor = DL.Cream,
                checkmarkColor = DL.OnCream,
                uncheckedColor = DL.Muted,
            ),
        )
    }
}
