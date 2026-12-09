package rgr.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Workout {
    private final LocalDate date;
    private final String exercise;
    private final int sets;
    private final int reps;
    private final double weight;

    public Workout(LocalDate date, String exercise, int sets, int reps, double weight) {
        if (date == null) {
            throw new IllegalArgumentException("Дата тренировки не может быть null");
        }
        if (exercise == null || exercise.isBlank()) {
            throw new IllegalArgumentException("Название упражнения не может быть пустым");
        }
        if (sets <= 0 || reps <= 0 || weight < 0) {
            throw new IllegalArgumentException("Подходы и повторения должны быть > 0, вес >= 0");
        }
        this.date = date;
        this.exercise = exercise.trim();
        this.sets = sets;
        this.reps = reps;
        this.weight = weight;
    }

    // Разбор строки формата: YYYY-MM-DD;exercise;sets;reps;weight
    public static Workout parse(String line) {
        String[] parts = line.split(";");
        if (parts.length != 5) {
            throw new IllegalArgumentException("Ожидалось 5 полей, получено: " + parts.length);
        }
        try {
            LocalDate date = LocalDate.parse(parts[0].trim());
            String exercise = parts[1].trim();
            int sets = Integer.parseInt(parts[2].trim());
            int reps = Integer.parseInt(parts[3].trim());
            double weight = Double.parseDouble(parts[4].trim());
            return new Workout(date, exercise, sets, reps, weight);
        } catch (DateTimeParseException | NumberFormatException e) {
            throw new IllegalArgumentException("Ошибка формата числа или даты: " + e.getMessage(), e);
        }
    }

    // Тоннаж одной записи = подходы * повторения * вес
    public double getTonnage() {
        return sets * reps * weight;
    }

    public LocalDate getDate() { return date; }
    public String getExercise() { return exercise; }
    public int getSets() { return sets; }
    public int getReps() { return reps; }
    public double getWeight() { return weight; }

    @Override
    public String toString() {
        return String.format("%s | %-18s | %d x %d x %.1f кг (Тоннаж: %.1f кг)",
                date, exercise, sets, reps, weight, getTonnage());
    }
}