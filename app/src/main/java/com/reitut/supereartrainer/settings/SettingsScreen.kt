package com.reitut.supereartrainer.settings

import com.reitut.supereartrainer.AppViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.reitut.supereartrainer.Res
import com.reitut.supereartrainer.ic_back
import com.reitut.supereartrainer.audio.Instrument
import com.reitut.supereartrainer.data.NoteInput
import com.reitut.supereartrainer.data.ThemeChoice
import com.reitut.supereartrainer.design.messageHost
import com.reitut.supereartrainer.updates.UpdateState
import com.reitut.supereartrainer.updates.VERSION
import org.jetbrains.compose.resources.painterResource
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(model: AppViewModel, window: Frame) {
    val data = model.data
    val update by model.updater.state.collectAsState()
    val host = messageHost(model.message) { model.message = null }

    Scaffold(
        snackbarHost = { SnackbarHost(host) },
        topBar = {
            TopAppBar(title = { Text("Settings") }, navigationIcon = {
                IconButton({ model.showSettings = false }) { Icon(painterResource(Res.drawable.ic_back), "Back") }
            })
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).wrapContentWidth().widthIn(max = 760.dp).padding(20.dp, 4.dp, 20.dp, 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Group("Theme") { Choice(ThemeChoice.entries, data.theme, { it.title }) { model.change(data.copy(theme = it)) } }
            Group("Instrument you hear") { Choice(Instrument.entries, data.instrument, { it.title }) { model.change(data.copy(instrument = it)) } }
            Group("Answer notes on") { Choice(NoteInput.entries, data.noteInput, { it.title }) { model.change(data.copy(noteInput = it)) } }
            Group("Backup") {
                Text("Save your levels, streaks, scores and settings to a file, or restore them from one.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val button = Modifier.weight(1f).heightIn(min = 50.dp)
                    FilledTonalButton({ window.chooseFile("Export data", FileDialog.SAVE, "super-ear-trainer-${LocalDate.now()}.json")?.let(model::export) }, button, shape = MaterialTheme.shapes.medium) { Text("Export data") }
                    FilledTonalButton({ window.chooseFile("Import data", FileDialog.LOAD, "*.json")?.let(model::readBackup) }, button, shape = MaterialTheme.shapes.medium) { Text("Import data") }
                }
            }
            Group("Updates") {
                Row(
                    Modifier.fillMaxWidth().toggleable(data.autoUpdate, role = Role.Switch) { model.change(data.copy(autoUpdate = it)) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Update automatically", style = MaterialTheme.typography.titleMedium)
                        Text("Looks for a new release when the app opens. Nothing else uses the internet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(data.autoUpdate, null)
                }
                Text(
                    when (val u = update) {
                        UpdateState.Idle -> "Version $VERSION"
                        UpdateState.Checking -> "Checking for updates…"
                        UpdateState.UpToDate -> "Version $VERSION is the latest."
                        is UpdateState.Downloading -> "Downloading version ${u.version}: ${u.percent}%"
                        is UpdateState.Ready -> "Version ${u.version} is ready to install."
                        UpdateState.Installing -> "Installing…"
                        is UpdateState.Failed -> u.message
                    },
                    Modifier.padding(vertical = 12.dp),
                )
                val ready = update as? UpdateState.Ready
                val busy = update is UpdateState.Checking || update is UpdateState.Downloading || update is UpdateState.Installing
                FilledTonalButton(
                    { if (ready != null) model.installUpdate(ready) else model.checkForUpdate() },
                    Modifier.fillMaxWidth().heightIn(min = 50.dp), enabled = !busy, shape = MaterialTheme.shapes.medium,
                ) { Text(if (ready != null) "Install update" else "Check now") }
            }
        }
    }

    if (model.pendingImport != null) AlertDialog(
        onDismissRequest = { model.pendingImport = null },
        title = { Text("Replace your data?") },
        text = { Text("The backup replaces your current levels, streaks, scores and settings. This cannot be undone.") },
        confirmButton = { Button(model::confirmImport, shape = MaterialTheme.shapes.medium) { Text("Replace") } },
        dismissButton = { TextButton({ model.pendingImport = null }, shape = MaterialTheme.shapes.medium) { Text("Cancel") } },
    )
}

/** Opens the Windows file dialog. Null when the user cancels. */
private fun Frame.chooseFile(title: String, mode: Int, name: String): File? =
    FileDialog(this, title, mode).run { file = name; isVisible = true; files.firstOrNull() }

@Composable
private fun Group(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(16.dp)) {
            Text(title, Modifier.padding(bottom = 10.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
private fun <T> Choice(options: List<T>, selected: T, label: (T) -> String, onPick: (T) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            val on = option == selected
            Surface(
                Modifier.weight(1f), shape = MaterialTheme.shapes.medium,
                color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Box(Modifier.selectable(on, role = Role.RadioButton) { onPick(option) }.heightIn(min = 50.dp).padding(6.dp), contentAlignment = Alignment.Center) {
                    Text(label(option), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
