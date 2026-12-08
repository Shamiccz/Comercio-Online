package com.example.ms_producto.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import com.example.ms_producto.dto.ApiResponse;
import com.example.ms_producto.dto.CategoriaResponse;

import lombok.RequiredArgsConstructor;


@Component
@RequiredArgsConstructor
public class CategoriaClient {

    private final WebClient webClient;

    // Antes estaba fija en "http://localhost:8083": dentro de un contenedor eso apunta
    // al propio contenedor y la llamada a ms-categoria falla. Ahora es configurable.
    @Value("${categoria.service.url}")
    private String baseUrl;

    public CategoriaResponse obtenerAutor(Long id, String token) {

        ApiResponse<CategoriaResponse> response = webClient.get()
                .uri(baseUrl + "/api/categorias/" + id)
                .header("Authorization", token)
                .retrieve()
                .bodyToMono(new org.springframework.core.ParameterizedTypeReference<ApiResponse<CategoriaResponse>>() {})
                .block();

        return response != null ? response.getData() : null;
    }

    public Object obtenerCategoria(Long categoriaId, String token) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'obtenerCategoria'");
    }
}
