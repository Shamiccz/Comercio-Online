package com.example.ms_categoria.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.example.ms_categoria.dto.ApiResponse;
import com.example.ms_categoria.dto.CategoriaRequest;
import com.example.ms_categoria.dto.CategoriaResponse;
import com.example.ms_categoria.service.CategoriaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
@Validated
public class CategoriaController {

    private final CategoriaService service;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoriaResponse>> crear(@Valid @RequestBody CategoriaRequest dto) {

        CategoriaResponse categoria = service.crear(dto);

        return ResponseEntity.status(201).body(
                ApiResponse.<CategoriaResponse>builder()
                        .success(true)
                        .message("Categoria creada")
                        .data(categoria)
                        .build()
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<List<CategoriaResponse>>> listar() {

        return ResponseEntity.ok(
                ApiResponse.<List<CategoriaResponse>>builder()
                        .success(true)
                        .message("Listado obtenido")
                        .data(service.listar())
                        .build()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<CategoriaResponse>> obtener(@PathVariable Long id) {

        return ResponseEntity.ok(
                ApiResponse.<CategoriaResponse>builder()
                        .success(true)
                        .message("Categoria obtenida")
                        .data(service.obtener(id))
                        .build()
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoriaResponse>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaRequest dto) {

        CategoriaResponse categoria = service.actualizar(id, dto);

        return ResponseEntity.ok(
                ApiResponse.<CategoriaResponse>builder()
                        .success(true)
                        .message("Categoria actualizada")
                        .data(categoria)
                        .build()
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {

        service.eliminar(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Categoria eliminada")
                        .build()
        );
    }
}