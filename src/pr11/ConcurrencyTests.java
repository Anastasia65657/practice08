package pr11;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;

public class ConcurrencyTests {

    @Test // Тест 1: Проверка потоков печати и join (K=4, M=9 -> 36 строк формата airport#printer-X#Y)
    public void testPrintThreadsAndJoin() throws InterruptedException {
        ConcurrencyService service = new ConcurrencyService();

        // Перехватываем вывод консоли для проверки формата и количества строк
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        try {
            service.runPrintThreads("airport", 4, 9);
        } finally {
            System.setOut(originalOut);
        }

        String[] lines = outContent.toString().trim().split("\\R");
        assertEquals(36, lines.length);
        for (String line : lines) {
            assertTrue(line.matches("airport#printer-[0-3]#[1-9]"),
                    "Неверный формат строки: " + line);
        }
    }

    @Test // Тест 2: Проверка устранения гонки данных (synchronized и AtomicInteger дают ровно 400_000)
    public void testSynchronizedAndAtomicCounters() throws InterruptedException {
        int threadsCount = 4;
        int iterations = 100_000;
        int expected = 400_000;

        AirportCounters.SynchronizedCounter syncCounter = new AirportCounters.SynchronizedCounter();
        AirportCounters.AtomicCounter atomicCounter = new AirportCounters.AtomicCounter();

        List<Thread> workers = new ArrayList<>();
        for (int t = 0; t < threadsCount; t++) {
            Thread worker = new Thread(() -> {
                for (int i = 0; i < iterations; i++) {
                    syncCounter.increment();
                    atomicCounter.increment();
                }
            });
            workers.add(worker);
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join();
        }

        assertEquals(expected, syncCounter.getBoards());
        assertEquals(expected, atomicCounter.getBoards());
    }

    @Test // Тест 3: Сверка параллельного подсчёта простых чисел через ExecutorService и Future с эталоном
    public void testCountPrimesParallelMatchesReference() throws ExecutionException, InterruptedException {
        ConcurrencyService service = new ConcurrencyService();
        int maxN = 90_000;

        long parallelPrimes = service.countPrimesParallel(4, maxN, 6);
        long referencePrimes = service.countPrimesInRange(1, maxN);

        assertEquals(referencePrimes, parallelPrimes);
        assertEquals(8713, parallelPrimes); // Точное количество простых чисел в диапазоне [1; 90_000]
    }
}