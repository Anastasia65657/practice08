package pr10;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class StreamAnalyticsTests {

    @Test
    public void testFrostStationsPipeline() {
        StreamAnalyticsService service = new StreamAnalyticsService();
        List<Reading> list = List.of(
                new Reading("Южная", 5.0, 50),
                new Reading("Центральная", -4.5, 70),
                new Reading("Восточная", -10.0, 80)
        );

        List<String> result = service.getFrostStationsSorted(list);
        assertEquals(List.of("Восточная", "Центральная"), result);
    }

    @Test
    public void testAggregatesAndMatchers() {
        StreamAnalyticsService service = new StreamAnalyticsService();
        List<Reading> list = List.of(
                new Reading("Северная", -25.0, 80),
                new Reading("Южная", 5.0, 60)
        );

        assertEquals(-10.0, service.calculateAverageTemp(list), 0.001);
        assertTrue(service.hasSevereFrost(list));
        assertTrue(service.areAllHumiditiesValid(list));
    }

    @Test
    public void testGroupingByStation() {
        StreamAnalyticsService service = new StreamAnalyticsService();
        List<Reading> list = List.of(
                new Reading("Северная", -10.0, 75),
                new Reading("Северная", -12.0, 78),
                new Reading("Южная", 2.0, 50)
        );

        Map<String, List<Reading>> grouped = service.groupByStation(list);
        assertEquals(2, grouped.size());
        assertEquals(2, grouped.get("Северная").size());
    }

    @Test
    public void testFindBestAndOptionalHandling() {
        StreamAnalyticsService service = new StreamAnalyticsService();
        List<Reading> list = List.of(
                new Reading("Южная", 3.0, 50),
                new Reading("Северная", -22.5, 85)
        );

        Optional<Reading> best = service.findBest(list);
        assertTrue(best.isPresent());
        assertEquals(-22.5, best.get().getTemp(), 0.001);

        Optional<Reading> empty = service.findBest(List.of());
        assertEquals("Нет данных", empty.map(Reading::getSt).orElse("Нет данных"));
        assertThrows(NoSuchElementException.class,
                () -> empty.orElseThrow(() -> new NoSuchElementException("Нет данных")));
    }

    @Test
    public void testLoadFromFileWithStream(@TempDir Path tempDir) throws IOException {
        StreamAnalyticsService service = new StreamAnalyticsService();
        Path file = tempDir.resolve("test_readings.txt");
        Files.write(file, List.of("Северная;-15.0;70", "Южная;4.0;55"), StandardCharsets.UTF_8);

        List<Reading> loaded = service.loadFromFileWithStream(file);
        assertEquals(2, loaded.size());
        assertEquals("Северная", loaded.get(0).getSt());
    }
}