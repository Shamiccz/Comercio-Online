package com.example.ms_inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InventarioResponse {

    private Long id;
    private Long productoId;
    private Integer stockActual;
    private Integer stockMinimo;
    private Boolean activo;
    private Object producto;

}