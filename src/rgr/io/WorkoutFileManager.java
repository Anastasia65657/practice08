package rgr.io;

import rgr.model.Workout;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

public class WorkoutFileManager {
    private static final Logger LOGGER = Logger.getLogger(WorkoutFileManager.class.getName());

    // Генерирует файл на 320 записей (+ 3 битые строки для проверки отказоустойчивости)
    public void generateSampleDataIfMissing(Path path) throws IOException {
        if (Files.exists(path)) {
            return;
        }
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        String[] exercises = {
                "Жим лёжа", "Приседания", "Становая тяга",
                "Жим стоя", "Подтягивания", "Тяга в наклоне"
        };
        double[] baseWeights = {60.0, 80.0, 90.0, 40.0, 15.0, 55.0};

        List<String> lines = new ArrayList<>();
        lines.add("# Формат: date;exercise;sets;reps;weight");
        Random random = new Random(42);
        LocalDate startDate = LocalDate.of(2026, 9, 1);

        for (int i = 0; i < 320; i++) {
            int exIdx = i % exercises.length;
            LocalDate date = startDate.plusDays(i / 4);
            int sets = 3 + random.nextInt(3);       // 3..5 подходов
            int reps = 6 + random.nextInt(7);       // 6..12 повторений
            // Имитация постепенного роста рабочих весов
            double progress = (i / 30) * 2.5;
            double weight = baseWeights[exIdx] + progress + (random.nextInt(3) * 2.5);

            lines.add(String.format("%s;%s;%d;%d;%.1f",
                    date, exercises[exIdx], sets, reps, weight).replace(',', '.'));

            // Вставляем 3 повреждённые строки для проверки устойчивости парсера
            if (i == 50) lines.add("БИТАЯ_СТРОКА_БЕЗ_РАЗДЕЛИТЕЛЕЙ");
            if (i == 150) lines.add("2026-13-45;Жим лёжа;4;10;80.0");
            if (i == 250) lines.add("2026-10-10;Приседания;-5;8;100.0");
        }

        Files.write(path, lines, StandardCharsets.UTF_8);
        LOGGER.info("Сгенерирован файл входных данных (" + lines.size() + " строк): " + path);
    }

    // Отказоустойчивое чтение файла с пропуском битых строк и записью в лог
    public List<Workout> loadWorkouts(Path path) throws IOException {
        LOGGER.info("Начало чтения файла тренировок: " + path);
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        List<Workout> workouts = new ArrayList<>();
        int errorCount = 0;

        for (int i = 0; i < lines.size(); i++) {
            String raw = lines.get(i).trim();
            if (raw.isEmpty() || raw.startsWith("#")) {
                continue;
            }
            try {
                workouts.add(Workout.parse(raw));
            } catch (IllegalArgumentException e) {
                errorCount++;
                LOGGER.log(Level.WARNING, String.format("Пропуск битой строки #%d ('%s'): %s",
                        (i + 1), raw, e.getMessage()));
            }
        }

        LOGGER.info(String.format("Чтение завершено. Валидных записей: %d, пропущено с ошибками: %d",
                workouts.size(), errorCount));
        return workouts;
    }

    // Запись итогового отчёта в файл
    public void saveReport(Path outputPath, String reportContent) throws IOException {
        if (outputPath.getParent() != null) {
            Files.createDirectories(outputPath.getParent());
        }
        Files.writeString(outputPath, reportContent, StandardCharsets.UTF_8);
        LOGGER.info("Итоговый отчёт сохранён в файл: " + outputPath);
    }
}
