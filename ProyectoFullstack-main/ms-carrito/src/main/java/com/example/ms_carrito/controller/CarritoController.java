package com.example.ms_carrito.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.ms_carrito.dto.ActualizarCantidadRequest;
import com.example.ms_carrito.dto.AgregarItemRequest;
import com.example.ms_carrito.dto.ApiResponse;
import com.example.ms_carrito.dto.CarritoRequest;
import com.example.ms_carrito.dto.CarritoResponse;
import com.example.ms_carrito.service.CarritoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/carritos")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService service;

    @PostMapping
    public ResponseEntity<ApiResponse<CarritoResponse>> crear(
            @Valid @RequestBody CarritoRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.status(201).body(
                ApiResponse.<CarritoResponse>builder()
                        .success(true)
                        .message("Carrito creado")
                        .data(service.crear(dto, token))
                        .build()
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CarritoResponse>>> listar(
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<List<CarritoResponse>>builder()
                        .success(true)
                        .message("Lista de carritos")
                        .data(service.listar(token))
                        .build()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CarritoResponse>> obtener(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<CarritoResponse>builder()
                        .success(true)
                        .message("Carrito encontrado")
                        .data(service.obtener(id, token))
                        .build()
        );
    }

    @PostMapping("/{carritoId}/items")
    public ResponseEntity<ApiResponse<CarritoResponse>> agregarItem(
            @PathVariable Long carritoId,
            @Valid @RequestBody AgregarItemRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<CarritoResponse>builder()
                        .success(true)
                        .message("Item agregado al carrito")
                        .data(service.agregarItem(carritoId, dto, token))
                        .build()
        );
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CarritoResponse>> actualizarCantidad(
            @PathVariable Long itemId,
            @Valid @RequestBody ActualizarCantidadRequest dto,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<CarritoResponse>builder()
                        .success(true)
                        .message("Cantidad actualizada")
                        .data(service.actualizarCantidad(itemId, dto, token))
                        .build()
        );
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CarritoResponse>> quitarItem(
            @PathVariable Long itemId,
            @RequestHeader("Authorization") String token) {

        return ResponseEntity.ok(
                ApiResponse.<CarritoResponse>builder()
                        .success(true)
                        .message("Item eliminado del carrito")
                        .data(service.quitarItem(itemId, token))
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {

        service.eliminar(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Carrito eliminado")
                        .build()
        );
    }
}