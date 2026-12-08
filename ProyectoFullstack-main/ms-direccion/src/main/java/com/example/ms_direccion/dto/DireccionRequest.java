package com.example.ms_direccion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DireccionRequest {

    @NotNull(message = "El clienteId es obligatorio")
    private Long clienteId;

    @NotBlank(message = "La calle es obligatoria")
    private String calle;

    @NotBlank(message = "El numero es obligatorio")
    private String numero;

    @NotBlank(message = "La comuna es obligatoria")
    private String comuna;

    @NotBlank(message = "La ciudad es obligatoria")
    private String ciudad;

    @NotBlank(message = "La region es obligatoria")
    private String region;

    @NotBlank(message = "El codigo postal es obligatorio")
    private String codigoPostal;

    @NotBlank(message = "La referencia es obligatoria")
    private String referencia;

    @NotNull(message = "El campo principal es obligatorio")
    private Boolean principal;

}