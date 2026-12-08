package com.example.ms_envios.client;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class OrdenClient {

    private final WebClient webClient;

    public OrdenClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public Object obtenerOrden(Long ordenId, String token) {
        try {
            return webClient.get()
                    .uri("http://localhost:8089/api/ordenes/{id}", ordenId)
                    .header(HttpHeaders.AUTHORIZATION, token)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
        } catch (Exception ex) {
            throw new RuntimeException("No se pudo obtener la orden");
        }
    }
}