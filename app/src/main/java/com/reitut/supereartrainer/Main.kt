package com.reitut.supereartrainer

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationEventHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.reitut.supereartrainer.data.ThemeChoice
import com.reitut.supereartrainer.design.AppTheme
import com.reitut.supereartrainer.home.HomeScreen
import com.reitut.supereartrainer.settings.SettingsScreen
import com.reitut.supereartrainer.trainer.TrainerScreen
import java.awt.Dimension
import java.awt.GraphicsEnvironment
import java.io.File
import java.io.RandomAccessFile
import javax.swing.JOptionPane
import org.jetbrains.compose.resources.painterResource

fun main() {
    val folder = File(System.getenv("APPDATA"), "SuperEarTrainer").apply { mkdirs() }
    // Two open copies would overwrite each other's progress. Windows frees the lock when the app ends, even after a crash.
    val lock = RandomAccessFile(File(folder, "lock"), "rw").channel.tryLock()
    if (lock == null) {
        JOptionPane.showMessageDialog(null, "Super Ear Trainer is already open.", "Super Ear Trainer", JOptionPane.INFORMATION_MESSAGE)
        return
    }
    val model = AppViewModel(folder)
    application {
        Window(
            onCloseRequest = ::exitApplication,
            state = rememberWindowState(position = WindowPosition(Alignment.Center), size = openingSize()),
            title = "Super Ear Trainer",
            icon = painterResource(Res.drawable.ic_app),
        ) {
            window.minimumSize = Dimension(480, 560)
            val dark = when (model.data.theme) {
                ThemeChoice.SYSTEM -> isSystemInDarkTheme()
                ThemeChoice.LIGHT -> false
                ThemeChoice.DARK -> true
            }
            AppTheme(dark) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val session = model.session
                    // Esc. An open dialog gets it first.
                    NavigationEventHandler(rememberNavigationEventState(NavigationEventInfo.None), isBackEnabled = session != null || model.showSettings) {
                        if (session != null) model.close() else model.showSettings = false
                    }
                    FitToWindow {
                        when {
                            session != null -> TrainerScreen(model, session)
                            model.showSettings -> SettingsScreen(model, window)
                            else -> HomeScreen(model)
                        }
                    }
                }
            }
        }
    }
}

/** Most of the main screen, but at least what two columns need. */
private fun openingSize(): DpSize {
    val screen = GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds
    return DpSize(maxOf(1000, screen.width * 2 / 3).dp, maxOf(720, screen.height * 4 / 5).dp)
}
