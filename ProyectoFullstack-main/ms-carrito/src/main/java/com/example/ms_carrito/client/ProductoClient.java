package com.example.ms_carrito.client;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class ProductoClient {

    private final WebClient webClient;

    public ProductoClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public Object obtenerProducto(Long productoId, String token) {
        try {
            return webClient.get()
                    .uri("http://localhost:8084/api/productos/{id}", productoId)
                    .header(HttpHeaders.AUTHORIZATION, token)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
        } catch (Exception ex) {
            throw new RuntimeException("No se pudo obtener el producto");
        }
    }
}