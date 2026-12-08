package com.example.ms_pagos.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.ms_pagos.dto.ActualizarEstadoPagosRequest;
import com.example.ms_pagos.dto.ApiResponse;
import com.example.ms_pagos.dto.PagosRequest;
import com.example.ms_pagos.dto.PagosResponse;
import com.example.ms_pagos.service.PagosService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagosController {

    private final PagosService service;

    @PostMapping
    public ResponseEntity<ApiResponse<PagosResponse>> crear(
            @Valid @RequestBody PagosRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.status(201).body(
                ApiResponse.<PagosResponse>builder()
                        .success(true)
                        .message("Pago registrado")
                        .data(service.crear(dto, token))
                        .build()
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PagosResponse>>> listar(
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<List<PagosResponse>>builder()
                        .success(true)
                        .message("Lista de pagos")
                        .data(service.listar(token))
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PagosResponse>> obtener(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<PagosResponse>builder()
                        .success(true)
                        .message("Pago encontrado")
                        .data(service.obtener(id, token))
                        .build()
        );
    }

    @GetMapping("/orden/{ordenId}")
    public ResponseEntity<ApiResponse<List<PagosResponse>>> listarPorOrden(
            @PathVariable Long ordenId,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<List<PagosResponse>>builder()
                        .success(true)
                        .message("Pagos de la orden")
                        .data(service.listarPorOrden(ordenId, token))
                        .build()
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse<PagosResponse>> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoPagosRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<PagosResponse>builder()
                        .success(true)
                        .message("Estado del pago actualizado")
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
                        .message("Pago eliminado")
                        .build()
        );
    }
}