package org.example.demo.proxy;

import java.io.*;
import java.net.*;

public class ProxyServer {
    private static final int PROXY_PORT = 8889;
    private static final String TARGET_HOST = "localhost";
    private static final int TARGET_PORT = 8888;

    public static void start() {
        new Thread(() -> {
            try (ServerSocket ss = new ServerSocket(PROXY_PORT)) {
                System.out.println("Прокси на порту " + PROXY_PORT);
                while (true) {
                    Socket client = ss.accept();
                    new Thread(() -> {
                        try (Socket server = new Socket(TARGET_HOST, TARGET_PORT)) {
                            byte[] buf = new byte[8192];
                            while (true) {
                                int len = client.getInputStream().read(buf);
                                if (len == -1) break;
                                server.getOutputStream().write(buf, 0, len);
                                server.getOutputStream().flush();

                                len = server.getInputStream().read(buf);
                                if (len == -1) break;
                                client.getOutputStream().write(buf, 0, len);
                                client.getOutputStream().flush();
                            }
                        } catch (Exception e) {}
                    }).start();
                }
            } catch (Exception e) {}
        }).start();
    }

    public static void main(String[] args) {
        start();
        System.out.println("Прокси запущен. Нажмите Enter для остановки...");
        try {
            System.in.read();
        } catch (Exception e) {}
        System.exit(0);
    }
}