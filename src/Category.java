public class Category {

    private String name;
    private double multiplier;
    private boolean countsTowardStreak;


    public String getName() {
        return this.name;
    }


    public double getMultiplier() {
        return this.multiplier;
    }


    public boolean isStreakEligible() {
        return true;
    }


    public double applyMultiplier(int baseExperience) {
        double output = (double) baseExperience;
        return output * this.multiplier;
    }
}
