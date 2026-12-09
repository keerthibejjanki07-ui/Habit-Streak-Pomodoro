import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class HabitStreakPomodoro {

    private static final String DATA_FILE = "habits.txt";

    // --- 1. Milestone Badge Logic ---
    private static class BadgeManager {
        private static final int[] MILESTONE_DAYS = {3, 7, 14, 30};
        private static final String[] MILESTONE_NAMES = {
            "3-Day Spark",
            "7-Day Warrior",
            "14-Day Streak",
            "30-Day Legend"
        };

        static List<String> checkUnlockedBadges(int currentStreak, List<String> existingBadges) {
            List<String> newlyUnlocked = new ArrayList<>();
            for (int i = 0; i < MILESTONE_DAYS.length; i++) {
                if (currentStreak >= MILESTONE_DAYS[i] && !existingBadges.contains(MILESTONE_NAMES[i])) {
                    existingBadges.add(MILESTONE_NAMES[i]);
                    newlyUnlocked.add(MILESTONE_NAMES[i]);
                }
            }
            return newlyUnlocked;
        }
    }

    // --- 2. Habit Model & Streak Logic ---
    private static class Habit {
        String name;
        int currentStreak;
        int bestStreak;
        LocalDate lastCompleted;
        List<String> badges;

        Habit(String name, int currentStreak, int bestStreak, LocalDate lastCompleted, List<String> badges) {
            this.name = name;
            this.currentStreak = currentStreak;
            this.bestStreak = bestStreak;
            this.lastCompleted = lastCompleted;
            this.badges = new ArrayList<>(badges);
        }

        List<String> markDoneToday() {
            LocalDate today = LocalDate.now();
            if (today.equals(lastCompleted)) {
                return Collections.emptyList();
            }

            if (lastCompleted != null && lastCompleted.plusDays(1).equals(today)) {
                currentStreak++;
            } else {
                currentStreak = 1;
            }

            if (currentStreak > bestStreak) {
                bestStreak = currentStreak;
            }
            lastCompleted = today;

            return BadgeManager.checkUnlockedBadges(currentStreak, badges);
        }
    }

    // --- 3. File Storage (habits.txt) ---
    private static class HabitStorage {
        static void save(List<Habit> habits) {
            try (PrintWriter out = new PrintWriter(new FileWriter(DATA_FILE))) {
                for (Habit h : habits) {
                    String dateStr = (h.lastCompleted == null) ? "NULL" : h.lastCompleted.toString();
                    String badgesStr = h.badges.isEmpty() ? "NONE" : String.join(",", h.badges);
                    out.println(h.name + "|" + h.currentStreak + "|" + h.bestStreak + "|" + dateStr + "|" + badgesStr);
                }
            } catch (IOException e) {
                System.out.println("Error saving to " + DATA_FILE + ": " + e.getMessage());
            }
        }

        static List<Habit> load() {
            List<Habit> loaded = new ArrayList<>();
            File file = new File(DATA_FILE);
            if (!file.exists()) {
                return loaded;
            }

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    String[] parts = line.split("\\|");
                    if (parts.length < 4) {
                        System.out.println("Skipping malformed line: " + line);
                        continue;
                    }

                    try {
                        String name = parts[0].trim();
                        int current = Integer.parseInt(parts[1].trim());
                        int best = Integer.parseInt(parts[2].trim());
                        LocalDate date = "NULL".equalsIgnoreCase(parts[3].trim())
                                ? null
                                : LocalDate.parse(parts[3].trim());

                        List<String> badges = new ArrayList<>();
                        if (parts.length >= 5 && !"NONE".equalsIgnoreCase(parts[4].trim())) {
                            for (String b : parts[4].split(",")) {
                                String cleanBadge = b.trim();
                                if (!cleanBadge.isEmpty()) {
                                    badges.add(cleanBadge);
                                }
                            }
                        }
                        BadgeManager.checkUnlockedBadges(current, badges);
                        loaded.add(new Habit(name, current, best, date, badges));
                    } catch (Exception badLineEx) {
                        System.out.println("Skipping corrupted record: " + line);
                    }
                }
            } catch (IOException e) {
                System.out.println("Error reading " + DATA_FILE + ": " + e.getMessage());
            }
            return loaded;
        }
    }

    // --- 4. Focus Pomodoro Timer ---
    private static class PomodoroTimer {
        private int focusMinutes = 25;
        private int breakMinutes = 5;
        private int remainingSeconds = 25 * 60;
        private boolean isBreak = false;
        private boolean running = false;

        void start() {
            running = true;
            System.out.println((isBreak ? "Break" : "Focus") + " timer started.");
        }

        void pause() {
            running = false;
            System.out.println("Timer paused at " + formatTime() + ".");
        }

        void reset() {
            running = false;
            remainingSeconds = (isBreak ? breakMinutes : focusMinutes) * 60;
            System.out.println("Timer reset to " + formatTime() + ".");
        }

        void switchMode() {
            running = false;
            isBreak = !isBreak;
            remainingSeconds = (isBreak ? breakMinutes : focusMinutes) * 60;
            System.out.println("Switched to " + (isBreak ? "Break (" + breakMinutes + "m)" : "Focus (" + focusMinutes + "m)") + ".");
        }

        void setCustomDurations(int focusMin, int breakMin) {
            this.focusMinutes = focusMin;
            this.breakMinutes = breakMin;
            reset();
        }

        void simulateCountdown(Scanner scanner, int secondsToRun) {
            running = true;
            int ticks = Math.min(secondsToRun, remainingSeconds);
            System.out.println("Running " + (isBreak ? "Break" : "Focus") + " countdown (" + ticks + "s demo step)...");
            for (int i = 0; i < ticks; i++) {
                System.out.println("  [" + (isBreak ? "BREAK" : "FOCUS") + "] " + formatTime());
                remainingSeconds--;
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            running = false;
            if (remainingSeconds == 0) {
                System.out.println("Session finished! Switching mode...");
                switchMode();
            } else {
                System.out.println("Demo tick finished. Remaining: " + formatTime() + " (use Pause/Reset/Switch anytime).");
            }
        }

        String formatTime() {
            int mins = remainingSeconds / 60;
            int secs = remainingSeconds % 60;
            return String.format("%02d:%02d", mins, secs);
        }

        void printStatus() {
            System.out.println("\n--- Pomodoro Timer ---");
            System.out.println("Mode      : " + (isBreak ? "Break" : "Focus"));
            System.out.println("Remaining : " + formatTime());
            System.out.println("State     : " + (running ? "Running" : "Paused/Idle"));
            System.out.println("1. Start / Run countdown (enter seconds, e.g. 5 for quick demo)");
            System.out.println("2. Pause");
            System.out.println("3. Reset");
            System.out.println("4. Switch Focus / Break");
            System.out.println("5. Set custom Focus/Break minutes");
            System.out.println("0. Back to main menu");
        }
    }

    // --- Main Application ---
    public static void main(String[] args) {
        List<Habit> habits = HabitStorage.load();
        PomodoroTimer timer = new PomodoroTimer();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== HABIT STREAK & FOCUS POMODORO COMPANION ===");
            System.out.println("1. Add Habit");
            System.out.println("2. Mark Habit Completed Today (" + LocalDate.now() + ")");
            System.out.println("3. View Habits, Streaks & Badges");
            System.out.println("4. Focus Pomodoro Timer (" + timer.formatTime() + ")");
            System.out.println("5. Save & Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    System.out.print("Enter habit (e.g., Code 1 hour, Read 10 pages): ");
                    String name = scanner.nextLine().trim();
                    if (name.isEmpty()) {
                        System.out.println("Habit name cannot be empty.");
                    } else {
                        habits.add(new Habit(name, 0, 0, null, new ArrayList<>()));
                        HabitStorage.save(habits);
                        System.out.println("Added habit: " + name);
                    }
                }
                case "2" -> {
                    if (habits.isEmpty()) {
                        System.out.println("No habits yet. Add one first.");
                        break;
                    }
                    printHabits(habits);
                    System.out.print("Select habit number to mark done today: ");
                    int idx = readInt(scanner) - 1;
                    if (idx < 0 || idx >= habits.size()) {
                        System.out.println("Invalid selection.");
                        break;
                    }
                    Habit h = habits.get(idx);
                    LocalDate before = h.lastCompleted;
                    List<String> unlocked = h.markDoneToday();
                    if (LocalDate.now().equals(before)) {
                        System.out.println("'" + h.name + "' is already marked completed today. Current streak: " + h.currentStreak);
                    } else {
                        HabitStorage.save(habits);
                        System.out.println("Completed '" + h.name + "'! Streak: " + h.currentStreak + " (Best: " + h.bestStreak + ")");
                        for (String badge : unlocked) {
                            System.out.println("  [NEW BADGE UNLOCKED] " + badge + "!");
                        }
                    }
                }
                case "3" -> printHabits(habits);
                case "4" -> runTimerMenu(scanner, timer);
                case "5" -> {
                    HabitStorage.save(habits);
                    System.out.println("Saved to " + DATA_FILE + ". Exiting.");
                    scanner.close();
                    return;
                }
                default -> System.out.println("Please enter a number from 1 to 5.");
            }
        }
    }

    private static void printHabits(List<Habit> habits) {
        if (habits.isEmpty()) {
            System.out.println("No habits tracked yet.");
            return;
        }
        System.out.println("\n--- Habits ---");
        for (int i = 0; i < habits.size(); i++) {
            Habit h = habits.get(i);
            String last = (h.lastCompleted == null) ? "Never" : h.lastCompleted.toString();
            String badgeList = h.badges.isEmpty() ? "None yet" : String.join(", ", h.badges);
            System.out.printf("%d. %s | Streak: %d (Best: %d) | Last: %s | Badges: %s%n",
                    i + 1, h.name, h.currentStreak, h.bestStreak, last, badgeList);
        }
    }

    private static void runTimerMenu(Scanner scanner, PomodoroTimer timer) {
        while (true) {
            timer.printStatus();
            System.out.print("Timer option: ");
            String opt = scanner.nextLine().trim();
            switch (opt) {
                case "1" -> {
                    timer.start();
                    System.out.print("How many seconds to tick in this demo (e.g., 5)? ");
                    int secs = readInt(scanner);
                    if (secs > 0) {
                        timer.simulateCountdown(scanner, secs);
                    } else {
                        System.out.println("Enter a positive number of seconds.");
                    }
                }
                case "2" -> timer.pause();
                case "3" -> timer.reset();
                case "4" -> timer.switchMode();
                case "5" -> {
                    System.out.print("Focus minutes: ");
                    int f = readInt(scanner);
                    System.out.print("Break minutes: ");
                    int b = readInt(scanner);
                    if (f > 0 && b > 0) {
                        timer.setCustomDurations(f, b);
                    } else {
                        System.out.println("Minutes must be greater than 0.");
                    }
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Invalid timer option.");
            }
        }
    }

    private static int readInt(Scanner scanner) {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}