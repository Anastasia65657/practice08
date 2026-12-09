package rgr;

import rgr.io.WorkoutFileManager;
import rgr.model.ExerciseSummary;
import rgr.model.Workout;
import rgr.service.WorkoutAnalyticsService;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        WorkoutFileManager fileManager = new WorkoutFileManager();
        WorkoutAnalyticsService analyticsService = new WorkoutAnalyticsService();

        Path inputPath = Path.of("data", "rgr18", "workouts.csv");
        Path reportPath = Path.of("data", "rgr18", "report.txt");

        try {
            // 1. Генерация (если нет) и чтение входного файла (320+ записей)
            fileManager.generateSampleDataIfMissing(inputPath);
            List<Workout> workouts = fileManager.loadWorkouts(inputPath);

            // 2. Многопоточный расчёт статистики по упражнениям (Callable + invokeAll)
            Map<String, ExerciseSummary> summaries = analyticsService.analyzeExercisesParallel(workouts, 4);

            // 3. Расчёт суммарного тоннажа за период (сентябрь 2026)
            LocalDate periodStart = LocalDate.of(2026, 9, 1);
            LocalDate periodEnd = LocalDate.of(2026, 9, 30);
            double septemberTonnage = analyticsService.calculateTonnageForPeriod(workouts, periodStart, periodEnd);

            // 4. Топ-3 упражнений по объёму (тоннажу)
            List<ExerciseSummary> top3 = analyticsService.getTopExercisesByVolume(summaries, 3);

            // Формирование итогового отчёта
            StringBuilder sb = new StringBuilder();
            sb.append("=== ОТЧЁТ ТРЕКЕРА ТРЕНИРОВОК (ВАРИАНТ 18) ===\n");
            sb.append("Всего обработано валидных подходов: ").append(workouts.size()).append("\n\n");

            sb.append("1. ТОП-3 УПРАЖНЕНИЙ ПО ОБЪЁМУ (ТОННАЖУ):\n");
            for (int i = 0; i < top3.size(); i++) {
                ExerciseSummary s = top3.get(i);
                sb.append(String.format("  %d. %-18s | Общий тоннаж: %10.1f кг | Макс. вес: %.1f кг\n",
                        (i + 1), s.getExercise(), s.getTotalTonnage(), s.getMaxWeight()));
            }

            sb.append(String.format("\n2. СУММАРНЫЙ ТОННАЖ ЗА ПЕРИОД (%s — %s): %.1f кг\n",
                    periodStart, periodEnd, septemberTonnage));

            sb.append("\n3. ПРОГРЕСС ПО УПРАЖНЕНИЮ «Жим лёжа» (ПЕРВЫЕ 5 ДАТ):\n");
            ExerciseSummary benchPress = summaries.get("Жим лёжа");
            if (benchPress != null) {
                benchPress.getMaxWeightByDate().entrySet().stream()
                        .limit(5)
                        .forEach(e -> sb.append(String.format("  %s -> %.1f кг\n", e.getKey(), e.getValue())));
            }

            String finalReport = sb.toString();
            System.out.println("\n" + finalReport);
            fileManager.saveReport(reportPath, finalReport);

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Критическая ошибка выполнения программы", e);
        }
    }
}
