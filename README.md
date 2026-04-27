# File Download Simulator (Java Threads)

This project simulates downloading multiple files concurrently using Java threads and tracks each file's progress in real time.

## Features
- Simulates concurrent downloads (one worker thread per file)
- Uses randomized chunk size and delay to mimic network variation
- Tracks and prints live progress every second
- Prints final summary with each file's total size and download duration

## Project Structure
- `FileDownloadSimulatorApp` - entry point
- `DownloadTask` - one simulated file download worker
- `DownloadTracker` - live progress monitor thread
- `MonitoringDashboardUI` - desktop monitoring UI built with Java Swing

## Requirements
- Java 8+ (tested with OpenJDK 25)
- Maven 3.8+ (optional)

## Run
```bash
mvn compile exec:java -Dexec.mainClass="com.example.simulator.FileDownloadSimulatorApp"
```

## Run Java Monitoring UI
```bash
mvn compile exec:java -Dexec.mainClass="com.example.simulator.MonitoringDashboardUI"
```

This opens a Swing dashboard that monitors file download progress in real time.
Click **Start Monitoring** to begin the simulated downloads.

## Offline Website Monitor (No Internet Required)
Open this file directly in any browser:

offline-monitor/index.html

This page is fully offline and uses no external scripts, fonts, APIs, or CDNs.

## Alternative run (without exec plugin)
```bash
mvn package
java -cp target/classes com.example.simulator.FileDownloadSimulatorApp
```

### Alternative run for Java Monitoring UI
```bash
java -cp target/classes com.example.simulator.MonitoringDashboardUI
```

## Run on Windows without PATH setup
```powershell
$jdk="C:\Users\NIKHIL\AppData\Local\Programs\Eclipse Adoptium\jdk-25.0.2.10-hotspot"
& "$jdk\bin\javac.exe" -d out src\main\java\com\example\simulator\*.java
& "$jdk\bin\java.exe" -cp out com.example.simulator.FileDownloadSimulatorApp
```
