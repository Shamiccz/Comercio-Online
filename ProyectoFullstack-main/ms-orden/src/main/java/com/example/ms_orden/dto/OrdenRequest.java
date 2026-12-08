package com.example.ms_orden.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenRequest {

    @NotNull(message = "El clienteId es obligatorio")
    private Long clienteId;

    @NotNull(message = "La direccionId es obligatoria")
    private Long direccionId;

    @NotEmpty(message = "La orden debe tener al menos un item")
    @Valid
    private List<DetalleOrdenRequest> detalles;
}