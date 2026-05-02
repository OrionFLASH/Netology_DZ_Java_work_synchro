package task1;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Точка входа для задачи 1.
 * Программа запускает 1000 потоков, каждый поток генерирует маршрут,
 * считает количество команд поворота направо ('R') и обновляет общую карту частот.
 * Обновление общей карты защищено synchronized-блоком.
 */
public class Main {
    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    private static final String LETTERS = "RLRFR";
    private static final int ROUTE_LENGTH = 100;
    private static final int ROUTES_COUNT = 1000;

    public static void main(String[] args) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < ROUTES_COUNT; i++) {
            Thread thread = new Thread(() -> {
                String route = generateRoute(LETTERS, ROUTE_LENGTH);
                int rCount = countRightTurns(route);

                synchronized (sizeToFreq) {
                    int newValue = sizeToFreq.getOrDefault(rCount, 0) + 1;
                    sizeToFreq.put(rCount, newValue);
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        printSummary();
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
     * Подсчитывает количество команд 'R' в строке маршрута.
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
     * Печатает самую частую частоту и остальные значения распределения.
     */
    private static void printSummary() {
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
