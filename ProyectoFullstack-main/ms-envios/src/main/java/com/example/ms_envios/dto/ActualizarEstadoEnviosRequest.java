package com.example.ms_envios.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActualizarEstadoEnviosRequest {

    @NotBlank(message = "El estado es obligatorio")
    private String estado;
}