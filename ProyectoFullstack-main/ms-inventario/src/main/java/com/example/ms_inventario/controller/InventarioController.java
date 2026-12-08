package com.example.ms_inventario.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ms_inventario.dto.AjusteStockRequest;
import com.example.ms_inventario.dto.ApiResponse;
import com.example.ms_inventario.dto.InventarioRequest;
import com.example.ms_inventario.dto.InventarioResponse;
import com.example.ms_inventario.service.InventarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inventarios")
@RequiredArgsConstructor
public class InventarioController {

    private final InventarioService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<InventarioResponse>> crear(
            @Valid @RequestBody InventarioRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.status(201).body(
                ApiResponse.<InventarioResponse>builder()
                        .success(true)
                        .message("Inventario creado")
                        .data(service.crear(dto, token))
                        .build()
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<List<InventarioResponse>>> listar(
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<List<InventarioResponse>>builder()
                        .success(true)
                        .message("Lista de inventarios")
                        .data(service.listar(token))
                        .build()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<InventarioResponse>> obtener(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<InventarioResponse>builder()
                        .success(true)
                        .message("Inventario encontrado")
                        .data(service.obtener(id, token))
                        .build()
        );
    }

    @GetMapping("/producto/{productoId}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<InventarioResponse>> obtenerPorProductoId(
            @PathVariable Long productoId,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<InventarioResponse>builder()
                        .success(true)
                        .message("Inventario encontrado por producto")
                        .data(service.obtenerPorProductoId(productoId, token))
                        .build()
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ApiResponse<InventarioResponse>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody InventarioRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<InventarioResponse>builder()
                        .success(true)
                        .message("Inventario actualizado")
                        .data(service.actualizar(id, dto, token))
                        .build()
        );
    }

    @PatchMapping("/producto/{productoId}/sumar")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ApiResponse<InventarioResponse>> aumentarStock(
            @PathVariable Long productoId,
            @Valid @RequestBody AjusteStockRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<InventarioResponse>builder()
                        .success(true)
                        .message("Stock aumentado")
                        .data(service.aumentarStock(productoId, dto, token))
                        .build()
        );
    }

    @PatchMapping("/producto/{productoId}/descontar")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ApiResponse<InventarioResponse>> descontarStock(
            @PathVariable Long productoId,
            @Valid @RequestBody AjusteStockRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<InventarioResponse>builder()
                        .success(true)
                        .message("Stock descontado")
                        .data(service.descontarStock(productoId, dto, token))
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {

        service.eliminar(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Inventario eliminado")
                        .build()
        );
    }
}