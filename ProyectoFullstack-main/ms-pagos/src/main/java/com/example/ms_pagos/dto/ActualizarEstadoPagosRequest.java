package com.example.ms_pagos.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActualizarEstadoPagosRequest {

    @NotBlank(message = "El estado es obligatorio")
    private String estado;
}