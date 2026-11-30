package pr10;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        StreamAnalyticsService service = new StreamAnalyticsService();

        List<Reading> readings = List.of(
                new Reading("Северная", -18.5, 78),
                new Reading("Южная", 4.2, 60),
                new Reading("Северная", -24.0, 82),
                new Reading("Центральная", -5.1, 70),
                new Reading("Южная", 2.0, 65),
                new Reading("Восточная", -12.3, 74),
                new Reading("Центральная", 1.5, 62),
                new Reading("Северная", -15.0, 75),
                new Reading("Западная", -8.4, 68),
                new Reading("Восточная", 3.1, 59)
        );

        System.out.println("=== 1. КОНВЕЙЕРЫ STREAM ===");
        List<String> frostStations = service.getFrostStationsSorted(readings);
        System.out.println("Станции с temp < 0 (отсортировано): " + frostStations);
        System.out.printf("Средняя температура (average): %.2f°C%n", service.calculateAverageTemp(readings));
        System.out.println("Есть сильные морозы < -20°C (anyMatch): " + service.hasSevereFrost(readings));
        System.out.println("Вся влажность в норме 0..100% (allMatch): " + service.areAllHumiditiesValid(readings));

        System.out.println("\n=== 2. ГРУППИРОВКА ПО СТАНЦИЯМ (groupingBy) ===");
        Map<String, List<Reading>> grouped = service.groupByStation(readings);
        grouped.forEach((station, list) ->
                System.out.println("Станция '" + station + "' -> замеров: " + list.size()));

        System.out.println("\n=== 3. ТРЕБОВАНИЯ К OPTIONAL (НЕПУСТОЙ СПИСОК) ===");
        Optional<Reading> bestOpt = service.findBest(readings);

        // Способ 1: Optional.map + orElse
        String reportStr = bestOpt
                .map(r -> String.format("Минимальная температура: %s (%.1f°C)", r.getSt(), r.getTemp()))
                .orElse("Нет данных");
        System.out.println("Необязательный результат (map + orElse): " + reportStr);

        // Способ 2: orElseThrow
        Reading bestObj = bestOpt
                .orElseThrow(() -> new NoSuchElementException("Нет данных для выбора лучшего объекта"));
        System.out.println("Обязательный результат (orElseThrow): " + bestObj);

        System.out.println("\n=== 4. ТРЕБОВАНИЯ К OPTIONAL (ПУСТОЙ СПИСОК) ===");
        Optional<Reading> emptyOpt = service.findBest(Collections.emptyList());

        String emptyReport = emptyOpt
                .map(r -> String.format("Минимальная температура: %s (%.1f°C)", r.getSt(), r.getTemp()))
                .orElse("Нет данных");
        System.out.println("Необязательный результат на пустом списке: " + emptyReport);

        try {
            emptyOpt.orElseThrow(() -> new NoSuchElementException("Нет данных для выбора лучшего объекта"));
        } catch (NoSuchElementException e) {
            System.out.println("Перехвачено ожидаемое исключение: " + e.getClass().getSimpleName()
                    + " -> " + e.getMessage());
        }

        System.out.println("\n=== 5. ЗАДАЧА НА JAVA.TIME (ZonedDateTime) ===");
        System.out.println(service.getZonedReportInfo("Asia/Vladivostok"));

        System.out.println("\n=== 6. ЧТЕНИЕ ФАЙЛА ЧЕРЕЗ Files.lines + STREAM ===");
        try {
            Path dir = Path.of("data", "v18");
            Files.createDirectories(dir);
            Path file = dir.resolve("rЛeadings_pr10.txt");
            if (Files.notExists(file)) {
                Files.write(file, List.of(
                        "# Файл замеров для практики 10",
                        "Северная;-19.2;80",
                        "Южная;5.4;55",
                        "Восточная;-3.0;67"
                ), StandardCharsets.UTF_8);
            }
            List<Reading> fromFile = service.loadFromFileWithStream(file);
            System.out.println("Прочитано из файла через Files.lines: " + fromFile.size() + " записей");
            fromFile.forEach(r -> System.out.println("  -> " + r));
        } catch (IOException e) {
            System.err.println("Ошибка работы с файлом: " + e.getMessage());
        }
    }
}