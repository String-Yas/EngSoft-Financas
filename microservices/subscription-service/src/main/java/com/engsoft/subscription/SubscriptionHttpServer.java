package com.engsoft.subscription;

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

public class SubscriptionHttpServer {
    private final int port;
    private final SubscriptionService service;
    private HttpServer server;

    public SubscriptionHttpServer(int port, SubscriptionService service) {
        this.port = port;
        this.service = service;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/assinaturas", new AssinaturasHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("[SubscriptionService] Rodando na porta " + port);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private class AssinaturasHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            try {
                // GET /assinaturas/total-mensal -> Custo fixo somado de assinaturas ativas
                if ("GET".equalsIgnoreCase(method) && path.matches("^/assinaturas/total-mensal/?$")) {
                    double total = service.calcularGastoTotalMensal();
                    sendResponse(exchange, 200, "{\"totalMensal\":" + total + "}");
                    return;
                }

                // GET /assinaturas -> Listar todas as assinaturas
                if ("GET".equalsIgnoreCase(method) && path.matches("^/assinaturas/?$")) {
                    Collection<Assinatura> assinaturas = service.listarAssinaturas();
                    StringBuilder sb = new StringBuilder("[");
                    int i = 0;
                    for (Assinatura a : assinaturas) {
                        if (i++ > 0) sb.append(",");
                        sb.append(a.toJson());
                    }
                    sb.append("]");
                    sendResponse(exchange, 200, sb.toString());
                    return;
                }

                // POST /assinaturas -> Cadastrar assinatura
                if ("POST".equalsIgnoreCase(method) && path.matches("^/assinaturas/?$")) {
                    String body = readBody(exchange);
                    Map<String, String> json = parseSimpleJson(body);

                    String id = json.get("id");
                    String nome = json.get("nome");
                    double valorMensal = Double.parseDouble(json.getOrDefault("valorMensal", "0.0"));
                    String contaDebitoId = json.get("contaDebitoId");

                    Assinatura criada = service.cadastrarAssinatura(id, nome, valorMensal, contaDebitoId);
                    sendResponse(exchange, 201, criada.toJson());
                    return;
                }

                // GET /assinaturas/{id} -> Detalhes da assinatura
                Matcher mDetalhes = Pattern.compile("^/assinaturas/([a-zA-Z0-9-]+)/?$").matcher(path);
                if ("GET".equalsIgnoreCase(method) && mDetalhes.matches()) {
                    String id = mDetalhes.group(1);
                    Assinatura a = service.buscarAssinatura(id);
                    if (a == null) {
                        sendResponse(exchange, 404, "{\"erro\":\"Assinatura com ID " + id + " nao encontrada.\"}");
                    } else {
                        sendResponse(exchange, 200, a.toJson());
                    }
                    return;
                }

                // PUT /assinaturas/{id}/status -> Ativar ou pausar assinatura
                Matcher mStatus = Pattern.compile("^/assinaturas/([a-zA-Z0-9-]+)/status/?$").matcher(path);
                if ("PUT".equalsIgnoreCase(method) && mStatus.matches()) {
                    String id = mStatus.group(1);
                    String body = readBody(exchange);
                    Map<String, String> json = parseSimpleJson(body);
                    boolean ativa = Boolean.parseBoolean(json.getOrDefault("ativa", "true"));

                    Assinatura atualizada = service.alternarStatus(id, ativa);
                    sendResponse(exchange, 200, atualizada.toJson());
                    return;
                }

                // POST /assinaturas/{id}/processar-cobranca -> Realiza a comunicação REST com Account Service
                Matcher mCobranca = Pattern.compile("^/assinaturas/([a-zA-Z0-9-]+)/processar-cobranca/?$").matcher(path);
                if ("POST".equalsIgnoreCase(method) && mCobranca.matches()) {
                    String id = mCobranca.group(1);
                    String resultado = service.processarCobranca(id);
                    sendResponse(exchange, 200, resultado);
                    return;
                }

                sendResponse(exchange, 404, "{\"erro\":\"Endpoint nao encontrado: " + path + "\"}");

            } catch (NoSuchElementException e) {
                sendResponse(exchange, 404, "{\"erro\":\"" + e.getMessage() + "\"}");
            } catch (IllegalStateException e) {
                sendResponse(exchange, 422, "{\"erro\":\"" + e.getMessage() + "\"}");
            } catch (IllegalArgumentException e) {
                sendResponse(exchange, 400, "{\"erro\":\"" + e.getMessage() + "\"}");
            } catch (IOException e) {
                // Falha na comunicacao com o outro servico (503 Service Unavailable / Gateway Error)
                sendResponse(exchange, 503, "{\"erro\":\"Falha de integracao REST com Account Service: " + e.getMessage() + "\"}");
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
        int port = (portEnv != null && !portEnv.isBlank()) ? Integer.parseInt(portEnv.trim()) : 8083;
        String accountEnv = System.getenv("ACCOUNT_SERVICE_URL");
        String accountBaseUrl = (accountEnv != null && !accountEnv.isBlank())
                ? accountEnv.trim()
                : System.getProperty("account.service.url", "http://localhost:8081");
        if (!accountBaseUrl.startsWith("http://") && !accountBaseUrl.startsWith("https://")) {
            accountBaseUrl = "http://" + accountBaseUrl;
        }
        AccountClient client = new HttpAccountClient(accountBaseUrl);
        SubscriptionService service = new SubscriptionService(client);
        SubscriptionHttpServer server = new SubscriptionHttpServer(port, service);
        server.start();
        System.out.println("Subscription Service em execucao na porta " + port + " conectando ao Account em " + accountBaseUrl + ". Pressione Ctrl+C para encerrar.");
    }
}
