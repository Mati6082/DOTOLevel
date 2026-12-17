import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record UserHistoryEntry(
        UUID id,
        TaskSnapshot taskSnapshot,
        UserEventType eventType,
        Instant occurredAt,
        int experienceDelta,
        String details
) {

    public UserHistoryEntry
    {
        id = (id != null) ? id : UUID.randomUUID(); // if/else

        Objects.requireNonNull(eventType, "eventType must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");

        details = (details != null) ? details : "no details"; // if/else
    }

    public static UserHistoryEntry of(Task task, UserEventType eventType, Instant occuredAt, String details) {
        return of(task, eventType, occuredAt, 0, details);
    }

    public static UserHistoryEntry of(Task task, UserEventType eventType, Instant occurredAt, int experienceDelta, String details)
    {
        TaskSnapshot snapshot = (task != null) ? TaskSnapshot.from(task) : null;
        return new UserHistoryEntry(UUID.randomUUID(), snapshot, eventType, occurredAt, experienceDelta, details);
    }

    public static UserHistoryEntry of(UserEventType eventType, Instant occurredAt, String details)
    {
        return new UserHistoryEntry(UUID.randomUUID(), null, eventType, occurredAt, 0, details);
    }

    public Optional<TaskSnapshot> snapshot()
    {
        return Optional.ofNullable(taskSnapshot);
    }

    public Instant occurredAt() {
        return occurredAt;
    }
}