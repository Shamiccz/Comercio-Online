package com.example.ms_envios.client;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class DireccionClient {

    private final WebClient webClient;

    public DireccionClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public Object obtenerDireccion(Long direccionId, String token) {
        try {
            return webClient.get()
                    .uri("http://localhost:8087/api/direcciones/{id}", direccionId)
                    .header(HttpHeaders.AUTHORIZATION, token)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
        } catch (Exception ex) {
            throw new RuntimeException("No se pudo obtener la direccion");
        }
    }
}