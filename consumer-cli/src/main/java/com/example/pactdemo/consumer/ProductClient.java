package com.example.pactdemo.consumer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Optional;

/** Client HTTP du service "product-service". */
public class ProductClient {

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String baseUrl;

    public ProductClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public Optional<Product> findById(long id) throws IOException, InterruptedException {
        HttpResponse<String> res = get("/products/" + id);
        return switch (res.statusCode()) {
            case 200 -> Optional.of(mapper.readValue(res.body(), Product.class));
            case 404 -> Optional.empty();
            default -> throw new IOException("Statut inattendu : " + res.statusCode());
        };
    }

    public List<Product> findAll() throws IOException, InterruptedException {
        HttpResponse<String> res = get("/products");
        if (res.statusCode() != 200) {
            throw new IOException("Statut inattendu : " + res.statusCode());
        }
        return mapper.readValue(res.body(), new TypeReference<List<Product>>() { });
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Accept", "application/json")
                .GET()
                .build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
