package CountingPoints;

public class CountingPointsBuilt extends CountingPointsBase implements CountingPoints {
    @Override
    public int countingPoints() {
        int points = super.getPointValue(TaskScoreInput.sample());
        return Math.round(points * 0.8F);
    }
}
