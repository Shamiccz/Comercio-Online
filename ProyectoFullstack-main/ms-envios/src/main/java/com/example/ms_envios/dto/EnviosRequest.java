package com.example.ms_envios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnviosRequest {

    @NotNull(message = "La ordenId es obligatoria")
    private Long ordenId;

    @NotNull(message = "La direccionId es obligatoria")
    private Long direccionId;

    @NotBlank(message = "El transportista es obligatorio")
    private String transportista;

    @NotBlank(message = "El numero de seguimiento es obligatorio")
    private String numeroSeguimiento;

    @NotNull(message = "El estado es obligatorio")
    private String estado;

    @NotNull(message = "El campo activo es obligatorio")
    private Boolean activo;
}