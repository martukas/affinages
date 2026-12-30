# Making a release

Every release is made with `release.py`, in the same way. The words tag, release, `main` and `live` are explained in the [main README](../README.md#versions).

    python dev/release.py check 0.2.0     look at everything, change nothing
    python dev/release.py publish 0.2.0   make the release on GitHub
    python dev/release.py live 0.2.0      give it to the players

1. **Before:** everything is committed and pushed, and each change is described in `CHANGES.md`. Build our own jars that are new, and put them in `dev/jars`.
2. **`check`** stops at the first thing that is wrong and says what it is.
3. **`publish`** sets the version, tags it, makes the release, uploads our new jars and the zip for new players, then downloads them again to compare. If it
   stops halfway, solve the problem and run it again. A published version never changes: a mistake is corrected in the next one.
4. **`live`** is a separate step, because this is when players get the version. Update the server first.

**Our new jars** are those whose entry in `mods` links to this very version, for example `.../download/v0.2.0/adoorable-0.15.1.jar`. A jar that hasn't changed keeps the
link to the release where it first appeared.

**The zip for new players** is packwiz's CurseForge export. The script adds our icon, the updater, and an `instance.cfg` with the command that makes Prism run the updater before every
start. The zip is needed once per machine.

## What you need

- Python 3.12 or newer, git with push access over SSH, and the GitHub command line tool `gh`, logged in.
- packwiz, as `dev/tools/packwiz` (`packwiz.exe` on Windows). It has no ready-made releases; with [Go](https://go.dev) installed:
  `go install github.com/packwiz/packwiz@170b22d78595`, then copy it from Go's `bin` folder.
- The updater comes by itself. Its version is fixed in `release.py`.

`dev/tools`, `dev/jars` and `dev/build` are not in git.
