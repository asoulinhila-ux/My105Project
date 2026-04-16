package com.my105platform;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;

public class Server {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/report", new ReportHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("שרת 105 פועל על http://localhost:8080/api/report (UTF-8 Hebrew support)");
        System.out.println("לחץ Enter להפסקה...");
        System.in.read();
        server.stop(1);
    }
}
