package CountingPoints;

import java.time.Instant;

public record TaskScoreInput(
        Priority priority,
        Instant deadline,
        int categoryStreak
) {
    static TaskScoreInput sample() {
        return new TaskScoreInput(
                Priority.MEDIUM,
                Instant.parse("2026-12-31T23:59:59.12Z"),
                1
        );
    }
}