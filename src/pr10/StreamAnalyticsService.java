package pr10;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StreamAnalyticsService {

    // Конвейер 1: Фильтр (temp < 0) + map (st) + sort (по алфавиту)
    public List<String> getFrostStationsSorted(List<Reading> readings) {
        return readings.stream()
                .filter(r -> r.getTemp() < 0)
                .map(Reading::getSt)
                .sorted()
                .toList();
    }

    // Конвейер 2: Агрегат (средняя температура по всем замерам)
    public double calculateAverageTemp(List<Reading> readings) {
        return readings.stream()
                .mapToDouble(Reading::getTemp)
                .average()
                .orElse(0.0);
    }

    // Конвейер 3а: anyMatch (есть ли хотя бы один замер с температурой ниже -20°C)
    public boolean hasSevereFrost(List<Reading> readings) {
        return readings.stream()
                .anyMatch(r -> r.getTemp() < -20.0);
    }

    // Конвейер 3б: allMatch (все ли замеры имеют корректную влажность от 0 до 100%)
    public boolean areAllHumiditiesValid(List<Reading> readings) {
        return readings.stream()
                .allMatch(r -> r.getHum() >= 0 && r.getHum() <= 100);
    }

    // Группировка (groupingBy) по полю st
    public Map<String, List<Reading>> groupByStation(List<Reading> readings) {
        return readings.stream()
                .collect(Collectors.groupingBy(Reading::getSt));
    }

    // findBest — поиск записи с минимальной температурой (min temp)
    public Optional<Reading> findBest(List<Reading> readings) {
        if (readings == null || readings.isEmpty()) {
            return Optional.empty();
        }
        return readings.stream()
                .min(Comparator.comparingDouble(Reading::getTemp));
    }

    // Задача на java.time — ZonedDateTime зоны варианта (Хабаровск / Владивосток)
    public String getZonedReportInfo(String zoneName) {
        ZoneId zoneId = ZoneId.of(zoneName);
        ZonedDateTime localZoned = ZonedDateTime.now(zoneId);
        ZonedDateTime utcZoned = localZoned.withZoneSameInstant(ZoneId.of("UTC"));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z (XXX)");
        return String.format("Зона варианта: %s | Время UTC: %s",
                localZoned.format(fmt), utcZoned.format(fmt));
    }

    // Files.lines + Stream для чтения файла варианта
    public List<Reading> loadFromFileWithStream(Path path) throws IOException {
        try (Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)) {
            return lines
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .map(Reading::parse)
                    .toList();
        }
    }
}