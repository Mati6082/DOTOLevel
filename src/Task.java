import java.time.Duration;
import java.time.Instant;

public class Task {
    final private int UUID;
    private String taskName;
    private String description;
    private Priority priority;
    private Instant deadline;
    private TaskStatus status;
    private Category category;
    private int skipCount;
    private CountingPoints countingPoints;

    public Task(int UUID, String taskName, String description, Priority priority, Instant deadline, TaskStatus status, Category category, int skipCount, CountingPoints countingPoints) {
        this.UUID = UUID;
        this.taskName = taskName;
        this.description = description;
        this.priority = priority;
        this.deadline = deadline;
        this.status = status;
        this.category = category;
        this.skipCount = skipCount;
        this.countingPoints = countingPoints;
    }

    public int getId() {
        return UUID;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(UUID);
    }

    public String getTaskName() {
        return taskName;
    }

    public String getDescription() {
        return description;
    }

    public Priority getPriority() {
        return priority;
    }

    public Priority getEffectivePriority(Instant now) {
        if (deadline == null) {
            return priority;
        }

        if (deadline.isBefore(now)) {
            return Priority.URGENT;
        }

        Duration remaining = Duration.between(now, deadline);

        if (remaining.toMinutes() < 15) {
            return Priority.URGENT;
        }

        return priority;
    }

    public Instant getDeadline() {
        return deadline;
    }

    public TaskStatus getTaskStatus() {
        return status;
    }

    public Category getCategory() {
        return category;
    }

    public int getSkipCount() {
        return skipCount;
    }

    public void rename(String newName) {
        taskName = newName;
    }

    public void changeDescription(String newDescription) {
        description = newDescription;
    }

    public void changePriority(Priority newPriority) {
        priority = newPriority;
    }

    public void changeCategory(Category newCategory) {
        category = newCategory;
    }

    public boolean isOverdue(Instant now) {
        return deadline != null && deadline.isBefore(now);
    }

    public Duration getTimeRemainning(Instant now) {
        if (deadline == null) {
            return null;
        }

        return Duration.between(now, deadline);
    }

    public void postpone(Instant newDeadline) {
        deadline = newDeadline;
    }

    public int calculatePoints(User user) {
        setCountingPoints(user);
        if (this.countingPoints == null) {
            this.countingPoints = new CountingPointsNormal();
        }
        return this.countingPoints.countingPoints(this);
    }

    public void setCountingPoints (User user) {
        int completed = 0;
        int abandoned = 0;

        for (UserHistoryEntry userHistoryEntry : user.getHistory()) {
            if (userHistoryEntry.taskSnapshot().categoryName().equals(this.category.getName())) {
                if (userHistoryEntry.eventType() == UserEventType.TASK_ABANDONED) {
                    abandoned++;
                } else if (userHistoryEntry.eventType() == UserEventType.TASK_COMPLETED) {
                    completed++;
                }
            }
        }

        if (completed+abandoned == 0) {
            countingPoints = new CountingPointsNormal();
            return;
        }
        double ratio = (double) completed/(double) (abandoned+completed);
        if (ratio < 0.5) {
            countingPoints = new CountingPointsToBuild();
        } else if (ratio < 0.8) {
            countingPoints = new CountingPointsNormal();
        } else {
            countingPoints = new CountingPointsBuilt();
        }
    }


    public void markFinished() {
        status = TaskStatus.COMPLETED;
    }

    public void markAbandoned() {
        status = TaskStatus.ABANDONED;
    }

    public void onCompletion(Instant now) {

    }

    public void onExpiration(Instant now) {

    }
}
