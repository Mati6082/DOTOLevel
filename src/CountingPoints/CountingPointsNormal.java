package CountingPoints;

public class CountingPointsNormal extends CountingPointsBase implements CountingPoints {
    @Override
    public int countingPoints() {
        return super.getPointValue(TaskScoreInput.sample());
    }
}
