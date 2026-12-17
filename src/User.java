import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

public class User {
    private String username;
    private int expirience = 0;
    private int level = 1;
    private int streak = 0;
    private LocalDate lastStreakDate;
    private final Set<Task> tasks = new HashSet<>();
    private final List<UserHistoryEntry> history = new ArrayList<>();

    public User(String username) {
        Objects.requireNonNull(username, "Username cannot be null");
        String trimmed = username.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be blank");
        }
        this.username = trimmed;
    }

    public String getUsername() {
        return username;
    }

    public void changeUsername(String newUsername, Instant now) {
        Objects.requireNonNull(newUsername, "New username cannot be null");
        Objects.requireNonNull(now, "Timestamp cannot be null");

        String trimmedUsername = newUsername.trim();
        if (trimmedUsername.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be blank");
        }

        if (trimmedUsername.equals(this.username)) {
            return;
        }

        String oldUsername = this.username;

        recordHistory(UserHistoryEntry.of(
                UserEventType.USERNAME_CHANGED,
                now,
                "Zmieniono nazwę użytkownika z '" + oldUsername + "' na '" + trimmedUsername + "'"
        ));

        this.username = trimmedUsername;
    }

    public int getExpirience() {
        return expirience;
    }

    public int getLevel() {
        return level;
    }

    public int getEffectiveStreak(LocalDate today) {
        Objects.requireNonNull(today, "Today date cannot be null");

        if (lastStreakDate == null || today.isAfter(lastStreakDate.plusDays(1))) {
            return 0;
        }
        return streak;
    }

    public Set<Task> getTasks() {
        return Collections.unmodifiableSet(tasks);
    }

    //TODO getOverdueTasks

    //TODO getTasksSortedByEffectivePriority


    public List<UserHistoryEntry> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public List<UserHistoryEntry> getHistoryForTask(UUID taskId) {
        Objects.requireNonNull(taskId, "Task ID cannot be null");

        return history.stream()
                .filter(entry -> entry.snapshot()
                        .map(snapshot -> snapshot.taskId().equals(taskId))
                        .orElse(false))
                .toList();
    }


    /**
     * Oblicza skuteczność użytkownika jako stosunek ukończonych zadań do wszystkich
     * zadań zakończonych rozstrzygnięciem (ukończonych lub porzuconych).
     * Zdarzenia neutralne (np. usunięcie lub przesunięcie zadania) są pomijane.
     *
     * @return współczynnik ukończenia z przedziału {@code 0.0} do {@code 1.0}
     *         (np. {@code 0.75} oznacza 75% skuteczności) lub {@code 0.0}
     *         gdy brak jeszcze zadań ukończonych lub porzuconych
     */
    public double getCompletionRate() {
        long completed = 0;
        long abandoned = 0;

        for (UserHistoryEntry entry : history) {
            if (entry.eventType() == UserEventType.TASK_COMPLETED) {
                completed++;
            } else if (entry.eventType() == UserEventType.TASK_ABANDONED) {
                abandoned++;
            }
        }

        long totalFinished = completed + abandoned;
        if (totalFinished == 0) {
            return 0.0;
        }

        return (double) completed / totalFinished;
    }

    public void addTask(Task task, Instant now) {
        Objects.requireNonNull(task, "Task cannot be null");
        Objects.requireNonNull(now, "Timestamp cannot be null");

        //TODO walidacja statusu (PENDING), deadline (czy nie z przeszłości), kategorii (czy istnieje taka kategoria), historii (zadanie o tam id nie moze wczesniej tam wystepowac)


        if (tasks.contains(task) || !getHistoryForTask(task.getId()).isEmpty()) {
            throw new IllegalArgumentException("Task with ID " + task.getId() + " already exists or was previously recorded");
        }

        recordHistory(UserHistoryEntry.of(
                        task,
                        UserEventType.TASK_CREATED,
                        now,
                        "Utworzono zadanie: " + task.getTaskName()
                )
        );

        tasks.add(task);
    }

    public void removeTask(UUID taskId, Instant now) {
        Objects.requireNonNull(taskId, "Task ID cannot be null");
        Objects.requireNonNull(now, "Timestamp cannot be null");

        Task task = findOwnedTask(taskId);

        recordHistory(UserHistoryEntry.of(
                task,
                UserEventType.TASK_REMOVED,
                now,
                "Usunięto zadanie: " + task.getTaskName()
        ));

        tasks.remove(task);
    }

    //TODO postponeTask

    //TODO completeTask

    //TODO abandonTask

    public int getExpirienceForNextLevel() {
        return 0; //TODO algorytm poziomowania
    }

    private void recordHistory(UserHistoryEntry entry) {
        Objects.requireNonNull(entry, "History entry cannot be null");

        if (!history.isEmpty()) {
            Instant lastTimestamp = history.getLast().occurredAt();
            if (entry.occurredAt().isBefore(lastTimestamp)) {
                throw new IllegalArgumentException(
                        "History entry timestamp (" + entry.occurredAt() + ") cannot precede last recorded event (" + lastTimestamp + ")"
                );
            }
        }

        history.add(entry);
    }

    private void updateStreak(LocalDate completionDate) {
        Objects.requireNonNull(completionDate, "Completion date cannot be null");

        if (lastStreakDate != null && completionDate.isBefore(lastStreakDate)) {
            throw new IllegalArgumentException(
                    "Completion date (" + completionDate + ") cannot precede last streak date (" + lastStreakDate + ")"
            );
        }

        if (completionDate.equals(lastStreakDate)) {
            return;
        }

        if (lastStreakDate != null && completionDate.equals(lastStreakDate.plusDays(1))) {
            streak++;
        } else {
            streak = 1;
        }

        lastStreakDate = completionDate;
    }

    private void addExpirience(int amount, Instant now) {
        if (amount < 0) {
            throw new IllegalArgumentException("Expirience amount cannot be negative");
        }
        this.expirience += amount;

        while (this.expirience >= getExpirienceForNextLevel()) {
            levelUp(now);
        }
    }

    private void levelUp(Instant now) {
        this.level++;
        recordHistory(UserHistoryEntry.of(
                UserEventType.LEVEL_UP,
                now,
                "Awans na poziom " + this.level
        ));
    }

    private Task findOwnedTask(UUID taskId) {
        Objects.requireNonNull(taskId, "Task ID cannot be null");
        return tasks.stream()
                .filter(task -> task.getId().equals(taskId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Task not found for user: " + taskId));
    }
}
