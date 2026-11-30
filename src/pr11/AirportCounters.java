package pr11;

import java.util.concurrent.atomic.AtomicInteger;

public class AirportCounters {

    // Версия 1: Unsafe-счётчик (состояние гонки / Race Condition)
    public static class UnsafeCounter {
        private int boards = 0;

        public void increment() {
            boards++; // Неатомарная операция: чтение -> +1 -> запись
        }

        public int getBoards() {
            return boards;
        }
    }

    // Версия 2: Потокобезопасный счётчик через synchronized
    public static class SynchronizedCounter {
        private int boards = 0;

        public synchronized void increment() {
            boards++;
        }

        public synchronized int getBoards() {
            return boards;
        }
    }

    // Версия 3: Потокобезопасный счётчик через AtomicInteger (CAS)
    public static class AtomicCounter {
        private final AtomicInteger boards = new AtomicInteger(0);

        public void increment() {
            boards.incrementAndGet();
        }

        public int getBoards() {
            return boards.get();
        }
    }
}