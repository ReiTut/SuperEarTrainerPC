# updates

The only code that uses the internet.

- `Updater.kt`: reads the newest version from the release page, downloads its installer, checks it against the `.sha256` file beside it, closes the app, runs the installer and opens the app again. It avoids GitHub's API, which limits requests per IP address. `UpdateState` is what the screens show. `VERSION` comes from the installed program; a development run is "dev" and never updates.

A release needs a tag such as `v1.0.1`, higher than the installed version, and the two files named in the main `README.md`.

**Uses:** nothing. **Used by:** the root, `home` (banner), `settings`.
**Tests:** `--tests "*.updates.*"` checks version comparison. For a full test, build with `-PtestVersion=0.9.0`, install it and update from the app.
