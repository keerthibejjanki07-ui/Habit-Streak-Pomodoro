# Habit Streak & Focus Pomodoro Companion

A lightweight, menu-driven Java console application that brings daily habit tracking and Pomodoro-style focus sessions together in one place. It helps users build consistency by tracking consecutive-day streaks, recording personal bests, and unlocking milestone badges.

## Features

### Habit Tracking
- Add personal habits, such as `Code 1 hour` or `Read 10 pages`.
- Mark a habit as completed for the current day.
- Prevents the same habit from being counted more than once on the same day.
- Tracks the current streak, best streak, and last completion date.
- Resets the current streak to 1 when a day is missed and the habit is completed again.

### Milestone Badges
Badges are awarded automatically when a habit reaches these streak milestones:

| Streak | Badge |
|---:|---|
| 3 days | 3-Day Spark |
| 7 days | 7-Day Warrior |
| 14 days | 14-Day Streak |
| 30 days | 30-Day Legend |

Previously earned badges are retained and are not awarded repeatedly.

### Pomodoro Focus Timer
- Default focus session: **25 minutes**
- Default break session: **5 minutes**
- Start a countdown for a selected number of seconds (useful for quick demonstrations).
- Pause and reset the timer.
- Switch between Focus and Break modes.
- Set custom focus and break durations.

### Local File Persistence
- Habit data is stored locally in `habits.txt`.
- Saved habits are loaded automatically when the application starts.
- The application handles a missing data file and skips malformed or invalid records rather than stopping the entire load operation.

## Technology Stack

- **Language:** Java
- **Date handling:** `java.time.LocalDate`
- **File handling:** `java.io`
- **Collections and input:** `java.util` (`List`, `ArrayList`, `Scanner`, etc.)
- **Storage:** Local text file (`habits.txt`)
- **Editor used:** Visual Studio Code

No external libraries, database, account, or internet connection is required to run the application.

## Project Structure

```text
HabitStreakPomodoro/
├── HabitStreakPomodoro.java
├── Habit-Streak-Pomodoro-Documentation.docx
├── Habit-Streak-and-Focus-Pomodoro.pptx
├── README.md
└── habits.txt                 # Generated when habit data is saved
```

The application logic is kept in a single Java source file. Its main components are:

| Component | Responsibility |
|---|---|
| `HabitStreakPomodoro` | Main menu, user input, and application flow |
| `Habit` | Stores habit details and calculates streaks |
| `BadgeManager` | Checks and awards streak milestone badges |
| `HabitStorage` | Saves and loads habit records from `habits.txt` |
| `PomodoroTimer` | Manages focus/break timer state and controls |

The supporting components are implemented as static inner classes inside `HabitStreakPomodoro.java`.

## Requirements

- Java Development Kit (JDK) installed.
- A terminal or command prompt.
- Visual Studio Code or any text editor (optional).

The source uses modern switch-arrow syntax, so use **JDK 14 or later**. The project documentation was prepared using Java SE / JDK 25.

Check your Java installation:

```bash
java -version
javac -version
```

## How to Compile and Run

1. Clone the repository:

   ```bash
   git clone <repository-url>
   ```

2. Open the project folder in a terminal.

3. Compile the source file:

   ```bash
   javac HabitStreakPomodoro.java
   ```

4. Run the application:

   ```bash
   java HabitStreakPomodoro
   ```

## Using the Application

The main menu provides these options:

| Option | Action |
|---:|---|
| 1 | Add a habit |
| 2 | Mark a habit as completed today |
| 3 | View habits, current/best streaks, last completion dates, and badges |
| 4 | Open the Pomodoro timer menu |
| 5 | Save all habit data and exit |

### Pomodoro Timer Menu

| Option | Action |
|---:|---|
| 1 | Start/run a countdown step |
| 2 | Pause the timer |
| 3 | Reset the current mode's timer |
| 4 | Switch between Focus and Break |
| 5 | Set custom focus and break durations |
| 0 | Return to the main menu |

For a quick demonstration, choose the countdown option and enter a small number of seconds, such as `5`.

## Data Storage Format

The application creates and uses `habits.txt` in the working directory. Each habit is stored on a separate line using pipe-separated fields:

```text
HabitName|CurrentStreak|BestStreak|LastCompletedDate|CommaSeparatedBadges
```

Example:

```text
Code 1 hour|7|7|2026-12-01|3-Day Spark,7-Day Warrior
Read 10 pages|2|5|2026-11-28|3-Day Spark
Solve LeetCode|0|0|NULL|NONE
```

- `HabitName`: Name of the habit.
- `CurrentStreak`: Current consecutive-day streak.
- `BestStreak`: Highest streak achieved.
- `LastCompletedDate`: Last completion date in `YYYY-MM-DD` format, or `NULL`.
- `CommaSeparatedBadges`: Earned badges, or `NONE` if no badge has been unlocked.

**Note:** `habits.txt` is generated at runtime when the application saves data. It does not need to be created manually.

## Future Enhancements

Potential improvements include:

- A desktop graphical interface using JavaFX or Swing.
- A streak-freeze option for occasional missed days.
- Weekly progress summaries and CSV export.
- Sound notifications when focus or break sessions finish.

## Project Type

Java Programming Mini-Project

---

If you find this project useful, feel free to explore the source code and adapt it for your own productivity workflow.
