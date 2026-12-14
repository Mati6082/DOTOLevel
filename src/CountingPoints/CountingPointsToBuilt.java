package CountingPoints;

public class CountingPointsToBuilt extends CountingPointsBase implements CountingPoints {
    @Override
    public int countingPoints() {
        int points = super.getPointValue(TaskScoreInput.sample());
        return Math.round(points*1.2F);
    }
}
