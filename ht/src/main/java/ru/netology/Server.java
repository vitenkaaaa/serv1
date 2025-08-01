package ru.netology;

import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class Server {
    private final String host;
    private final int port;
    private ServerSocket serverSocket;
    private final ExecutorService threadPool;

    public Server(String host, int port) {
        this.host = host;
        this.port = port;
        this.threadPool = Executors.newFixedThreadPool(64);
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket();
        serverSocket.bind(new InetSocketAddress(host, port));
        System.out.println("Server started on " + host + ":" + port);

        try {
            while (!Thread.currentThread().isInterrupted()) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Accepted connection from " + clientSocket.getRemoteSocketAddress());
                threadPool.submit(() -> handleClient(clientSocket));
            }
        } catch (IOException e) {
            System.out.println("Server stopped or error occurred: " + e.getMessage());
        } finally {
            stop();
        }
    }

    private void handleClient(Socket clientSocket) {
        try (
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(clientSocket.getInputStream()));
                BufferedWriter out = new BufferedWriter(
                        new OutputStreamWriter(clientSocket.getOutputStream()))
        ) {
            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("Received: " + line);
                out.write("Echo: " + line);
                out.newLine();
                out.flush();
            }
        } catch (IOException e) {
            System.out.println("Error handling client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                // игнорируем
            }
        }
    }

    public void stop() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            threadPool.shutdownNow();
            System.out.println("Server stopped");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Для запуска сервера
    public static void main(String[] args) throws IOException {
        Server server = new Server("127.0.0.1", 8080);
        server.start();
    }
}
