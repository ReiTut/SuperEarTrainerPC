# audio

Turns the notes of a question into sound.

- `Mixer.kt`: `render` mixes all notes into one buffer, so timing is exact. Also reads WAV files, detunes notes for the tuning exercise, makes notes above C6 from the C6 file and lists the instruments.
- `Player.kt`: loads sound files, plays the buffer with Java Sound and sets its volume, also while it plays. The first `play` takes over a second, so never call it, or `setVolume` and `stop`, which wait for it, on the window's thread. `AppViewModel` runs all three one at a time, in order.

Sound files are `app/src/main/assets/<instrument>/<MIDI number>.wav`: 32 kHz, 16-bit, mono, 2.8 seconds. They are copies from the Android repository, whose `tools/samples` makes them.

**Uses:** `exercises` (`Note`). **Used by:** `data` (`Instrument`), the root, `settings`.
**Tests:** `--tests "*.audio.*"` measures the pitch of all 90 files and of mixed sound, and checks the volume in decibels.
