package com.example.ms_orden.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.ms_orden.dto.ApiResponse;
import com.example.ms_orden.dto.OrdenRequest;
import com.example.ms_orden.dto.OrdenResponse;
import com.example.ms_orden.service.OrdenService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
public class OrdenController {

    private final OrdenService service;

    @PostMapping
    public ResponseEntity<ApiResponse<OrdenResponse>> crear(
            @Valid @RequestBody OrdenRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.status(201).body(
                ApiResponse.<OrdenResponse>builder()
                        .success(true)
                        .message("Orden creada")
                        .data(service.crear(dto, token))
                        .build()
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrdenResponse>>> listar(
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<List<OrdenResponse>>builder()
                        .success(true)
                        .message("Lista de ordenes")
                        .data(service.listar(token))
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrdenResponse>> obtener(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<OrdenResponse>builder()
                        .success(true)
                        .message("Orden encontrada")
                        .data(service.obtener(id, token))
                        .build()
        );
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<ApiResponse<List<OrdenResponse>>> listarPorCliente(
            @PathVariable Long clienteId,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<List<OrdenResponse>>builder()
                        .success(true)
                        .message("Ordenes del cliente")
                        .data(service.listarPorCliente(clienteId, token))
                        .build()
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse<OrdenResponse>> actualizarEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<OrdenResponse>builder()
                        .success(true)
                        .message("Estado actualizado")
                        .data(service.actualizarEstado(id, body.get("estado"), token))
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {

        service.eliminar(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Orden eliminada")
                        .build()
        );
    }
}