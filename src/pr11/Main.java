package pr11;

import java.util.concurrent.ExecutionException;

public class Main {
    public static void main(String[] args) {
        ConcurrencyService service = new ConcurrencyService();

        try {
            // Задание 1: Тема airport, K = 4 потока, M = 9 строк
            System.out.println("=== ЗАДАНИЕ 1: ПОТОКИ И JOIN (airport, K=4, M=9) ===");
            service.runPrintThreads("airport", 4, 9);

            // Задание 2: Гонка данных boards++, T = 4 потока, I = 100_000 итераций
            System.out.println("\n=== ЗАДАНИЕ 2: ГОНКА И ЕЁ УСТРАНЕНИЕ (T=4, I=100_000) ===");
            service.runRaceConditionDemo(4, 100_000);

            // Задание 3: Пул fixed(4), диапазон [1; 90_000], S = 6 сегментов, метрика: число простых
            System.out.println("\n=== ЗАДАНИЕ 3: EXECUTORSERVICE И FUTURE (fixed(4), N=90_000, S=6) ===");
            int maxN = 90_000;
            long parallelResult = service.countPrimesParallel(4, maxN, 6);
            long singleThreadReference = service.countPrimesInRange(1, maxN);

            System.out.println("Параллельный результат (Future.get): " + parallelResult);
            System.out.println("Однопоточный эталон:               " + singleThreadReference);
            System.out.println("Результаты совпадают:              " + (parallelResult == singleThreadReference));

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Поток был прерван: " + e.getMessage());
        } catch (ExecutionException e) {
            System.err.println("Ошибка выполнения задачи в пуле: " + e.getMessage());
        }
    }
}