package task2;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Точка входа для задачи 2.
 * В этой версии дополнительно запускается отдельный поток-логгер:
 * он ждёт сигналы через wait/notify и печатает текущую лидирующую частоту.
 */
public class Main {
    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    private static final String LETTERS = "RLRFR";
    private static final int ROUTE_LENGTH = 100;
    private static final int ROUTES_COUNT = 1000;

    public static void main(String[] args) throws InterruptedException {
        Thread leaderPrinter = new Thread(() -> {
            while (!Thread.interrupted()) {
                try {
                    synchronized (sizeToFreq) {
                        sizeToFreq.wait();
                        printCurrentLeader();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        leaderPrinter.start();

        List<Thread> workers = new ArrayList<>();
        for (int i = 0; i < ROUTES_COUNT; i++) {
            Thread worker = new Thread(() -> {
                String route = generateRoute(LETTERS, ROUTE_LENGTH);
                int rCount = countRightTurns(route);

                synchronized (sizeToFreq) {
                    int newValue = sizeToFreq.getOrDefault(rCount, 0) + 1;
                    sizeToFreq.put(rCount, newValue);
                    sizeToFreq.notifyAll();
                }
            });

            workers.add(worker);
            worker.start();
        }

        for (Thread worker : workers) {
            worker.join();
        }

        leaderPrinter.interrupt();
        synchronized (sizeToFreq) {
            sizeToFreq.notifyAll();
        }
        leaderPrinter.join();

        printFinalSummary();
    }

    /**
     * Генерирует случайный маршрут заданной длины из набора символов.
     */
    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }

    /**
     * Подсчитывает количество команд 'R' в маршруте.
     */
    private static int countRightTurns(String route) {
        int count = 0;
        for (char command : route.toCharArray()) {
            if (command == 'R') {
                count++;
            }
        }
        return count;
    }

    /**
     * Ищет и печатает текущий максимум в карте частот.
     * Метод вызывается только внутри synchronized-блока на sizeToFreq.
     */
    private static void printCurrentLeader() {
        int maxSize = -1;
        int maxFreq = -1;

        for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
            if (entry.getValue() > maxFreq) {
                maxFreq = entry.getValue();
                maxSize = entry.getKey();
            }
        }

        if (maxSize >= 0) {
            System.out.printf("Текущий лидер: %d (встретилось %d раз)%n", maxSize, maxFreq);
        }
    }

    /**
     * Печатает итоговое распределение после завершения всех потоков.
     */
    private static void printFinalSummary() {
        int maxSize = -1;
        int maxFreq = -1;

        for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
            if (entry.getValue() > maxFreq) {
                maxFreq = entry.getValue();
                maxSize = entry.getKey();
            }
        }

        System.out.printf("Самое частое количество повторений %d (встретилось %d раз)%n", maxSize, maxFreq);
        System.out.println("Другие размеры:");
        for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
            if (entry.getKey() != maxSize) {
                System.out.printf("- %d (%d раз)%n", entry.getKey(), entry.getValue());
            }
        }
    }
}
