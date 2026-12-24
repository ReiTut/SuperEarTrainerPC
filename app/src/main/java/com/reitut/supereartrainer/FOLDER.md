# App root

Starts the app and connects the folders. Feature code belongs in a folder, not here.

- `Main.kt`: allows one open copy only, because two would overwrite each other's progress. Opens the window, chooses the theme and which screen shows; Esc goes back.
- `AppViewModel.kt`: the only state holder. Holds the saved data, the current question (`Session`), messages and the pending import, and has one function per user action.

**Uses:** every folder. **Used by:** the three screen folders.
**Tests:** none here; the logic it calls is tested in its own folder.
