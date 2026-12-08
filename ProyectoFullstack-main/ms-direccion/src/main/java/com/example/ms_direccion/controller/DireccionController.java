package com.example.ms_direccion.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.ms_direccion.dto.ApiResponse;
import com.example.ms_direccion.dto.DireccionRequest;
import com.example.ms_direccion.dto.DireccionResponse;
import com.example.ms_direccion.service.DireccionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/direcciones")
@RequiredArgsConstructor
public class DireccionController {

    private final DireccionService service;

    @PostMapping
    public ResponseEntity<ApiResponse<DireccionResponse>> crear(
            @Valid @RequestBody DireccionRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.status(201).body(
                ApiResponse.<DireccionResponse>builder()
                        .success(true)
                        .message("Direccion creada")
                        .data(service.crear(dto, token))
                        .build()
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DireccionResponse>>> listar(
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<List<DireccionResponse>>builder()
                        .success(true)
                        .message("Lista de direcciones")
                        .data(service.listar(token))
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DireccionResponse>> obtener(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<DireccionResponse>builder()
                        .success(true)
                        .message("Direccion encontrada")
                        .data(service.obtener(id, token))
                        .build()
        );
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<ApiResponse<List<DireccionResponse>>> listarPorCliente(
            @PathVariable Long clienteId,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<List<DireccionResponse>>builder()
                        .success(true)
                        .message("Direcciones del cliente")
                        .data(service.listarPorCliente(clienteId, token))
                        .build()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DireccionResponse>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody DireccionRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<DireccionResponse>builder()
                        .success(true)
                        .message("Direccion actualizada")
                        .data(service.actualizar(id, dto, token))
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {

        service.eliminar(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Direccion eliminada")
                        .build()
        );
    }
}