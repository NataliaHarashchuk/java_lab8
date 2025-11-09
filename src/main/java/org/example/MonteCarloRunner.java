package org.example;

public class MonteCarloRunner {

    public static void main(String[] args) {
        System.out.println(" ".repeat(70));
        System.out.println("       ОБЧИСЛЕННЯ ЧИСЛА ПІ МЕТОДОМ МОНТЕ-КАРЛО");
        System.out.println(" ".repeat(70));
        System.out.println();

        int[] threadCounts = {1, 2, 4, 8};

        System.out.println("Порівняння продуктивності з різною кількістю потоків:");
        System.out.println("-".repeat(70));

        for (int threads : threadCounts) {
            System.out.println("\n--- Запуск з " + threads + " потоком(ами) ---");
            String[] testArgs = {String.valueOf(threads)};
            ParallelMonteCarloPi.main(testArgs);
        }
    }
}