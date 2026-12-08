package com.example.ms_envios.dto;

import java.time.LocalDateTime;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnviosResponse {

    private Long id;
    private Long ordenId;
    private Long direccionId;
    private String transportista;
    private String numeroSeguimiento;
    private String estado;
    private LocalDateTime fechaEnvio;
    private Boolean activo;
    private Object orden;
    private Object direccion;
}