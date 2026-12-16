import java.time.Duration;
import java.time.Instant;

public class HabitualTask extends Task
{
    private int recurrenceDays;
    private int habitStreak;


    public HabitualTask(int UUID, String taskName, String description, Priority priority, Instant deadline, TaskStatus status, Category category, int skipCount, int recurrenceDays, int habitStreak)
    {
        super(UUID, taskName, description, priority, deadline, status, category, skipCount);
        this.recurrenceDays = recurrenceDays;
        this.habitStreak = habitStreak;
    }

    public int getRecurrenceDays()
    {
        return recurrenceDays;
    }

    public int getHabitStreak()
    {
        return habitStreak;
    }

    public boolean isRecurring()
    {
        return true;
    }

    @Override
    public void onCompletion(Instant now)
    {
        habitStreak++;
        Instant base = getDeadline() != null ? getDeadline() : now;
        postpone(base.plus(Duration.ofDays(recurrenceDays)));
    }

    @Override
    public void onExpiration(Instant now)
    {
        habitStreak = 0;
        postpone(now.plus(Duration.ofDays(recurrenceDays)));
    }
}
