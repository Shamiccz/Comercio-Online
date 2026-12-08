package com.example.ms_producto.dto;

import lombok.Data;

@Data
public class CategoriaResponse {
    private Long id;
    private String nombre;
    private String descripcion;

    public CategoriaResponse() {
    }
}