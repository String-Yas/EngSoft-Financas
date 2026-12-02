package com.engsoft.account;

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

public class AccountHttpServer {
    private final int port;
    private final AccountService service;
    private HttpServer server;

    public AccountHttpServer(int port, AccountService service) {
        this.port = port;
        this.service = service;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/contas", new ContasHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("[AccountService] Rodando na porta " + port);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private class ContasHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            try {
                // GET /contas -> Lista contas
                if ("GET".equalsIgnoreCase(method) && path.matches("^/contas/?$")) {
                    Collection<ContaBancaria> contas = service.listarContas();
                    StringBuilder sb = new StringBuilder("[");
                    int i = 0;
                    for (ContaBancaria c : contas) {
                        if (i++ > 0) sb.append(",");
                        sb.append(c.toJson());
                    }
                    sb.append("]");
                    sendResponse(exchange, 200, sb.toString());
                    return;
                }

                // POST /contas -> Cria conta
                if ("POST".equalsIgnoreCase(method) && path.matches("^/contas/?$")) {
                    String body = readBody(exchange);
                    Map<String, String> json = parseSimpleJson(body);

                    String id = json.get("id");
                    String banco = json.get("banco");
                    String agencia = json.get("agencia");
                    String numeroConta = json.get("numeroConta");
                    double saldo = Double.parseDouble(json.getOrDefault("saldo", "0.0"));

                    ContaBancaria criada = service.criarConta(id, banco, agencia, numeroConta, saldo);
                    sendResponse(exchange, 201, criada.toJson());
                    return;
                }

                // GET /contas/{id} -> Detalhes da conta
                Matcher mDetalhes = Pattern.compile("^/contas/([a-zA-Z0-9-]+)/?$").matcher(path);
                if ("GET".equalsIgnoreCase(method) && mDetalhes.matches()) {
                    String id = mDetalhes.group(1);
                    ContaBancaria c = service.buscarConta(id);
                    if (c == null) {
                        sendResponse(exchange, 404, "{\"erro\":\"Conta com ID " + id + " nao encontrada.\"}");
                    } else {
                        sendResponse(exchange, 200, c.toJson());
                    }
                    return;
                }

                // GET /contas/{id}/extrato -> Consulta extrato
                Matcher mExtrato = Pattern.compile("^/contas/([a-zA-Z0-9-]+)/extrato/?$").matcher(path);
                if ("GET".equalsIgnoreCase(method) && mExtrato.matches()) {
                    String id = mExtrato.group(1);
                    List<Lancamento> extrato = service.consultarExtrato(id);
                    StringBuilder sb = new StringBuilder("[");
                    for (int i = 0; i < extrato.size(); i++) {
                        if (i > 0) sb.append(",");
                        sb.append(extrato.get(i).toJson());
                    }
                    sb.append("]");
                    sendResponse(exchange, 200, sb.toString());
                    return;
                }

                // POST /contas/{id}/lancamentos -> Credita ou Debita da conta
                Matcher mLancamento = Pattern.compile("^/contas/([a-zA-Z0-9-]+)/lancamentos/?$").matcher(path);
                if ("POST".equalsIgnoreCase(method) && mLancamento.matches()) {
                    String id = mLancamento.group(1);
                    String body = readBody(exchange);
                    Map<String, String> json = parseSimpleJson(body);

                    String descricao = json.get("descricao");
                    double valor = Double.parseDouble(json.getOrDefault("valor", "0.0"));
                    String tipo = json.get("tipo");

                    Lancamento lancamento = service.registrarLancamento(id, descricao, valor, tipo);
                    sendResponse(exchange, 201, lancamento.toJson());
                    return;
                }

                sendResponse(exchange, 404, "{\"erro\":\"Endpoint nao encontrado: " + path + "\"}");

            } catch (NoSuchElementException e) {
                sendResponse(exchange, 404, "{\"erro\":\"" + e.getMessage() + "\"}");
            } catch (IllegalStateException e) {
                sendResponse(exchange, 422, "{\"erro\":\"" + e.getMessage() + "\"}");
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
        int port = (portEnv != null && !portEnv.isBlank()) ? Integer.parseInt(portEnv.trim()) : 8081;
        AccountService service = new AccountService();
        AccountHttpServer server = new AccountHttpServer(port, service);
        server.start();
        System.out.println("Account Service em execucao na porta " + port + ". Pressione Ctrl+C para encerrar.");
    }
}
