package com.example.ms_inventario.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventarioRequest {

    @NotNull(message = "El productoId es obligatorio")
    private Long productoId;

    @NotNull(message = "El stockActual es obligatorio")
    @Min(value = 0, message = "El stockActual no puede ser negativo")
    private Integer stockActual;

    @NotNull(message = "El stockMinimo es obligatorio")
    @Min(value = 0, message = "El stockMinimo no puede ser negativo")
    private Integer stockMinimo;

}