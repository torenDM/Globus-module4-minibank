package com.minibank;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class WebMain {
    public static void main(String[] args) throws IOException {
        BankService bank = new BankService();
        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 8080), 0);

        server.createContext("/transfer", new TransferHandler(bank));
        server.createContext("/clients", new CreateClientHandler(bank));
        server.createContext("/accounts", new CreateAccountHandler(bank));

        server.start();
        System.out.println("MiniBank запущен на http://127.0.0.1:8080");
    }
}