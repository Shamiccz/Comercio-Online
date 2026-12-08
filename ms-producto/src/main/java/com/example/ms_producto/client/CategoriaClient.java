package com.example.ms_producto.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import com.example.ms_producto.dto.ApiResponse;
import com.example.ms_producto.dto.CategoriaResponse;

import lombok.RequiredArgsConstructor;


@Component
@RequiredArgsConstructor
public class CategoriaClient {

    private final WebClient webClient;

    // URL de ms-categoria configurable (en Docker/Kubernetes se define con CATEGORIA_URL)
    @Value("${categoria.service.url}")
    private String baseUrl;

    // Consulta la categoria en ms-categoria reenviando el token del usuario.
    // Antes este metodo lanzaba UnsupportedOperationException y ms-producto
    // respondia error 500 al crear, obtener o listar productos.
    public CategoriaResponse obtenerCategoria(Long id, String token) {

        ApiResponse<CategoriaResponse> response = webClient.get()
                .uri(baseUrl + "/api/categorias/" + id)
                .header("Authorization", token)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<ApiResponse<CategoriaResponse>>() {})
                .block();

        return response != null ? response.getData() : null;
    }
}
