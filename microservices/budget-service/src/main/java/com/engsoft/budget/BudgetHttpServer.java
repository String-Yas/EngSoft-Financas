package com.engsoft.budget;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BudgetHttpServer {
    private final int port;
    private final BudgetService service;
    private HttpServer server;

    public BudgetHttpServer(int port, BudgetService service) {
        this.port = port;
        this.service = service;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/metas", new MetasHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("[BudgetService] Rodando na porta " + port);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private class MetasHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            try {
                // GET /metas/alertas -> Lista metas que estouraram o teto
                if ("GET".equalsIgnoreCase(method) && path.matches("^/metas/alertas/?$")) {
                    List<Meta> estouradas = service.listarMetasEstouradas();
                    StringBuilder sb = new StringBuilder("[");
                    for (int i = 0; i < estouradas.size(); i++) {
                        if (i > 0) sb.append(",");
                        sb.append(estouradas.get(i).toJson());
                    }
                    sb.append("]");
                    sendResponse(exchange, 200, sb.toString());
                    return;
                }

                // GET /metas -> Lista todas as metas
                if ("GET".equalsIgnoreCase(method) && path.matches("^/metas/?$")) {
                    Collection<Meta> metas = service.listarMetas();
                    StringBuilder sb = new StringBuilder("[");
                    int i = 0;
                    for (Meta m : metas) {
                        if (i++ > 0) sb.append(",");
                        sb.append(m.toJson());
                    }
                    sb.append("]");
                    sendResponse(exchange, 200, sb.toString());
                    return;
                }

                // POST /metas -> Define/cadastra meta
                if ("POST".equalsIgnoreCase(method) && path.matches("^/metas/?$")) {
                    String body = readBody(exchange);
                    Map<String, String> json = parseSimpleJson(body);

                    String categoria = json.get("categoria");
                    double valorLimite = Double.parseDouble(json.getOrDefault("valorLimite", "0.0"));

                    Meta criada = service.definirMeta(categoria, valorLimite);
                    sendResponse(exchange, 201, criada.toJson());
                    return;
                }

                // POST /metas/{categoria}/gastos -> Registra consumo de orçamento
                Matcher mGasto = Pattern.compile("^/metas/([a-zA-Z0-9_-]+)/gastos/?$").matcher(path);
                if ("POST".equalsIgnoreCase(method) && mGasto.matches()) {
                    String categoria = mGasto.group(1);
                    String body = readBody(exchange);
                    Map<String, String> json = parseSimpleJson(body);

                    double valor = Double.parseDouble(json.getOrDefault("valor", "0.0"));
                    Meta atualizada = service.registrarGasto(categoria, valor);
                    sendResponse(exchange, 200, atualizada.toJson());
                    return;
                }

                // GET /metas/{categoria} -> Consulta meta específica
                Matcher mCat = Pattern.compile("^/metas/([a-zA-Z0-9_-]+)/?$").matcher(path);
                if ("GET".equalsIgnoreCase(method) && mCat.matches()) {
                    String categoria = mCat.group(1);
                    Meta m = service.buscarMeta(categoria);
                    if (m == null) {
                        sendResponse(exchange, 404, "{\"erro\":\"Meta para categoria " + categoria + " nao encontrada.\"}");
                    } else {
                        sendResponse(exchange, 200, m.toJson());
                    }
                    return;
                }

                sendResponse(exchange, 404, "{\"erro\":\"Endpoint nao encontrado: " + path + "\"}");

            } catch (NoSuchElementException e) {
                sendResponse(exchange, 404, "{\"erro\":\"" + e.getMessage() + "\"}");
            } catch (IllegalArgumentException e) {
                sendResponse(exchange, 400, "{\"erro\":\"" + e.getMessage() + "\"}");
            } catch (Exception e) {
                sendResponse(exchange, 500, "{\"erro\":\"Erro interno: " + e.getMessage() + "\"}");
            }
        }
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    public static Map<String, String> parseSimpleJson(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null || json.trim().isEmpty()) return map;
        String content = json.trim();
        if (content.startsWith("{")) content = content.substring(1);
        if (content.endsWith("}")) content = content.substring(0, content.length() - 1);

        String[] pairs = content.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String pair : pairs) {
            String[] kv = pair.split(":(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
            if (kv.length == 2) {
                String key = kv[0].trim().replaceAll("^\"|\"$", "");
                String val = kv[1].trim().replaceAll("^\"|\"$", "");
                map.put(key, val);
            }
        }
        return map;
    }

    public static void main(String[] args) throws IOException {
        String portEnv = System.getenv("PORT");
        int port = (portEnv != null && !portEnv.isBlank()) ? Integer.parseInt(portEnv.trim()) : 8082;
        BudgetService service = new BudgetService();
        BudgetHttpServer server = new BudgetHttpServer(port, service);
        server.start();
        System.out.println("Budget Service em execucao na porta " + port + ". Pressione Ctrl+C para encerrar.");
    }
}
