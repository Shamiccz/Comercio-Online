package com.example.ms_carrito.dto;

import java.util.List;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarritoResponse {

    private Long id;
    private Long clienteId;
    private Object cliente;
    private List<ItemCarritoResponse> items;
}