# MariLog: Citizen Science & Biodiversity Tracker

> A Java Swing desktop app for logging marine observations, getting early warnings, and exporting reports.  
> Supports **SDG 14 – Life Below Water**.

**Team Ryzza (Team 6)** · CS-2104 · OOP 101 – Object-Oriented Programming · Computer Science Department · 1st Semester, AY 2026–2027

## Table of Contents

1. [Project Title](#1-project-title)
2. [Project Description](#2-project-description)
3. [Problem Being Addressed](#3-problem-being-addressed)
4. [Project Objectives](#4-project-objectives)
5. [Target Users](#5-target-users)
6. [Main Features](#6-main-features)
7. [Technologies Used](#7-technologies-used)
8. [Team Members and Roles](#8-team-members-and-roles)
9. [OOP Concepts Demonstrated](#9-oop-concepts-demonstrated)
10. [Instructions for Running the Program](#10-instructions-for-running-the-program)
11. [Sample Screenshots](#11-sample-screenshots)
12. [Known Limitations](#12-known-limitations)
13. [Future Improvements](#13-future-improvements)
14. [Project Contributors](#14-project-contributors)

---

## 1. Project Title

**MariLog: Citizen Science & Biodiversity Tracker**

## 2. Project Description

MariLog is a desktop application that gives coastal communities and researchers one place to record what they see in the water. Users can log species sightings, coral health (bleaching percentage), and coastal debris, together with the location, coordinates, and date. The app checks every entry before saving it, warns the user right away when something serious is logged, and shows seasonal and sea-condition warnings for their area. Researchers can then filter the saved records, read a summary and a coral bleaching chart, and export the results as TXT, CSV, or JSON.

**What the finished system does:**

- Records observations on coral health, marine species, and coastal debris, including the location, coordinates, and date.
- Checks for missing or invalid inputs, saves validated records to a local file (`marilog-data.txt`), and reloads them when the app restarts.
- Flags high-severity coral and debris observations and computes revisit schedules (including a 105-day post-event check for severe coral bleaching).
- Retrieves live sea surface temperature and wave height from Open-Meteo, displays warnings based on set thresholds, and shows seasonal marine notices based on the current date.
- Lets users filter records by date, type, and location, view summaries and a coral bleaching bar chart, and export the filtered records in TXT, CSV, or JSON.

## 3. Problem Being Addressed

Ocean and coastal ecosystems are under pressure from coral bleaching, pollution, and unsustainable practices, yet the data about them is usually scattered or not recorded at all. Local communities see these changes first, but they often lack a simple way to report what they observe, and researchers do not have a central place to collect and filter that information. MariLog gives both groups one system to record observations and get warned early when something serious is happening.

## 4. Project Objectives

### General Objective

To build a Java program called MariLog that lets coastal communities and researchers record, track, and analyze marine observations in one place, and warns them early about serious problems, in support of SDG 14 – Life Below Water.

### Specific Objectives

1. To let users log species sightings, coral health (bleaching percentage), and coastal debris, with all inputs checked and validated before they are saved to local storage.
2. To automatically trigger an alert when a high-severity entry is logged, such as coral bleaching above 70% or a hazardous amount of debris (50 items per 100 m² or higher), and recommend follow-up revisit schedules.
3. To let users filter entries by date, type, and location, view a statistical summary and coral bleaching chart, and export a report as TXT, CSV, or JSON.
4. To retrieve live sea surface temperature and wave height from the Open-Meteo Marine API so users can monitor risky sea conditions for their site.
5. To warn users about seasonal events (spawning seasons, turtle nesting periods, fishing bans) and risky weather and sea conditions (heat waves, rough seas).
6. To apply the OOP concepts learned in class (classes and objects, methods, encapsulation, inheritance, polymorphism, abstraction, and exception handling) in a working Java Swing program.

## 5. Target Users

| Target User | How They Will Use the System |
|---|---|
| Local researchers and marine scientists | Check the logged data, filter entries by date, type, and location, read the summary and coral bleaching bar chart, and export reports in the format they need (TXT, CSV, or JSON). |
| Coastal communities (fisherfolk, residents, local organizations) | Log what they see (species, coral condition, debris) and check the high-severity alerts, seasonal warnings, and sea-condition warnings for their area. |
| Citizen scientists and volunteers | Record standardized observations using built-in Batangas reef site presets or custom coordinates, guided by the coral bleaching rubric. |

## 6. Main Features

| Feature | Description |
|---|---|
| **Ecological data logging** | Record species sightings (species name and count), coral health (bleaching percentage with a 4-tier rubric guide), and coastal debris (type and concentration per 100 m²) with the location, coordinates, and date. Every entry is validated before it is saved. |
| **Automatic alert handler** | When a high-severity entry is logged (bleaching above 70% or debris concentration of 50 or more), the app shows an alert banner immediately and updates the alert badge on the Alerts tab. |
| **Revisit scheduler** | Generates revisit dates by severity, including a 105-day post-event check for severe coral (see the table below). |
| **Flexible report export** | Filter entries by date, type, and location, view a summary (average bleaching, total sightings, most common debris) and a bleaching chart, and export the report as TXT, CSV, or JSON. |
| **Seasonal alerts** | Warns about turtle nesting periods, coral spawning seasons, and fishing bans based on the current date (sample dates for demonstration). |
| **Weather and sea condition warnings** | Retrieves live sea surface temperature and wave height from the Open-Meteo Marine API and flags heat stress or rough seas that may stress coral reefs. |
| **Persistent storage** | Entries are saved in `marilog-data.txt` and loaded again when the app starts. |
| **Dashboard GUI** | Java Swing app (390 × 720) with four screens (Home, Log, Alerts, Reports) and an alert badge. The Home screen shows a time-based greeting, the current sea temperature, and observation totals. |

### Revisit Schedule

| Type | Level | Next revisit | Extra check |
|---|---|---|---|
| Coral | 0–29% bleached (healthy) | 30 days | none |
| Coral | 30–49% (mild) | 21 days | none |
| Coral | 50–69% (serious) | 14 days | none |
| Coral | 70% and up (high severity) | 7 days | post-event check after 105 days (about 3.5 months) |
| Debris | below 25 per 100 m² | 30 days | none |
| Debris | 25–49 per 100 m² | 14 days | none |
| Debris | 50 or more per 100 m² (hazardous) | 7 days | none |
| Species | any | no schedule | none |

### The Four Screens

| Screen | What it does |
|---|---|
| **Home** | Time-based greeting, current sea temperature, totals, and shortcuts to the other screens. |
| **Log** | Choose the entry type, pick a reef preset or enter coordinates, fill in the values (with the coral bleaching rubric), and submit. Shows the revisit hint, error or success messages, and the most recent entries. |
| **Alerts** | List of high-severity alerts with revisit dates, the seasonal alerts section, and the weather and sea-conditions section with a site selector and refresh button. |
| **Reports** | Filters for date, type, and location, a summary, a coral bleaching bar chart, a results list, and export to TXT, CSV, or JSON. |

### Program Flow

```text
START
│   Run the program → Main.main()
│   Create the ArrayList that holds all entries and load saved records
│   from marilog-data.txt (DataLogger / FileHandler.load())
│   Main.showMenu() + bottom navigation → Home / Log / Alerts / Reports
↓
User picks a screen tab
│
├── 1. LOG ENTRY
│   │   Choose entry type → coral / species / debris
│   │   Enter location (or pick a reef preset), latitude, longitude, date,
│   │   and the values for that type
│   ↓
│   DataLogger.validateEntry(entry) → check the input
│   Valid?
│   ├── NO:  show error toast → user fixes input → back to the form
│   └── YES: logCoralHealth() / logSpeciesSighting() / logDebris()
│            → save entry to marilog-data.txt, show success message
│       ↓
│       AlertScreen.checkSeverity(entry)
│       High severity? (bleaching above 70% or debris of 50 or more)
│       ├── YES: AlertScreen.triggerAlert(entry) → red alert toast immediately,
│       │        update the Alerts badge
│       └── NO:  no alert (show the revisit schedule hint)
│   → back to navigation
│
├── 2. ALERTS
│   │   Show high-severity alerts with RevisitScheduler follow-up dates
│   │   AlertScreen.checkSeasonalAlerts(location, date) → spawning, nesting, fishing bans
│   │   AlertScreen.checkWeatherWarnings(latitude, longitude)
│   │       → heat stress, rough seas (via WeatherService / Open-Meteo)
│   → back to navigation
│
├── 3. REPORTS
│   │   User picks date, entry type, and location
│   ↓
│   ReportService.filterEntries(entries, date, type, location) → matching entries
│   ReportService.analyzeData(entries) → average bleaching, total sightings,
│   most common debris, and the bleaching bar chart
│   ↓
│   User picks export format → TXT / CSV / JSON
│   ReportService.exportReport(entries, format)
│   → save marilog-report.txt / .csv / .json
│   → back to navigation
│
└── 0. EXIT
    ↓
END
```

## 7. Technologies Used

| Technology | Used for |
|---|---|
| **Java (JDK 11 or newer)** | The whole application |
| **Java Swing / AWT** | The desktop GUI (390 × 720 window, four screens, charts, toast banners, custom Montserrat typography) |
| **`java.net.http.HttpClient`** | Calling the Open-Meteo Marine API (sea surface temperature and wave height) |
| **Open-Meteo Marine API** | Live sea surface temperature and wave height (no API key needed) |
| **`java.time` (`LocalDate`)** | Date validation, seasonal alert checks, and revisit date calculations |
| **`java.nio.file`** | Saving entries to `marilog-data.txt` and writing TXT, CSV, and JSON reports |
| **Java Collections** | `ArrayList`, `HashMap`, `LinkedHashMap`, and `HashSet` for entries, alerts, weather caching, and site lists |
| **Figma** | UI design reference for the colors, fonts, and layout |
| **Git and GitHub** | Version control and team collaboration |

## 8. Team Members and Roles

| Member | SR-Code | GitHub | Role |
|---|---|---|---|
| Limjoco, Gene Kenneth V. | `25-06773` | [kenn-kanekiii](https://github.com/kenn-kanekiii) | Data logging, file persistence, and the **Log Entry screen**. Methods: `logSpeciesSighting()`, `logCoralHealth()`, `logDebris()`, `validateEntry()`, `getAllEntries()`, and `FileHandler.save()` / `load()`. The screen has an entry type choice, site quick-fill presets, the coral bleaching rubric, input fields, a Submit button, error and success toast messages, and a list of recent entries. |
| Novio, Jann Aldred A. | `25-03612` | [dredeu](https://github.com/dredeu) | Alerts, weather integration, revisit scheduling, and the **Alerts screen**. Methods: `checkSeverity()`, `triggerAlert()`, `checkSeasonalAlerts()`, `checkWeatherWarnings()`, and the `WeatherService` / `RevisitScheduler` / `VisitPlanner` methods. The screen has a list of high-severity alerts with revisit schedules, an alert banner, a seasonal alerts section, and a weather and sea-condition section with a location selector and refresh button. |
| Moren, Kylle P. | `25-06751` | [Kylle55](https://github.com/Kylle55) | Reports, main window, and the **Home dashboard**. Methods: `filterEntries()`, `analyzeData()`, `exportReport()`, `main()`, and `showMenu()`. The Reports screen has filters, a summary, a coral bleaching bar chart, a results list, and TXT, CSV, or JSON export. She also connects the four screens in the main window and builds the Home dashboard. |

### Development Schedule

| Week | Activity | Expected Output |
|---|---|---|
| 1 | Planning and requirements, SDG 14 alignment, and system proposal preparation | Approved Project Proposal and program flowchart |
| 2 | System and class design of the abstract `Entry` class, subclasses, and validation rules | Class/UML Diagram and domain models |
| 3 | Initial coding and implementation of local file persistence in `FileHandler` (`marilog-data.txt`) | Basic classes and persistent saving/reloading of records |
| 4–5 | Feature development: severity alerts, seasonal notices, `RevisitScheduler`, Open-Meteo API integration, and `ReportService` exports | Working backend features and live marine weather warnings |
| 6 | OOP implementation and full Java Swing GUI (`Main`, `Gui`, `HomeScreen`, `LogScreen`, `AlertScreen`, `AlertsScreenUI`, `ReportsScreen`) | Completed OOP features and four-screen desktop application |
| 7 | Testing, debugging, and exception handling verification | Tested application |
| 8 | Documentation, repository cleanup, and final presentation | Final project deliverables |

## 9. OOP Concepts Demonstrated

| OOP Concept | How It Was Used |
|---|---|
| **Classes and Objects** | Every logged observation is an object of an entry class (`SpeciesEntry`, `CoralEntry`, `DebrisEntry` in `Entry.java`). The program also includes `DataLogger`, `FileHandler`, `AlertScreen`, `AlertsScreenUI`, `Alert`, `WeatherService`, `RevisitScheduler`, `VisitPlanner`, `ReportService`, `Main`, `Gui`, `HomeScreen`, `LogScreen`, `ReportsScreen`, `GreetingHero`, `WeatherIcon`, and `Fonts`. |
| **Methods** | Each job in the program is its own method, such as `logSpeciesSighting()`, `logCoralHealth()`, `logDebris()`, `validateEntry()`, `checkSeverity()`, `triggerAlert()`, `checkSeasonalAlerts()`, `checkWeatherWarnings()`, `filterEntries()`, `analyzeData()`, and `exportReport()`. |
| **Encapsulation** | The attributes of `Entry` and its child classes are private and are accessed through getters and setters. The list of entries is kept private inside `DataLogger`, and other classes access it only through `getAllEntries()`, which returns a defensive copy. |
| **Inheritance** | `Entry` is the parent class with the shared attributes (`id`, `location`, `latitude`, `longitude`, `date`, `severity`). `SpeciesEntry`, `CoralEntry`, and `DebrisEntry` extend it and add their own attributes. Similarly, the screen classes extend the base `Screen` abstraction. |
| **Polymorphism** | Each child class overrides `getType()`, `isHighSeverity()`, and `getSummary()` with its own rules (for example, coral is high severity above 70% bleaching, while debris is high severity at 50 or more). One loop over a list of `Entry` objects checks and summarizes every type of entry. |
| **Abstraction** | `Entry` is an abstract class that declares `getType()`, `isHighSeverity()`, and `getSummary()` without a body, letting each child class define how they work. `Screen` abstracts the screen layout methods, and `Gui.Host` decouples the UI screens from `Main`. |
| **Exception Handling** | `try-catch` is used for `NumberFormatException` when a user types invalid numbers or coordinates, `DateTimeParseException` for malformed dates, `IOException` when saving or exporting a report to a file, and HTTP/network errors when querying Open-Meteo. The app shows clear toast messages instead of crashing. |
| **Array/Data Handling** | An `ArrayList` of `Entry` objects stores all logged entries, and `ArrayList` of `Alert` and `String` objects holds alerts and warnings. `HashMap`, `LinkedHashMap`, and `HashSet` are used for station coordinates, weather caching, debris totals, and counting unique sites. |

### Implemented Files & Classes

| File / Class | Purpose | Main Attributes | Main Methods |
|---|---|---|---|
| `Main.java` | Main application window (`JFrame`) and entry point; manages screen navigation, header, bottom navigation bar, and alert badge | `logger`, `alerts`, `cards`, `body`, `toast`, `nav`, `screens` | `main()`, `showMenu()`, `bottomNav()`, `go()`, `entryLogged()`, `updateBadge()` |
| `Entry.java` (`Entry`, `SpeciesEntry`, `CoralEntry`, `DebrisEntry`) | Abstract parent class and specialized observation subclasses for marine species, coral bleaching, and coastal debris | `id`, `location`, `latitude`, `longitude`, `date`, `severity`, `speciesName`, `count`, `bleachingPercent`, `debrisType`, `concentration` | `getType()`, `isHighSeverity()`, `getSummary()`, getters and setters |
| `LogScreen.java` (`LogScreen` & `DataLogger`) | Validates, logs, and displays observation entries with reef presets and bleaching rubric | `entries` (`ArrayList<Entry>`), `loaded` | `logSpeciesSighting()`, `logCoralHealth()`, `logDebris()`, `validateEntry()`, `getAllEntries()` |
| `FileHandler.java` | Saves entries to `marilog-data.txt` and reloads them on startup | `FILE` (`marilog-data.txt`) | `save()`, `load()` |
| `AlertScreen.java` & `AlertsScreenUI.java` | Checks entry severity, triggers alerts, displays seasonal and weather warnings, and fetches Open-Meteo marine data | `alertHistory`, `RULES`, `HEAT_WAVE_TEMP`, `ROUGH_SEA_WAVE`, `weather` | `checkSeverity()`, `triggerAlert()`, `checkSeasonalAlerts()`, `checkWeatherWarnings()`, `getSeaTemperature()`, `getWaveHeight()` |
| `RevisitScheduler.java` & `VisitPlanner.java` | Calculates follow-up revisit dates and post-event checks by severity | Revisit day rules (7, 14, 21, 30, and 105 days) | `getRevisitDays()`, `getFollowUpDays()`, `getNextRevisitDate()`, `getScheduleText()` |
| `ReportService.java` & `ReportsScreen.java` | Filters entries, computes summaries, renders the bleaching bar chart, and exports reports to TXT, CSV, or JSON | `Analysis` (`averageBleaching`, `totalSightings`, `mostCommonDebris`) | `filterEntries()`, `analyzeData()`, `exportReport()`, `toTxt()`, `toCsv()`, `toJson()` |
| `Gui.java`, `HomeScreen.java`, `GreetingHero.java`, `WeatherIcon.java`, `Fonts.java` | Builds the shared Swing UI components, Home dashboard, custom Montserrat font loader, and toast banners | `HomeScreen`, `GreetingHero`, `WeatherIcon`, `Fonts`, `Sites.ALL` | `build()`, `refresh()`, `submit()`, `fillResults()`, `doExport()` |

## 10. Instructions for Running the Program

### Requirements

- **JDK 11 or newer.** Check with `java -version` and `javac -version`.
- An **internet connection** for live sea surface temperature and wave height (the rest of the app works completely offline).
- The **`images` folder** (`MariLog Header.png` and `weather icon.png`) and **`fonts` folder** (`Montserrat-Bold.ttf` and `Montserrat-Regular.ttf`) inside the `MariLog/` directory. Keep both folders next to the `.java` files so they load properly at startup.

### Run from the terminal

1. Clone the repository and go into the `MariLog` folder that contains `Main.java`:
   ```bash
   git clone [https://github.com/kenn-kanekiii/Team-Ryzza-Repository.git](https://github.com/kenn-kanekiii/Team-Ryzza-Repository.git)
   cd Team-Ryzza-Repository/MariLog
   ```
2. Compile all the Java files:
   ```bash
   javac *.java
   ```
3. Run the app:
   ```bash
   java Main
   ```

### Run from an IDE (VS Code, IntelliJ, or Eclipse)

1. Open the `MariLog` folder (or repository root) as a Java project.
2. Make sure the `images` and `fonts` folders are on the classpath (keep them in the same working directory as the `.java` source files or mark them as resource folders).
3. Run `Main.java`.

### Try it out

1. On the **Log** screen, choose **Coral**, click a reef preset (for example, Anilao Cove), set the bleaching slider to **85%**, and press **Submit**.
2. A red high-severity alert banner appears, the badge on the **Alerts** tab goes up, and the revisit schedule shows a **7-day revisit** and a **105-day post-event check**.
3. Open **Alerts** to see the active alert, seasonal marine notices, and sea-condition warnings (press Refresh to fetch live weather data).
4. Open **Reports**, filter by type, pick **CSV**, and press **Export**. The file `marilog-report.csv` is saved in the folder where you ran the app.

### Where the files go

| File | What it is |
|---|---|
| `marilog-data.txt` | Saved entries, created the first time you log one and loaded on every start (in the `MariLog/` folder where you run the app) |
| `marilog-report.txt`, `.csv`, or `.json` | The exported report file |

### Troubleshooting

- **`Could not find or load main class Main`**: run `java Main` from inside the `MariLog/` folder that holds the compiled `.class` files.
- **Error or blank window right at startup**: the `images` or `fonts` folder is missing or not in the working directory/classpath.
- **"Weather data unavailable"**: there is no internet connection, or Open-Meteo has no ocean data for those coordinates.

## 11. Sample Screenshots

| Screen | Screenshot |
|---|---|
| Home dashboard | ![Home screen](screenshots/home.png) |
| Log screen (coral entry with the bleaching rubric) | ![Log screen](screenshots/log.png) |
| High-severity alert banner | ![Alert banner](screenshots/alert-banner.png) |
| Alerts screen (seasonal and weather warnings) | ![Alerts screen](screenshots/alerts.png) |
| Reports screen (summary, bleaching chart, export) | ![Reports screen](screenshots/reports.png) |

## 12. Known Limitations

- The system is a desktop application with a fixed `390 × 720` Java Swing window, so there is no mobile or web version.
- Records are saved locally in a plain text file (`marilog-data.txt`) and are not automatically shared between devices.
- The system has no user accounts, and users cannot yet edit or delete existing records within the application.
- The accuracy of observations depends on the information entered by users (with coral bleaching estimated visually using the built-in rubric), and photo attachments are not supported.
- Map presets currently focus on Batangas Province, and severity thresholds (`> 70%` coral bleaching and `>= 50` debris per 100 m²) are fixed in code.
- An internet connection is needed to retrieve live weather data, which may not be available for all coordinates.
- Weather warnings and seasonal notices use sample values for demonstration and early-warning purposes only and should not be treated as official maritime advisories.
- The date filter matches one exact date rather than a date range, the bar chart visualizes coral bleaching percentages only, and revisit schedules apply specifically to coral and debris observations.

## 13. Future Improvements

- Let users edit and delete saved records directly within the application.
- Add user authentication and an online database or cloud sync so records can be shared across devices and researchers.
- Build mobile and web versions alongside the desktop client, with support for photo attachments on field observations.
- Expand date filtering to support month and custom date ranges, and add charts for species counts and debris trends.
- Replace the sample seasonal dates and weather thresholds with live, official advisories from marine and meteorological agencies (such as BFAR and PAGASA).

## 14. Project Contributors

**Team Ryzza (Team 6)** — CS-2104  
Bachelor of Science in Computer Science · College of Informatics and Computing Sciences  
Batangas State University – The National Engineering University (Alangilan Campus)

- **Gene Kenneth V. Limjoco** (`25-06773`) — [@kenn-kanekiii](https://github.com/kenn-kanekiii)
- **Jann Aldred A. Novio** (`25-03612`) — [@dredeu](https://github.com/dredeu)
- **Kylle P. Moren** (`25-06751`) — [@Kylle55](https://github.com/Kylle55)

**Repository:** [https://github.com/kenn-kanekiii/Team-Ryzza-Repository](https://github.com/kenn-kanekiii/Team-Ryzza-Repository)
