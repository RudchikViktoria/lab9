package org.example.demo.gui;

import org.example.demo.client.MessageClient;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MainController {

    @FXML private TextField usernameField;
    @FXML private ComboBox<String> levelCombo;
    @FXML private Label statusLabel;
    @FXML private TextField eventField;
    @FXML private TextField statsField;
    @FXML private ComboBox<String> emojiCombo;
    @FXML private ComboBox<String> hideCombo;
    @FXML private TextArea statsArea;
    @FXML private TextArea logArea;

    private MessageClient client;
    private boolean connected = false;

    @FXML
    private void initialize() {
        levelCombo.getItems().addAll(
                "0 - Без защиты",
                "1 - Прокси",
                "2 - Туннель (Base64)",
                "3 - Прокси+туннель"
        );
        levelCombo.setValue("0 - Без защиты");

        emojiCombo.getItems().addAll("😊", "❤️", "👍", "🎉", "🔥", "😢", "😡", "🤔");
        emojiCombo.setValue("😊");
        hideCombo.getItems().addAll("😊", "❤️", "👍", "🎉", "🔥", "😢", "😡", "🤔");
        hideCombo.setValue("😊");
    }

    @FXML
    private void onConnect() {
        String name = usernameField.getText().trim();
        if (name.isEmpty()) { log("Введите имя"); return; }
        int level = Integer.parseInt(levelCombo.getValue().substring(0, 1));

        new Thread(() -> {
            try {
                if (client != null) client.close();
                client = new MessageClient(level);
                client.connect("localhost", 8888);
                client.send("REGISTER", name, "", "");
                String[] resp = client.receive();

                if (resp != null && resp[0].equals("OK")) {
                    connected = true;
                    Platform.runLater(() -> {
                        statusLabel.setText("✓ " + name);
                        statusLabel.setStyle("-fx-text-fill: green");
                        log("Подключен уровень " + level);
                    });
                    startListener();
                } else {
                    Platform.runLater(() -> log("Ошибка регистрации"));
                }
            } catch (Exception e) {
                Platform.runLater(() -> log("Ошибка: " + e.getMessage()));
            }
        }).start();
    }

    private void startListener() {
        new Thread(() -> {
            try {
                while (connected && client != null) {
                    String[] msg = client.receive();
                    if (msg == null) break;
                    Platform.runLater(() -> {
                        if (msg[0].equals("STATS_RESULT")) {
                            String data = msg.length > 3 ? msg[3] : "";
                            statsArea.setText(data.isEmpty() ? "Нет реакций" : data.replace(",", "\n"));
                        } else if (msg[0].equals("OK")) {
                            log(msg.length > 1 ? msg[1] : "OK");
                        }
                    });
                }
            } catch (Exception e) {}
        }).start();
    }

    @FXML private void onSendReaction() {
        if (!connected) { log("Подключитесь"); return; }
        String event = eventField.getText().trim();
        if (event.isEmpty()) { log("Введите событие"); return; }
        try {
            client.send("REACT", "", event, emojiCombo.getValue());
            log("Отправлено: " + emojiCombo.getValue());
            eventField.clear();
        } catch (Exception e) { log("Ошибка: " + e.getMessage()); }
    }

    @FXML private void onShowStats() {
        if (!connected) { log("Подключитесь"); return; }
        String event = statsField.getText().trim();
        if (event.isEmpty()) { log("Введите событие"); return; }
        try {
            client.send("STATS", "", event, "");
            log("Статистика: " + event);
        } catch (Exception e) { log("Ошибка: " + e.getMessage()); }
    }

    @FXML private void onHideReaction() {
        if (!connected) { log("Подключитесь"); return; }
        try {
            client.send("HIDE_REACT", "", "", hideCombo.getValue());
            log("Скрыта: " + hideCombo.getValue());
        } catch (Exception e) { log("Ошибка: " + e.getMessage()); }
    }

    @FXML private void onDisconnect() {
        connected = false;
        try { if (client != null) client.close(); } catch (Exception e) {}
        statusLabel.setText("Не подключен");
        log("Отключен");
    }

    private void log(String msg) {
        Platform.runLater(() -> {
            String time = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
            logArea.appendText("[" + time + "] " + msg + "\n");
        });
    }
}