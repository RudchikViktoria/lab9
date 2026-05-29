package org.example.demo.server;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class MessageServer {
    private static final int PORT = 8888;
    private static Map<String, List<String>> events = new ConcurrentHashMap<>();
    private static Set<String> hidden = ConcurrentHashMap.newKeySet();

    public static void start() {
        new Thread(() -> {
            try (ServerSocket ss = new ServerSocket(PORT)) {
                System.out.println("Сервер на порту " + PORT);
                while (true) {
                    Socket s = ss.accept();
                    new Thread(() -> handle(s)).start();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static void main(String[] args) {
        start();
        System.out.println("Сервер запущен. Нажмите Enter для остановки...");
        try {
            System.in.read();
        } catch (Exception e) {}
        System.exit(0);
    }

    private static void handle(Socket s) {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
            PrintWriter out = new PrintWriter(s.getOutputStream(), true);
            String name = null;

            String line;
            while ((line = in.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length < 2) continue;
                String cmd = p[0];

                if (cmd.equals("REGISTER")) {
                    name = p[1];
                    out.println("OK|" + name + " зарегистрирован");
                }
                else if (cmd.equals("REACT")) {
                    String event = p[2];
                    String emoji = p[3];
                    events.computeIfAbsent(event, k -> new ArrayList<>()).add(emoji);
                    out.println("OK|Реакция добавлена");
                }
                else if (cmd.equals("STATS")) {
                    String event = p[2];
                    List<String> list = events.getOrDefault(event, new ArrayList<>());
                    Map<String, Integer> stats = new HashMap<>();
                    for (String e : list) {
                        if (!hidden.contains(e)) {
                            stats.put(e, stats.getOrDefault(e, 0) + 1);
                        }
                    }
                    StringBuilder sb = new StringBuilder();
                    for (Map.Entry<String, Integer> e : stats.entrySet()) {
                        sb.append(e.getKey()).append(":").append(e.getValue()).append(",");
                    }
                    String res = sb.length() > 0 ? sb.substring(0, sb.length()-1) : "";
                    out.println("STATS_RESULT|||" + res);
                }
                else if (cmd.equals("HIDE_REACT")) {
                    String emoji = p[3];
                    hidden.add(emoji);
                    out.println("OK|Скрыто");
                }
            }
        } catch (Exception e) {}
    }
}