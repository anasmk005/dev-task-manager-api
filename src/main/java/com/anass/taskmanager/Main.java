package com.anass.taskmanager;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public final class Main {
    private Main() {}

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        TaskHandler handler = new TaskHandler(new TaskStore());
        server.createContext("/health", handler);
        server.createContext("/tasks", handler);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("Task Manager API démarrée sur http://localhost:" + port);
    }
}
