# ExpiryHero AI  (Track 7: Community & Social Impact)

Group 404 Error - Fundamentals of Programming (FOP), Universiti Malaya

A desktop app (Java backend + Java Swing GUI) that tracks groceries and expiry dates,
records used / wasted / donated food, and uses the ILMU AI model for recipes, waste
advice and sharing / donation messages. Without an API key, supported AI features provide local fallback answers; online search and live AI generation require connectivity.

## Requirements
* JDK 17 or newer (tested on JDK 21). No external libraries are needed.

## How to run (easiest)
* Windows: double-click `run.bat`
* macOS / Linux: `sh run.sh`

Both scripts compile the source into `out/` and start `expiryhero.main.Main`.
Run them from this folder, because data files are found relative to it.

## How to run manually
    javac --release 17 -encoding UTF-8 -d out -sourcepath src src/expiryhero/main/Main.java
    (copy src/expiryhero/lang and src/expiryheroai/food_donation_centres.txt into out/ keeping the folders)
    java -cp out expiryhero.main.Main

## How to run in NetBeans
Open this folder as a project (File > Open Project), then Run. Main class: `expiryhero.main.Main`.

## Optional: turn on online AI
Open `config.txt` and add a line `API_KEY=your_ilmu_key` (or paste it in Settings > AI Configuration).
The key is stored locally and is not included in this submission.

## Folder guide
| Path | Purpose |
|---|---|
| `src/expiryhero/` | model, storage, settings, exception, gui (inventory + Swing interface) |
| `src/waste/` | usage / waste records (UsageRecord hierarchy), WasteTracker, file manager |
| `src/expiryheroai/` | AI features (AIFeature hierarchy), ILMU client, array-based helpers |
| `test/` | standalone test programs (compile separately before running) |
| `data/` | `inventory.txt`, `waste_history.txt`, `settings.properties` (sample data, reloaded on start) |
| `ai_log.txt` | AI interaction logs (created at runtime when applicable AI features are used) |
| `share_list.txt` | Community food-sharing records (created at runtime when applicable sharing features are used) |

## Backend rules (summary)
Plain arrays with counters only (no Java Collections), an abstract `UsageRecord` and `AIFeature`
hierarchy, custom exceptions (`InvalidFoodException`, `InvalidRecordException`,
`DataFileException`, `AIServiceException`) and text-file storage that reloads on restart.

## Final verification
All 68 Java source/test files compiled with JDK 21 using --release 17. Eight offline test programs completed successfully. Live ILMU requests were not tested. Sample data is synthetic and dates are relative to the packaging date.
