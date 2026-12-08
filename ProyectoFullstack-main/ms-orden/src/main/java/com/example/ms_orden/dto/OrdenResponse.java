package com.example.ms_orden.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenResponse {

    private Long id;
    private Long clienteId;
    private Long direccionId;
    private BigDecimal total;
    private String estado;
    private LocalDateTime fecha;
    private Object cliente;
    private Object direccion;
    private List<DetalleOrdenResponse> detalles;
}