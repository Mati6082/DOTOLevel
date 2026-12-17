import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public class Task {
    final private UUID taskID;
    private String taskName;
    private String description;
    private Priority priority;
    private Instant deadline;
    private TaskStatus status;
    private Category category;
    private int skipCount;

    public Task(String taskName, String description, Priority priority, Instant deadline, TaskStatus status, Category category, int skipCount) {
        this.taskID = UUID.randomUUID();
        this.taskName = taskName;
        this.description = description;
        this.priority = priority;
        this.deadline = deadline;
        this.status = status;
        this.category = category;
        this.skipCount = skipCount;
    }

    public UUID getId() {
        return taskID;
    }

    @Override
    public int hashCode() {
        return taskID.hashCode();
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

    public TaskStatus getStatus() {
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

//    public int calculateExperience(Instant now) {
//
//    }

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
