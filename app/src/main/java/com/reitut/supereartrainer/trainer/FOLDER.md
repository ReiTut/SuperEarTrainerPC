# trainer

The question screen, the same for all eight exercises.

- `TrainerScreen.kt`: one column in a narrow window, and `WideContent` with two columns from 840 dp; volume bar, streak bar, play button, feedback, the bottom buttons and the "move up?" dialog.
- `Answers.kt`: the ways to answer: option buttons, the piano with one row per octave, and the slots for answers with several parts.
- `GuitarNeck.kt`: the guitar neck, used instead of the piano when `AppData.noteInput` says so. Standard tuning. It shows one section of five frets, chosen by `sectionStart` from all the choices and never from the answer, which would be a hint. Spots are exact notes, so two spots are both right only when they are the same note on two strings.
- `LevelSheet.kt`: the level picker.

The screen draws whatever the `Question` says (`keyboard`, `given`, number of answers), so a new exercise normally needs no change here.

**Uses:** `theory` (key names), `exercises`, `data`, `design`, `AppViewModel`. **Used by:** `Main.kt`.
**Tests:** `--tests "*.trainer.*"` checks the notes on the neck. The rest: check in the app, in a narrow, a normal and a maximised window.
