# Super Ear Trainer for Windows

A Windows ear trainer for playing by ear, improvising, judging pitch and transcribing. It works offline, with real piano and electric guitar recordings. There is also an [Android version](https://github.com/ReiTut/SuperEarTrainer), and a backup exported from one can be imported in the other.

## Install

Download the `.msi` file from the [latest release](https://github.com/ReiTut/SuperEarTrainerPC/releases/latest) and open it on 64-bit Windows 10 or 11. It needs no administrator password. After that, the app finds new releases by itself.

Windows may say it does not recognise the app, because the installer is not signed. Choose **More info**, then **Run anyway**.

## Screens

![List of the eight exercises with level and score](docs/screenshots/home.png)

| Pitch, on piano keys | Transcription, on a guitar neck |
|:---:|:---:|
| ![Pitch question answered on piano keys](docs/screenshots/pitch-piano.png) | ![Transcription question with the guitar neck](docs/screenshots/transcription-guitar-neck.png) |

| Progressions | Settings |
|:---:|:---:|
| ![Chord progression question](docs/screenshots/progressions.png) | ![Settings](docs/screenshots/settings.png) |

Chords in a maximised window, light theme:

![Chord question with 19 choices](docs/screenshots/chords.png)

## Training

| Exercise | What you do |
|---|---|
| Pitch | Name a single note |
| Intervals | Name the distance between two notes |
| Chords | Recognise the chord quality |
| Scales | Identify the scale type |
| Play by ear | Hear where a note sits in the key |
| Progressions | Follow the chords of a song |
| Transcription | Enter the melody you hear |
| Tuning | Judge whether a note is flat or sharp |

In Pitch and Transcription you answer on piano keys or on a guitar neck; choose in Settings. Only the exact note counts, so E3 is wrong when you hear E4. Esc goes back.

In a large window everything gets bigger and the piano becomes one long row.

The volume bar at the top of an exercise changes only this app, not the rest of Windows.

Each exercise has six levels, from Beginner to Professional. A level never ends: questions are made up as you play. You can change level at any time, and after 15 right answers in a row the app offers the next one.

## Build

Needs a Java 21 development kit, with `JAVA_HOME` set to it.

```
gradlew run
gradlew test
```

To publish an update, raise the version in `app/build.gradle.kts` (to the same number as the Android app, if both are released) and run `gradlew releaseFiles`. Then create a GitHub release tagged `v` plus the version, with the two files from `app/build/release`:

- `SuperEarTrainer-1.0.11.msi`
- `SuperEarTrainer-1.0.11.msi.sha256`
