package com.example.ms_orden.service;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.ms_orden.client.ClienteClient;
import com.example.ms_orden.client.DireccionClient;
import com.example.ms_orden.client.ProductoClient;
import com.example.ms_orden.dto.DetalleOrdenRequest;
import com.example.ms_orden.dto.DetalleOrdenResponse;
import com.example.ms_orden.dto.OrdenRequest;
import com.example.ms_orden.dto.OrdenResponse;
import com.example.ms_orden.model.DetalleOrden;
import com.example.ms_orden.model.Orden;
import com.example.ms_orden.repository.OrdenRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrdenService {

    private final OrdenRepository ordenRepo;
    private final ClienteClient clienteClient;
    private final DireccionClient direccionClient;
    private final ProductoClient productoClient;

    public OrdenResponse crear(OrdenRequest dto, String token) {

        var cliente = clienteClient.obtenerCliente(dto.getClienteId(), token);
        var direccion = direccionClient.obtenerDireccion(dto.getDireccionId(), token);

        if (cliente == null) {
            throw new RuntimeException("Cliente no existe");
        }

        if (direccion == null) {
            throw new RuntimeException("Direccion no existe");
        }

        Orden orden = Orden.builder()
                .clienteId(dto.getClienteId())
                .direccionId(dto.getDireccionId())
                .estado("PENDIENTE")
                .fecha(LocalDateTime.now())
                .total(BigDecimal.ZERO)
                .build();

        List<DetalleOrden> detalles = dto.getDetalles()
                .stream()
                .map(det -> crearDetalle(det, orden, token))
                .toList();

        BigDecimal total = detalles.stream()
                .map(DetalleOrden::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        orden.setDetalles(detalles);
        orden.setTotal(total);

        Orden ordenGuardada = ordenRepo.save(orden);

        log.info("Orden creada {} {}",
                keyValue("ordenId", ordenGuardada.getId()),
                keyValue("clienteId", ordenGuardada.getClienteId()));

        return mapToResponse(ordenGuardada, token);
    }

    public List<OrdenResponse> listar(String token) {
        return ordenRepo.findAll()
                .stream()
                .map(o -> mapToResponse(o, token))
                .toList();
    }

    public OrdenResponse obtener(Long id, String token) {
        Orden orden = ordenRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Orden no encontrada"));

        return mapToResponse(orden, token);
    }

    public List<OrdenResponse> listarPorCliente(Long clienteId, String token) {
        return ordenRepo.findByClienteId(clienteId)
                .stream()
                .map(o -> mapToResponse(o, token))
                .toList();
    }

    public OrdenResponse actualizarEstado(Long id, String nuevoEstado, String token) {
        Orden orden = ordenRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Orden no encontrada"));

        orden.setEstado(nuevoEstado);

        log.info("Estado de orden actualizado {} {}",
                keyValue("ordenId", id),
                keyValue("estado", nuevoEstado));

        return mapToResponse(ordenRepo.save(orden), token);
    }

    public void eliminar(Long id) {
        Orden orden = ordenRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Orden no encontrada"));

        ordenRepo.delete(orden);

        log.info("Orden eliminada {}", keyValue("ordenId", id));
    }

    private DetalleOrden crearDetalle(DetalleOrdenRequest dto, Orden orden, String token) {

        var producto = productoClient.obtenerProducto(dto.getProductoId(), token);

        if (producto == null) {
            throw new RuntimeException("Producto no existe con id: " + dto.getProductoId());
        }

        BigDecimal precioUnitario = new BigDecimal("10000.00");
        BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(dto.getCantidad()));

        return DetalleOrden.builder()
                .productoId(dto.getProductoId())
                .cantidad(dto.getCantidad())
                .precioUnitario(precioUnitario)
                .subtotal(subtotal)
                .orden(orden)
                .build();
    }

    private OrdenResponse mapToResponse(Orden orden, String token) {

        var cliente = clienteClient.obtenerCliente(orden.getClienteId(), token);
        var direccion = direccionClient.obtenerDireccion(orden.getDireccionId(), token);

        List<DetalleOrdenResponse> detalles = orden.getDetalles()
                .stream()
                .map(det -> DetalleOrdenResponse.builder()
                        .id(det.getId())
                        .productoId(det.getProductoId())
                        .cantidad(det.getCantidad())
                        .precioUnitario(det.getPrecioUnitario())
                        .subtotal(det.getSubtotal())
                        .producto(productoClient.obtenerProducto(det.getProductoId(), token))
                        .build())
                .toList();

        return OrdenResponse.builder()
                .id(orden.getId())
                .clienteId(orden.getClienteId())
                .direccionId(orden.getDireccionId())
                .total(orden.getTotal())
                .estado(orden.getEstado())
                .fecha(orden.getFecha())
                .cliente(cliente)
                .direccion(direccion)
                .detalles(detalles)
                .build();
    }
}