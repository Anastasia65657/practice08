package rgr.model;

import java.time.LocalDate;
import java.util.Map;

public class ExerciseSummary {
    private final String exercise;
    private final double totalTonnage;
    private final double maxWeight;
    private final Map<LocalDate, Double> maxWeightByDate;

    public ExerciseSummary(String exercise, double totalTonnage, double maxWeight,
                           Map<LocalDate, Double> maxWeightByDate) {
        this.exercise = exercise;
        this.totalTonnage = totalTonnage;
        this.maxWeight = maxWeight;
        this.maxWeightByDate = maxWeightByDate;
    }

    public String getExercise() { return exercise; }
    public double getTotalTonnage() { return totalTonnage; }
    public double getMaxWeight() { return maxWeight; }
    public Map<LocalDate, Double> getMaxWeightByDate() { return maxWeightByDate; }
}
