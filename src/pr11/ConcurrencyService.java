package pr11;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ConcurrencyService {

    // ЗАДАНИЕ 1: Запуск K потоков печати по M строк через start + join (без пула)
    public void runPrintThreads(String topic, int kThreads, int mLines) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();

        for (int t = 0; t < kThreads; t++) {
            final int threadIndex = t;
            Thread printer = new Thread(() -> {
                for (int line = 1; line <= mLines; line++) {
                    System.out.println(topic + "#printer-" + threadIndex + "#" + line);
                }
            }, "printer-" + t);

            threads.add(printer);
            printer.start();
        }

        // Ожидаем завершения всех K потоков
        for (Thread thread : threads) {
            thread.join();
        }
    }

    // ЗАДАНИЕ 2: Гонка данных (T потоков по I итераций) для всех трёх версий
    public void runRaceConditionDemo(int tThreads, int iterations) throws InterruptedException {
        int expected = tThreads * iterations;

        // 1. Unsafe версия
        AirportCounters.UnsafeCounter unsafe = new AirportCounters.UnsafeCounter();
        runWorkers(tThreads, iterations, unsafe::increment);

        // 2. Synchronized версия
        AirportCounters.SynchronizedCounter sync = new AirportCounters.SynchronizedCounter();
        runWorkers(tThreads, iterations, sync::increment);

        // 3. AtomicInteger версия
        AirportCounters.AtomicCounter atomic = new AirportCounters.AtomicCounter();
        runWorkers(tThreads, iterations, atomic::increment);

        System.out.println("Эталонное значение (T * I): " + expected);
        System.out.println("1) Unsafe boards++:         " + unsafe.getBoards()
                + " (потеряно обновлений: " + (expected - unsafe.getBoards()) + ")");
        System.out.println("2) Synchronized boards++:   " + sync.getBoards());
        System.out.println("3) AtomicInteger:           " + atomic.getBoards());
    }

    private void runWorkers(int tThreads, int iterations, Runnable task) throws InterruptedException {
        List<Thread> workers = new ArrayList<>();
        for (int t = 0; t < tThreads; t++) {
            Thread worker = new Thread(() -> {
                for (int i = 0; i < iterations; i++) {
                    task.run();
                }
            });
            workers.add(worker);
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join();
        }
    }

    // ЗАДАНИЕ 3: Параллельный подсчёт простых чисел в [1; N] на S сегментах через fixed(4) и Future
    public long countPrimesParallel(int poolSize, int maxN, int segments)
            throws InterruptedException, ExecutionException {

        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        List<Future<Long>> futures = new ArrayList<>();

        int segmentSize = maxN / segments;

        try {
            for (int s = 0; s < segments; s++) {
                final int start = s * segmentSize + 1;
                final int end = (s == segments - 1) ? maxN : (s + 1) * segmentSize;

                Callable<Long> segmentTask = () -> countPrimesInRange(start, end);
                futures.add(executor.submit(segmentTask));
            }

            long totalPrimes = 0;
            for (Future<Long> future : futures) {
                totalPrimes += future.get();
            }
            return totalPrimes;

        } finally {
            // Обязательное корректное завершение пула потоков без зависаний
            executor.shutdown();
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        }
    }

    // Однопоточный эталон и подсчёт простых чисел на отрезке [start; end]
    public long countPrimesInRange(int start, int end) {
        long count = 0;
        for (int num = start; num <= end; num++) {
            if (isPrime(num)) {
                count++;
            }
        }
        return count;
    }

    private boolean isPrime(int n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        for (int i = 3; i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }
}