package rgr;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rgr.io.WorkoutFileManager;
import rgr.model.ExerciseSummary;
import rgr.model.Workout;
import rgr.service.WorkoutAnalyticsService;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class WorkoutTrackerTests {

    @Test // Тест 1: Парсинг корректной строки и валидация ошибок
    public void testWorkoutParseAndValidation() {
        Workout w = Workout.parse("2026-10-05;Жим лёжа;4;10;85.5");
        assertEquals(LocalDate.of(2026, 10, 5), w.getDate());
        assertEquals("Жим лёжа", w.getExercise());
        assertEquals(3420.0, w.getTonnage(), 0.001);

        assertThrows(IllegalArgumentException.class, () -> Workout.parse("битая_строка"));
        assertThrows(IllegalArgumentException.class, () -> Workout.parse("2026-10-05;Жим;-2;10;80"));
    }

    @Test // Тест 2: Чтение файла с пропуском повреждённых строк
    public void testLoadWorkoutsSkipsCorruptedLines(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("test_workouts.csv");
        Files.write(file, List.of(
                "2026-09-01;Приседания;4;8;100.0",
                "НЕКОРРЕКТНАЯ_СТРОКА",
                "2026-09-02;Становая тяга;3;6;120.0"
        ), StandardCharsets.UTF_8);

        WorkoutFileManager manager = new WorkoutFileManager();
        List<Workout> loaded = manager.loadWorkouts(file);

        assertEquals(2, loaded.size());
    }

    @Test // Тест 3: Многопоточная аналитика (invokeAll), тоннаж за период и топ упражнений
    public void testParallelAnalyticsAndPeriodTonnage() throws Exception {
        List<Workout> list = List.of(
                new Workout(LocalDate.of(2026, 9, 1), "Жим лёжа", 4, 10, 80.0),   // 3200
                new Workout(LocalDate.of(2026, 9, 10), "Жим лёжа", 4, 8, 90.0),   // 2880 (итого 6080, макс 90)
                new Workout(LocalDate.of(2026, 10, 5), "Приседания", 5, 10, 100.0) // 5000 (вне сентября)
        );

        WorkoutAnalyticsService service = new WorkoutAnalyticsService();
        Map<String, ExerciseSummary> summaries = service.analyzeExercisesParallel(list, 2);

        assertEquals(2, summaries.size());
        assertEquals(6080.0, summaries.get("Жим лёжа").getTotalTonnage(), 0.001);
        assertEquals(90.0, summaries.get("Жим лёжа").getMaxWeight(), 0.001);

        // Тоннаж только за сентябрь 2026
        double septTonnage = service.calculateTonnageForPeriod(
                list, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30));
        assertEquals(6080.0, septTonnage, 0.001);

        // Топ-1 по объёму -> Жим лёжа
        List<ExerciseSummary> top = service.getTopExercisesByVolume(summaries, 1);
        assertEquals("Жим лёжа", top.get(0).getExercise());
    }
}
