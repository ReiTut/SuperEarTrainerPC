package com.reitut.supereartrainer.home

import com.reitut.supereartrainer.AppViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reitut.supereartrainer.Res
import com.reitut.supereartrainer.ic_chords
import com.reitut.supereartrainer.ic_intervals
import com.reitut.supereartrainer.ic_pitch
import com.reitut.supereartrainer.ic_play_by_ear
import com.reitut.supereartrainer.ic_progressions
import com.reitut.supereartrainer.ic_scales
import com.reitut.supereartrainer.ic_settings
import com.reitut.supereartrainer.ic_transcription
import com.reitut.supereartrainer.ic_tuning
import com.reitut.supereartrainer.data.Progress
import com.reitut.supereartrainer.design.messageHost
import com.reitut.supereartrainer.exercises.Mode
import com.reitut.supereartrainer.isLarge
import com.reitut.supereartrainer.updates.UpdateState
import org.jetbrains.compose.resources.painterResource

@Composable
fun HomeScreen(model: AppViewModel) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val large = isLarge(maxWidth, maxHeight)
    val update by model.updater.state.collectAsState()
    val host = messageHost(model.message) { model.message = null }
    Scaffold(snackbarHost = { SnackbarHost(host) }) { padding ->
        LazyVerticalGrid(
            modifier = Modifier.fillMaxWidth().wrapContentWidth().widthIn(max = if (large) 1700.dp else 1000.dp),
            columns = if (large) GridCells.Fixed(4) else GridCells.Adaptive(320.dp),
            contentPadding = padding + PaddingValues(20.dp, 12.dp, 20.dp, 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Super Ear Trainer", Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
                    IconButton({ model.showSettings = true }) { Icon(painterResource(Res.drawable.ic_settings), "Settings") }
                }
            }
            (update as? UpdateState.Ready)?.let { ready ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.large) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Version ${ready.version} is ready to install.", Modifier.weight(1f))
                            Spacer(Modifier.width(12.dp))
                            Button({ model.installUpdate(ready) }, shape = MaterialTheme.shapes.medium) { Text("Install") }
                        }
                    }
                }
            }
            section("Build your ear", listOf(Mode.PITCH, Mode.INTERVALS, Mode.CHORDS, Mode.SCALES), model, large)
            section("Use it in music", listOf(Mode.DEGREES, Mode.PROGRESSIONS, Mode.MELODY, Mode.TUNING), model, large)
        }
    }
}

private fun LazyGridScope.section(title: String, modes: List<Mode>, model: AppViewModel, large: Boolean) {
    item(span = { GridItemSpan(maxLineSpan) }) {
        Text(title, Modifier.padding(top = 14.dp, bottom = 2.dp).semantics { heading() },
            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
    }
    items(modes) { mode ->
        if (large) LargeModeCard(mode, model.data.of(mode)) { model.open(mode) } else ModeCard(mode, model.data.of(mode)) { model.open(mode) }
    }
}

@Composable
private fun ModeCard(mode: Mode, progress: Progress, onClick: () -> Unit) {
    Surface(onClick, shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            ModeIcon(mode, 52.dp, 30.dp, MaterialTheme.shapes.medium)
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(mode.title, style = MaterialTheme.typography.titleMedium)
                Text(mode.blurb, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Level ${progress.level}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                progress.score?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}

/** For a large window: two rows of four fill it. */
@Composable
private fun LargeModeCard(mode: Mode, progress: Progress, onClick: () -> Unit) {
    Surface(onClick, shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().height(270.dp).padding(22.dp)) {
            ModeIcon(mode, 76.dp, 44.dp, MaterialTheme.shapes.large)
            Text(mode.title, Modifier.padding(top = 18.dp, bottom = 4.dp), style = MaterialTheme.typography.titleLarge)
            Text(mode.blurb, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Row {
                Text("Level ${progress.level}", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                progress.score?.let { Text(it, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}

@Composable
private fun ModeIcon(mode: Mode, size: Dp, iconSize: Dp, shape: Shape) {
    Surface(Modifier.size(size), shape = shape, color = MaterialTheme.colorScheme.primaryContainer) {
        Box(contentAlignment = Alignment.Center) { Icon(painterResource(mode.icon), null, Modifier.size(iconSize)) }
    }
}

/** Null until the first answer at this level. */
private val Progress.score get() = tally.takeIf { it.total > 0 }?.let { "${it.correct * 100 / it.total}% right" }

private val Mode.icon get() = when (this) {
    Mode.PITCH -> Res.drawable.ic_pitch
    Mode.INTERVALS -> Res.drawable.ic_intervals
    Mode.CHORDS -> Res.drawable.ic_chords
    Mode.SCALES -> Res.drawable.ic_scales
    Mode.DEGREES -> Res.drawable.ic_play_by_ear
    Mode.PROGRESSIONS -> Res.drawable.ic_progressions
    Mode.MELODY -> Res.drawable.ic_transcription
    Mode.TUNING -> Res.drawable.ic_tuning
}
