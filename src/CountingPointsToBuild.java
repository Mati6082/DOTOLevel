public class CountingPointsToBuild extends CountingPointsBase implements CountingPoints {
    @Override
    public int countingPoints(Task task) {
        int points = super.getPointValue(task);
        return Math.round(points*1.2F);
    }
}
