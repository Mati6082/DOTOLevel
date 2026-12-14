import java.util.Objects;
import java.time.Instant;
import java.util.UUID;

public record TaskSnapshot (
    UUID taskId,
    String taskName,
    String description,
    String categoryName,
    Priority priority,
    TaskStatus status,
    Instant deadline,
    int skipCount
)

{
    public static TaskSnapshot from(Task task) {
        Objects.requireNonNull(task, "taks must not be null");

        return new TaskSnapshot(
                task.getId(),
                task.getTaskName(),
                task.getDescription(),
                task.getCategory().getName(),
                task.getPriority(),
                task.getStatus(),
                task.getDeadline(),
                task.getSkipCount()
        );

    }
}
