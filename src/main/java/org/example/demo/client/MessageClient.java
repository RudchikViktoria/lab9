package org.example.demo.client;

import java.io.*;
import java.net.Socket;
import java.util.Base64;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MessageClient implements AutoCloseable {
    private Socket socket;
    private final int securityLevel;
    private BufferedReader reader;
    private PrintWriter writer;

    // ЗАПУСК КЛИЕНТА
    public static void main(String[] args) {
        launchClient(args);
    }

    private static void launchClient(String[] args) {
        Application.launch(ClientGUI.class, args);
    }

    public static class ClientGUI extends Application {
        @Override
        public void start(Stage stage) throws Exception {
            // ПРАВИЛЬНЫЙ ПУТЬ для твоей структуры
            String resourcePath = "/org/example/demo/main.fxml";
            System.out.println("Загрузка: " + resourcePath);

            var resource = getClass().getResource(resourcePath);
            if (resource == null) {
                System.err.println("Файл main.fxml НЕ НАЙДЕН!");
                System.err.println("Проверь путь: " + resourcePath);
                return;
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Scene scene = new Scene(loader.load(), 450, 550);
            stage.setTitle("Эмодзи-реакции - Клиент");
            stage.setScene(scene);
            stage.show();

            System.out.println("=== КЛИЕНТ ЗАПУЩЕН ===");
        }
    }

    public MessageClient(int securityLevel) {
        this.securityLevel = securityLevel;
    }

    public void connect(String host, int port) throws Exception {
        boolean useProxy = (securityLevel == 1 || securityLevel == 3);

        if (useProxy) {
            socket = new Socket("localhost", 8889);
        } else {
            socket = new Socket(host, port);
        }

        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        writer = new PrintWriter(socket.getOutputStream(), true);
    }

    public void send(String command, String username, String event, String emoji) throws Exception {
        String message = command + "|" + username + "|" + event + "|" + emoji;

        if (securityLevel == 0 || securityLevel == 1) {
            writer.println(message);
        } else {
            String encoded = Base64.getEncoder().encodeToString(message.getBytes("UTF-8"));
            writer.println(encoded);
        }
    }

    public String[] receive() throws Exception {
        String line = reader.readLine();
        if (line == null) return null;

        String decoded;
        try {
            decoded = new String(Base64.getDecoder().decode(line), "UTF-8");
        } catch (IllegalArgumentException e) {
            decoded = line;
        }

        return decoded.split("\\|");
    }

    public void close() throws Exception {
        if (socket != null) socket.close();
    }
}