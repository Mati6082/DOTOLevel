import java.time.Instant;

public class OneTimeTask extends Task
{
    public OneTimeTask(String taskName, String description, Priority priority, Instant deadline, TaskStatus status, Category category, int skipCount)
    {
        super(taskName, description, priority, deadline, status, category, skipCount);
    }

    public boolean isRecurring()
    {
        return false;
    }

    @Override
    public void onCompletion(Instant now)
    {
        markFinished();
    }

    @Override
    public void onExpiration(Instant now)
    {
        markAbandoned();
    }
}
