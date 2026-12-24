package com.reitut.supereartrainer.trainer

import com.reitut.supereartrainer.AppViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reitut.supereartrainer.Res
import com.reitut.supereartrainer.ic_back
import com.reitut.supereartrainer.ic_play
import com.reitut.supereartrainer.ic_volume
import com.reitut.supereartrainer.Session
import com.reitut.supereartrainer.data.NoteInput
import com.reitut.supereartrainer.data.Progress
import com.reitut.supereartrainer.design.LocalAnswerColors
import com.reitut.supereartrainer.design.messageHost
import com.reitut.supereartrainer.exercises.LEVELS
import com.reitut.supereartrainer.exercises.STREAK_GOAL
import com.reitut.supereartrainer.isLarge
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerScreen(model: AppViewModel, session: Session) {
    val mode = session.mode
    val question = session.question
    val progress = model.data.of(mode)
    val sequence = question.answer.size > 1
    var pickLevel by rememberSaveable { mutableStateOf(false) }
    val host = messageHost(model.message) { model.message = null }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp
        val large = isLarge(maxWidth, maxHeight)
        Scaffold(
            snackbarHost = { SnackbarHost(host) },
            topBar = {
                TopAppBar(
                    title = { Text(mode.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    navigationIcon = { IconButton(model::close) { Icon(painterResource(Res.drawable.ic_back), "Back") } },
                    actions = {
                        VolumeBar(model, if (wide) 160.dp else 72.dp)
                        FilledTonalButton({ pickLevel = true }, Modifier.padding(end = 12.dp), shape = MaterialTheme.shapes.medium) {
                            Text(LEVELS[progress.level - 1], Modifier.clearAndSetSemantics { contentDescription = "Level: ${LEVELS[progress.level - 1]}. Change level" })
                        }
                    },
                )
            },
            bottomBar = {
                if (!wide) Buttons(model, session, Modifier.padding(20.dp, 8.dp, 20.dp, 16.dp))
            },
        ) { padding ->
            val content = Modifier.padding(padding).fillMaxSize().padding(horizontal = 20.dp)
            if (large) LargeContent(model, session, progress, content) else if (wide) WideContent(model, session, progress, content) else {
                Column(content.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                    StreakBar(progress)
                    Spacer(Modifier.height(20.dp))
                    Asked(model, session, if (sequence && question.keyboard) 72.dp else 104.dp)
                    if (sequence) Spacer(Modifier.height(16.dp))
                    Answer(session, model.data.noteInput, if (sequence) 268.dp else 290.dp, model::pick)
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (pickLevel) LevelSheet(mode, progress.level, { pickLevel = false }) { pickLevel = false; model.setLevel(mode, it) }
    if (model.offerLevelUp) AlertDialog(
        onDismissRequest = { model.answerLevelUp(false) },
        title = { Text("${progress.streak} right in a row") },
        text = { Text("Move up to ${LEVELS[progress.level]}? ${mode.levels[progress.level]}.") },
        confirmButton = { Button({ model.answerLevelUp(true) }, shape = MaterialTheme.shapes.medium) { Text("Move up") } },
        dismissButton = { TextButton({ model.answerLevelUp(false) }, shape = MaterialTheme.shapes.medium) { Text("Stay here") } },
    )
}

/** The question on top and the answers below, across the window: the piano is one long row. */
@Composable
private fun LargeContent(model: AppViewModel, session: Session, progress: Progress, modifier: Modifier) {
    Column(modifier.wrapContentHeight().heightIn(max = 860.dp).padding(bottom = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        StreakBar(progress)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), Arrangement.Center, Alignment.CenterHorizontally) {
            Asked(model, session, 104.dp)
        }
        Answer(session, model.data.noteInput, 290.dp, model::pick, large = true)
        Buttons(model, session, Modifier.padding(top = 24.dp).widthIn(max = 560.dp))
    }
}

/** The question on the left and the answers on the right. */
@Composable
private fun WideContent(model: AppViewModel, session: Session, progress: Progress, modifier: Modifier) {
    Row(modifier.wrapContentSize().sizeIn(maxWidth = 1100.dp, maxHeight = 640.dp).padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
        Column(Modifier.weight(1f).fillMaxHeight()) {
            StreakBar(progress)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), Arrangement.Center, Alignment.CenterHorizontally) {
                Asked(model, session, 104.dp)
            }
            Buttons(model, session, Modifier.padding(top = 8.dp))
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            val height = maxHeight
            Box(Modifier.verticalScroll(rememberScrollState())) {
                Answer(session, model.data.noteInput, height, model::pick)
            }
        }
    }
}

/** What to do, the play button, the result and the slots. */
@Composable
private fun Asked(model: AppViewModel, session: Session, playSize: Dp) {
    Text(session.question.prompt, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
    Spacer(Modifier.height(18.dp))
    PlayButton(model, playSize)
    // The minimum height keeps everything in place when the result appears.
    Feedback(session, Modifier.heightIn(min = 84.dp).padding(vertical = 12.dp))
    if (session.question.answer.size > 1) Slots(session)
}

@Composable
private fun PlayButton(model: AppViewModel, size: Dp) {
    Surface(model::replay, Modifier.size(size), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.primary) {
        Box(contentAlignment = Alignment.Center) { Icon(painterResource(Res.drawable.ic_play), "Play again", Modifier.size(size * 0.44f)) }
    }
}

@Composable
private fun VolumeBar(model: AppViewModel, width: Dp) {
    val bar = rememberSliderState(model.data.volume)
    Icon(painterResource(Res.drawable.ic_volume), null, Modifier.size(20.dp))
    Slider(bar, { bar.value = it; model.setVolume(it) }, Modifier.padding(start = 8.dp, end = 12.dp).width(width).semantics { contentDescription = "Volume" },
        onValueChangeFinished = { model.change(model.data) })
}

@Composable
private fun Answer(session: Session, noteInput: NoteInput, height: Dp, onPick: (String) -> Unit, large: Boolean = false) {
    val piano = session.question.keyboard && noteInput == NoteInput.PIANO
    Column(Modifier.widthIn(max = if (!large) 560.dp else if (piano) Dp.Infinity else 1200.dp)) {
        when {
            piano -> Keyboard(session, height, large, onPick)
            session.question.keyboard -> GuitarNeck(session, stringGapFor(height), onPick)
            else -> Options(session, large, onPick)
        }
    }
}

@Composable
private fun Buttons(model: AppViewModel, session: Session, modifier: Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val button = Modifier.weight(1f).heightIn(min = 54.dp)
        if (session.question.answer.size > 1 && !session.checked) {
            OutlinedButton(model::undo, button, enabled = session.picked.isNotEmpty(), shape = MaterialTheme.shapes.medium) { Text("Undo") }
            Button(model::check, button, enabled = session.complete, shape = MaterialTheme.shapes.medium) { Text("Check") }
        } else {
            Button(model::next, button, enabled = session.checked, shape = MaterialTheme.shapes.medium) { Text("Next") }
        }
    }
}

@Composable
private fun StreakBar(progress: Progress) {
    val step = if (progress.streak > 0 && progress.streak % STREAK_GOAL == 0) STREAK_GOAL else progress.streak % STREAK_GOAL
    Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(top = 4.dp)) {
        Row(Modifier.clearAndSetSemantics { contentDescription = "Streak ${progress.streak}, best ${progress.bestStreak}" }) {
            Text("Streak ${progress.streak}", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Text("Best ${progress.bestStreak}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator({ step / STREAK_GOAL.toFloat() }, Modifier.fillMaxWidth().height(6.dp),
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest, drawStopIndicator = {})
    }
}

@Composable
private fun Feedback(session: Session, modifier: Modifier) {
    val colors = LocalAnswerColors.current
    Column(
        modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        if (session.checked) {
            Text(if (session.correct) "Correct" else "Not quite", color = if (session.correct) colors.right else colors.wrong,
                style = MaterialTheme.typography.titleMedium)
            Text(session.question.reveal, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
    }
}
