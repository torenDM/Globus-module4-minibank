package com.minibank.demo.concurrent;

public class WithVolatileDemo {

    private static volatile boolean running = true;

    public static void main(String[] args) throws InterruptedException {

        Thread worker = new Thread(() -> {
            System.out.println("Рабочий поток запущен");

            while (running) {
            }

            System.out.println("Рабочий поток завершился");
        });

        worker.setDaemon(true);
        worker.start();

        Thread.sleep(1000);

        running = false;
        System.out.println("Главный поток установил running = false");

        worker.join(2000);

        if (worker.isAlive()) {
            System.out.println("Таймаут: рабочий поток не увидел изменение флага");
        } else {
            System.out.println("Рабочий поток успешно остановлен");
        }
    }
}