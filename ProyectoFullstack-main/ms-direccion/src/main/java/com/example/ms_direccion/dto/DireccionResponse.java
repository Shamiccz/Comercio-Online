package com.example.ms_direccion.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DireccionResponse {

    private Long id;
    private Long clienteId;
    private String calle;
    private String numero;
    private String comuna;
    private String ciudad;
    private String region;
    private String codigoPostal;
    private String referencia;
    private Boolean principal;
    private Boolean activo;
    private Object cliente;
}