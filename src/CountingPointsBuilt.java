public class CountingPointsBuilt extends CountingPointsBase implements CountingPoints {
    @Override
    public int countingPoints( Task task) {
        int points = super.getPointValue(task);
        return Math.round(points * 0.8F);
    }
}
