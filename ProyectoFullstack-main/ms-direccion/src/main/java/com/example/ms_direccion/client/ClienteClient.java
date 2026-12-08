package com.example.ms_direccion.client;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class ClienteClient {

    private final WebClient webClient;

    public ClienteClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public Object obtenerCliente(Long clienteId, String token) {
        try {
            return webClient.get()
                    .uri("http://localhost:8086/api/clientes/{id}", clienteId)
                    .header(HttpHeaders.AUTHORIZATION, token)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
        } catch (Exception ex) {
            throw new RuntimeException("No se pudo obtener el cliente");
        }
    }
}