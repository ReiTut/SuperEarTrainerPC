# Folder guide

Each folder explains itself in its own `FOLDER.md`: what it does, its files, its tests, what it needs and who uses it. Read this page, then only the folder you are changing.

This is the Windows version of [Super Ear Trainer for Android](https://github.com/ReiTut/SuperEarTrainer). Files have the same paths in both. `theory`, `exercises`, `design`, `audio/Mixer.kt` and the sound files are identical, so change them in both. The volume bar is only here, because phones have volume buttons; its `volume` is the one line that `data/AppData.kt` has more than the Android file. The layouts for large windows (`LargeWindow.kt`) are only here too. Every other change to the Android app is mirrored here too. A change to one app only is released there alone; the next release of both uses one number again, higher than either has.

| To change | Go to |
|---|---|
| Intervals, chords, scales, note names | `theory/` |
| Questions, levels, what each level contains | `exercises/` |
| How notes are mixed and played | `audio/` |
| Saved data, streaks, backup format | `data/` |
| Update check, download, install | `updates/` |
| Colours, squircles, type, snackbar | `design/` |
| First screen | `home/` |
| Question screen, answer buttons, piano keys, level picker | `trainer/` |
| Settings screen | `settings/` |
| Sound files, icons | `app/src/main/` |
| Sizes in a large window | `LargeWindow.kt`, in the code root |
| Version, installer | `app/build.gradle.kts` |
| README screenshots | `docs/screenshots/` |
| Automatic tests on GitHub | `.github/` |

The code folders are in [app/src/main/java/com/reitut/supereartrainer](app/src/main/java/com/reitut/supereartrainer/FOLDER.md). Tests use the same folder names under `app/src/test`.

## Who may use whom

```
theory  <-  exercises  <-  audio, data  <-  AppViewModel  <-  home, trainer, settings
                           updates, design (use no other folder)
```

A folder uses only what is to its left. The three screens never use each other.

## Run one folder's tests

```
gradlew test --tests "*.theory.*"
```

If you changed something listed under "Used by", run those folders' tests too.
