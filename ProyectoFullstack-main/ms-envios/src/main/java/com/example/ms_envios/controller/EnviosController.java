package com.example.ms_envios.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.ms_envios.dto.ActualizarEstadoEnviosRequest;
import com.example.ms_envios.dto.ApiResponse;
import com.example.ms_envios.dto.EnviosRequest;
import com.example.ms_envios.dto.EnviosResponse;
import com.example.ms_envios.service.EnviosService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/envios")
@RequiredArgsConstructor
public class EnviosController {

    private final EnviosService service;

    @PostMapping
    public ResponseEntity<ApiResponse<EnviosResponse>> crear(
            @Valid @RequestBody EnviosRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.status(201).body(
                ApiResponse.<EnviosResponse>builder()
                        .success(true)
                        .message("Envio creado")
                        .data(service.crear(dto, token))
                        .build()
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EnviosResponse>>> listar(
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<List<EnviosResponse>>builder()
                        .success(true)
                        .message("Lista de envios")
                        .data(service.listar(token))
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EnviosResponse>> obtener(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<EnviosResponse>builder()
                        .success(true)
                        .message("Envio encontrado")
                        .data(service.obtener(id, token))
                        .build()
        );
    }

    @GetMapping("/orden/{ordenId}")
    public ResponseEntity<ApiResponse<List<EnviosResponse>>> listarPorOrden(
            @PathVariable Long ordenId,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<List<EnviosResponse>>builder()
                        .success(true)
                        .message("Envios de la orden")
                        .data(service.listarPorOrden(ordenId, token))
                        .build()
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse<EnviosResponse>> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoEnviosRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<EnviosResponse>builder()
                        .success(true)
                        .message("Estado del envio actualizado")
                        .data(service.actualizarEstado(id, dto, token))
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        service.eliminar(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Envio eliminado")
                        .build()
        );
    }
}