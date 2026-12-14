package CountingPoints;

import java.time.Duration;
import java.time.Instant;

enum Priority {
    VERY_LOW,
    LOW,
    MEDIUM,
    HIGH,
    VERY_HIGH,
    URGENT
}

public class CountingPointsBase {
    int getPointValue(TaskScoreInput task) {

        //zmienne do zmiany po napisaniu task
        final Priority priority = task.priority();
        final Instant deadline = task.deadline();

        final Instant now = Instant.now();
        long remainingDays = Duration.between(now, deadline).toDays();
        int remainingMultiple = 0;

        int priorityMultiple = 0;

        switch (priority) {
            case VERY_LOW:
                priorityMultiple = 5;
                break;
            case LOW:
                priorityMultiple = 10;
                break;
            case MEDIUM:
                priorityMultiple = 15;
                break;
            case HIGH:
                priorityMultiple = 20;
                break;
            case VERY_HIGH:
                priorityMultiple = 25;
                break;
            case URGENT:
                priorityMultiple = 30;
                break;
        }

        if (remainingDays > 7) {
            remainingMultiple = 30;
        } else if (remainingDays <= 7 && remainingDays >= 1) {
            remainingMultiple = 20;
        } else {
            remainingMultiple = 10;
        }
        return priorityMultiple*remainingMultiple;
    }
}
