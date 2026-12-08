package com.example.ms_carrito.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemCarritoResponse {

    private Long id;
    private Long productoId;
    private Integer cantidad;
    private Object producto;

}