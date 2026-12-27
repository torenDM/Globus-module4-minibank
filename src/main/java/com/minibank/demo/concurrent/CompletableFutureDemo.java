package com.minibank.demo.concurrent;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CompletableFutureDemo {

    public static void main(String[] args) {

        System.out.println("=== Последовательное выполнение ===");

        long start = System.nanoTime();

        boolean clientResult = checkClient();
        boolean antifraudResult = checkAntifraud();

        boolean sequentialResult = clientResult && antifraudResult;

        long sequentialTime = (System.nanoTime() - start) / 1_000_000;

        System.out.println("Перевод разрешён: " + sequentialResult);
        System.out.println("Время: " + sequentialTime + " мс");

        System.out.println();
        System.out.println("=== Параллельное выполнение ===");

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {

            start = System.nanoTime();

            CompletableFuture<Boolean> clientFuture =
                    CompletableFuture.supplyAsync(
                            CompletableFutureDemo::checkClient, executor);

            CompletableFuture<Boolean> antifraudFuture =
                    CompletableFuture.supplyAsync(
                            CompletableFutureDemo::checkAntifraud, executor);

            boolean parallelResult = clientFuture
                    .thenCombine(antifraudFuture, (client, antifraud) ->
                            client && antifraud)
                    .join();

            long parallelTime = (System.nanoTime() - start) / 1_000_000;

            System.out.println("Перевод разрешён: " + parallelResult);
            System.out.println("Время: " + parallelTime + " мс");

            System.out.printf("Ускорение: %.2f раза%n",
                    (double) sequentialTime / parallelTime);
        }
    }

    private static boolean checkClient() {
        return simulateCheck("Проверка клиента", 1000);
    }

    private static boolean checkAntifraud() {
        return simulateCheck("Проверка антифрода", 1500);
    }

    private static boolean simulateCheck(String name, long delay) {

        System.out.println(name + " запущена: "
                + Thread.currentThread().getName());

        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CompletionException(e);
        }

        System.out.println(name + " завершена");

        return true;
    }
}