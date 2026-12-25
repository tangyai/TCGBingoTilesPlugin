# Bingo Tiles

A RuneLite side panel showing each team's current tile, progress and points from the MaineCoone bingo API.

## Running it

From this folder, start RuneLite with the plugin loaded:

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@11 ./gradlew run
```

The panel refreshes every 5 seconds. The API address is `API_URL` in `BingoTilesPlugin.java`.
