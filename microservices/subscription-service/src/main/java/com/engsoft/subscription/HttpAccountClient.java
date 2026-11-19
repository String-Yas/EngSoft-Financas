package com.engsoft.subscription;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HttpAccountClient implements AccountClient {
    private final String baseUrl;
    private final HttpClient httpClient;

    public HttpAccountClient(String baseUrl) {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
    }

    @Override
    public String registrarDebito(String contaId, String descricao, double valor) throws IOException, InterruptedException {
        String url = baseUrl + "/contas/" + contaId + "/lancamentos";
        String payload = "{\"descricao\":\"" + escape(descricao) + "\",\"valor\":" + valor + ",\"tipo\":\"SAIDA\"}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return response.body();
        } else {
            throw new IOException("Falha no debito junto ao Account Service (HTTP " + response.statusCode() + "): " + response.body());
        }
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\"", "\\\"");
    }
}
