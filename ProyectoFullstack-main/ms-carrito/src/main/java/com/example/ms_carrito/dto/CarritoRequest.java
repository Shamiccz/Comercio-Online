package com.example.ms_carrito.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarritoRequest {

    @NotNull(message = "El clienteId es obligatorio")
    private Long clienteId;

}