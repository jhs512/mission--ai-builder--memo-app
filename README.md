# MemoForMac

MemoForMac is a Kotlin desktop memo app designed for macOS.

## Features

- Memo creation and editing
- Automatic save while typing
- Search by title and content
- Memo list sorted by updated time or title, ascending or descending
- Storage location selector
- Font size controls
- Settings for theme color, writing template, version, and update check
- `[[Memo title]]` links with split view and pop-out memo windows
- macOS DMG packaging with a custom app icon

## Run

```bash
gradle run
```

## Build a macOS DMG

```bash
gradle packageDmg
```

The generated installer will be under `build/compose/binaries/main/dmg/`.

To point the in-app update button at your real GitHub repository, run with:

```bash
MEMOFORMAC_UPDATE_URL=https://github.com/HannaYang116/mission--ai-builder--memo-app/releases gradle run
```

## Create a GitHub Release

1. Push this project to GitHub.
2. Create and push a version tag:

```bash
git tag v1.0.2
git push origin v1.0.2
```

GitHub Actions will build the DMG on macOS and attach it to a GitHub Release.

## Assignment

- Fork the repository and send a pull request.
- PR title format: `[BE12]YourName`
