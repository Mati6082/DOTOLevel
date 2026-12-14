import java.time.Instant;

public class OneTimeTask extends Task
{
    @Override
    public boolean isRecurring()
    {
        return false;
    }

    @Override
    public void onCompleted(Instant now)
    {
    }

    @Override
    public void onExpiration(Instant now)
    {
    }
}
