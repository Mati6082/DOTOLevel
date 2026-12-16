public class CountingPointsNormal extends CountingPointsBase implements CountingPoints {
    @Override
    public int countingPoints(Task task) {
        return super.getPointValue(task);
    }
}
