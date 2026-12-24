# App root

Starts the app and connects the folders. Feature code belongs in a folder, not here.

- `Main.kt`: allows one open copy only, because two would overwrite each other's progress. Opens the window, chooses the theme and which screen shows; Esc goes back.
- `LargeWindow.kt`: `FitToWindow` makes everything bigger from a window of 1200 x 850 dp, and `isLarge` tells the screens when to use their full-width layout. Only in this app, not in the Android one.
- `AppViewModel.kt`: the only state holder. Holds the saved data, the current question (`Session`), messages and the pending import, and has one function per user action.

**Uses:** every folder. **Used by:** the three screen folders.
**Tests:** `--tests "*.LargeWindowTest"` checks the sizes; the logic `AppViewModel` calls is tested in its own folder.
