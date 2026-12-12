# GateSafe VTS

GateSafe VTS is a Java Swing vehicle tracking system for a gated society.

## Project layout

- `src/main` starts the application.
- `src/ui` contains the sign-in screen, dashboards, management screens, and shared UI styling.
- `src/services` contains application operations used by the screens.
- `src/models` contains the system's data models.
- `src/filehandlers` reads and writes the CSV data files.
- `src/utils` and `src/interfaces` contain shared helpers and interfaces.
- `data` stores the application's CSV records and system log.
- `logo.jpeg` in the project folder is used by the Swing screens.
- `out` is the output folder created when the Java sources are compiled.

## Run on Windows

Install a Java JDK, then double-click `RUN_GATESAFE.bat`. It compiles the source and launches the app from this project folder.

To compile and launch manually from PowerShell in this folder:

```powershell
$sources = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object FullName
javac -encoding UTF-8 -d out $sources
java -cp out main.Main
```

On macOS or Linux, install a Java JDK, open a terminal in this folder, and run `sh run_gatesafe.sh`. To compile and launch manually:

```sh
mkdir -p out
find src -type f -name '*.java' -print0 | xargs -0 javac -encoding UTF-8 -d out
java -cp out main.Main
```

All application data paths are relative to this project folder. Start the commands from this folder and keep `data` and `logo.jpeg` beside `src` when moving the project. Extract it to a folder where you have permission to write, since the app stores records in `data`. Use a copy of the project data for demonstrations if you need a clean set of records.
