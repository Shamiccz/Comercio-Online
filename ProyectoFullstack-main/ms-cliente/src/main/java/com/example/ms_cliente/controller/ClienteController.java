package com.example.ms_cliente.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.ms_cliente.dto.ApiResponse;
import com.example.ms_cliente.dto.ClienteRequest;
import com.example.ms_cliente.dto.ClienteResponse;
import com.example.ms_cliente.service.ClienteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService service;

    @PostMapping
    public ResponseEntity<ApiResponse<ClienteResponse>> crear(@Valid @RequestBody ClienteRequest dto) {
        return ResponseEntity.status(201).body(
                ApiResponse.<ClienteResponse>builder()
                        .success(true)
                        .message("Cliente creado")
                        .data(service.crear(dto))
                        .build()
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ClienteResponse>>> listar() {
        return ResponseEntity.ok(
                ApiResponse.<List<ClienteResponse>>builder()
                        .success(true)
                        .message("Lista de clientes")
                        .data(service.listar())
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ClienteResponse>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.<ClienteResponse>builder()
                        .success(true)
                        .message("Cliente encontrado")
                        .data(service.obtener(id))
                        .build()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ClienteResponse>> actualizar(@PathVariable Long id,
                                                                   @Valid @RequestBody ClienteRequest dto) {
        return ResponseEntity.ok(
                ApiResponse.<ClienteResponse>builder()
                        .success(true)
                        .message("Cliente actualizado")
                        .data(service.actualizar(id, dto))
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Cliente eliminado")
                        .build()
        );
    }
}