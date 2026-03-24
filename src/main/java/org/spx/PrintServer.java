package org.spx;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.net.InetSocketAddress;
import java.util.Base64;

public class PrintServer {

    private HttpServer server;

    public void start(int port, Config cfg) throws Exception {

        stop(); // detener si ya había un servidor corriendo

        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/raw", exchange -> handleRaw(exchange, cfg));
        server.start();

        System.out.println("Servidor iniciado en puerto: " + port);
    }

    private void handleRaw(HttpExchange exchange, Config cfg) {

        try {
            String origin = exchange.getRequestHeaders().getFirst("Origin");

            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", origin);
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, X-Key");

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            if (!exchange.getRequestMethod().equals("POST")) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            // Autenticación
            String apiKey = exchange.getRequestHeaders().getFirst("X-Key");
            if (apiKey == null || !apiKey.equals(cfg.apiKey)) {
                exchange.sendResponseHeaders(401, -1);
                return;
            }

            // host permitido
            if (origin != null && !origin.contains(cfg.host)) {
                exchange.sendResponseHeaders(403, -1);
                return;
            }

            byte[] body = exchange.getRequestBody().readAllBytes();
            byte[] raw;

            String ct = exchange.getRequestHeaders().getFirst("Content-Type");

            if (ct != null && ct.contains("application/json")) {
                String json = new String(body);
                String b64 = json.replace("{", "")
                        .replace("}", "")
                        .replace("\"", "")
                        .split(":")[1];
                raw = java.util.Base64.getDecoder().decode(b64);
            } else {
                raw = body;
            }

            Printer.sendRawToPrinter("TM-T", raw); // ojo, esto se puede cambiar por un seleccionable

            byte[] ok = "OK".getBytes();
            exchange.sendResponseHeaders(200, ok.length);
            exchange.getResponseBody().write(ok);
            exchange.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }
}
