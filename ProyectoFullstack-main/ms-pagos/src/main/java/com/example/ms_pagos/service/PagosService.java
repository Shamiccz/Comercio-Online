package com.example.ms_pagos.service;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.ms_pagos.client.OrdenClient;
import com.example.ms_pagos.dto.ActualizarEstadoPagosRequest;
import com.example.ms_pagos.dto.PagosRequest;
import com.example.ms_pagos.dto.PagosResponse;
import com.example.ms_pagos.model.Pagos;
import com.example.ms_pagos.repository.PagosRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PagosService {

    private final PagosRepository pagosRepo;
    private final OrdenClient ordenClient;

    public PagosResponse crear(PagosRequest dto, String token) {

        var orden = ordenClient.obtenerOrden(dto.getOrdenId(), token);

        if (orden == null) {
            throw new RuntimeException("La orden no existe");
        }

        if (pagosRepo.existsByReferencia(dto.getReferencia())) {
            throw new RuntimeException("La referencia del pago ya existe");
        }

        if (pagosRepo.existsByOrdenIdAndEstado(dto.getOrdenId(), "APROBADO")) {
            throw new RuntimeException("La orden ya tiene un pago aprobado");
        }

        Pagos pagos = pagosRepo.save(
                Pagos.builder()
                        .ordenId(dto.getOrdenId())
                        .monto(dto.getMonto())
                        .metodoPago(dto.getMetodoPago())
                        .estado("PENDIENTE")
                        .fechaPago(LocalDateTime.now())
                        .referencia(dto.getReferencia())
                        .build()
        );

        log.info("Pago creado {} {}",
                keyValue("pagoId", pagos.getId()),
                keyValue("ordenId", pagos.getOrdenId()));

        return mapToResponse(pagos, token);
    }

    public List<PagosResponse> listar(String token) {
        return pagosRepo.findAll()
                .stream()
                .map(p -> mapToResponse(p, token))
                .toList();
    }

    public PagosResponse obtener(Long id, String token) {
        Pagos pagos = pagosRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pago no encontrado"));

        return mapToResponse(pagos, token);
    }

    public List<PagosResponse> listarPorOrden(Long ordenId, String token) {
        return pagosRepo.findByOrdenId(ordenId)
                .stream()
                .map(p -> mapToResponse(p, token))
                .toList();
    }

    public PagosResponse actualizarEstado(Long id, ActualizarEstadoPagosRequest dto, String token) {
        Pagos pagos = pagosRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pago no encontrado"));

        pagos.setEstado(dto.getEstado());

        log.info("Estado de pago actualizado {} {}",
                keyValue("pagoId", id),
                keyValue("estado", dto.getEstado()));

        return mapToResponse(pagosRepo.save(pagos), token);
    }

    public void eliminar(Long id) {
        Pagos pago = pagosRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pago no encontrado"));

        pagosRepo.delete(pago);

        log.info("Pago eliminado {}", keyValue("pagoId", id));
    }

    private PagosResponse mapToResponse(Pagos pagos, String token) {
        var orden = ordenClient.obtenerOrden(pagos.getOrdenId(), token);

        return PagosResponse.builder()
                .id(pagos.getId())
                .ordenId(pagos.getOrdenId())
                .monto(pagos.getMonto())
                .metodoPago(pagos.getMetodoPago())
                .estado(pagos.getEstado())
                .fechaPago(pagos.getFechaPago())
                .referencia(pagos.getReferencia())
                .orden(orden)
                .build();
    }
}