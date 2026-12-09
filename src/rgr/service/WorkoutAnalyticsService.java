package rgr.service;

import rgr.model.ExerciseSummary;
import rgr.model.Workout;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class WorkoutAnalyticsService {
    private static final Logger LOGGER = Logger.getLogger(WorkoutAnalyticsService.class.getName());

    // 1. Многопоточная аналитика: по одному Callable на каждое упражнение -> invokeAll -> слияние в Map
    public Map<String, ExerciseSummary> analyzeExercisesParallel(List<Workout> workouts, int poolSize)
            throws InterruptedException, ExecutionException {

        // Группируем исходные записи по названию упражнения (независимые сегменты данных)
        Map<String, List<Workout>> groupedByExercise = workouts.stream()
                .collect(Collectors.groupingBy(Workout::getExercise));

        LOGGER.info("Запуск многопоточной обработки для " + groupedByExercise.size()
                + " упражнений в пуле из " + poolSize + " потоков...");

        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        List<Callable<ExerciseSummary>> tasks = new ArrayList<>();

        for (Map.Entry<String, List<Workout>> entry : groupedByExercise.entrySet()) {
            final String exerciseName = entry.getKey();
            final List<Workout> exerciseWorkouts = entry.getValue();

            // Отдельная задача Callable для расчёта прогресса и объёма одного упражнения
            tasks.add(() -> computeSingleExerciseSummary(exerciseName, exerciseWorkouts));
        }

        Map<String, ExerciseSummary> mergedResult = new LinkedHashMap<>();
        try {
            // Запускаем все задачи одновременно и ждём выполнения всех через invokeAll
            List<Future<ExerciseSummary>> futures = executor.invokeAll(tasks);

            // Слияние результатов из Future в единую итоговую карту
            for (Future<ExerciseSummary> future : futures) {
                ExerciseSummary summary = future.get();
                mergedResult.put(summary.getExercise(), summary);
            }
        } catch (ExecutionException e) {
            LOGGER.log(Level.SEVERE, "Сбой при вычислении статистики упражнения в потоке", e);
            throw e;
        } finally {
            executor.shutdown();
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        }

        LOGGER.info("Многопоточный анализ успешно завершён.");
        return mergedResult;
    }

    // Вычисление метрик по одному упражнению: прогресс (макс. вес по датам) и общий тоннаж
    private ExerciseSummary computeSingleExerciseSummary(String exercise, List<Workout> list) {
        double totalTonnage = list.stream()
                .mapToDouble(Workout::getTonnage)
                .sum();

        double maxWeight = list.stream()
                .mapToDouble(Workout::getWeight)
                .max()
                .orElse(0.0);

        // Прогресс по упражнению: максимальный рабочий вес на каждую дату (отсортировано по дате)
        Map<LocalDate, Double> maxWeightByDate = list.stream()
                .collect(Collectors.groupingBy(
                        Workout::getDate,
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(Comparator.comparingDouble(Workout::getWeight)),
                                opt -> opt.map(Workout::getWeight).orElse(0.0)
                        )
                ));

        return new ExerciseSummary(exercise, totalTonnage, maxWeight, maxWeightByDate);
    }

    // 2. Суммарный тоннаж за указанный период [from; to]
    public double calculateTonnageForPeriod(List<Workout> workouts, LocalDate from, LocalDate to) {
        return workouts.stream()
                .filter(w -> !w.getDate().isBefore(from) && !w.getDate().isAfter(to))
                .mapToDouble(Workout::getTonnage)
                .sum();
    }

    // 3. Топ-N упражнений по суммарному объёму (тоннажу)
    public List<ExerciseSummary> getTopExercisesByVolume(Map<String, ExerciseSummary> summaries, int topN) {
        return summaries.values().stream()
                .sorted(Comparator.comparingDouble(ExerciseSummary::getTotalTonnage).reversed())
                .limit(topN)
                .toList();
    }
}
