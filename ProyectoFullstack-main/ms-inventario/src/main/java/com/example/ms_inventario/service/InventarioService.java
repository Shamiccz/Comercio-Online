package com.example.ms_inventario.service;

import com.example.ms_inventario.client.ProductoClient;
import com.example.ms_inventario.dto.AjusteStockRequest;
import com.example.ms_inventario.dto.InventarioRequest;
import com.example.ms_inventario.dto.InventarioResponse;
import com.example.ms_inventario.model.Inventario;
import com.example.ms_inventario.repository.InventarioRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventarioService {

    private final InventarioRepository repo;
    private final ProductoClient productoClient;

    public InventarioResponse crear(InventarioRequest dto, String token) {

        log.info("Crear inventario {}", keyValue("productoId", dto.getProductoId()));

        var producto = productoClient.obtenerProducto(dto.getProductoId(), token);

        if (producto == null) {
            throw new RuntimeException("Producto no existe");
        }

        if (repo.existsByProductoId(dto.getProductoId())) {
            throw new RuntimeException("Ya existe inventario para el producto");
        }

        Inventario inventario = repo.save(
                new Inventario(
                        null,
                        dto.getProductoId(),
                        dto.getStockActual(),
                        dto.getStockMinimo() 
                )
        );

        return mapToResponse(inventario, token);
    }

    public List<InventarioResponse> listar(String token) {

        return repo.findAll()
                .stream()
                .map(i -> mapToResponse(i, token))
                .toList();
    }

    public InventarioResponse obtener(Long id, String token) {

        Inventario inventario = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inventario no encontrado"));

        return mapToResponse(inventario, token);
    }

    public InventarioResponse obtenerPorProductoId(Long productoId, String token) {

        Inventario inventario = repo.findByProductoId(productoId)
                .orElseThrow(() -> new EntityNotFoundException("Inventario no encontrado para el producto"));

        return mapToResponse(inventario, token);
    }

    public InventarioResponse actualizar(Long id, InventarioRequest dto, String token) {

        var producto = productoClient.obtenerProducto(dto.getProductoId(), token);

        if (producto == null) {
            throw new RuntimeException("Producto no existe");
        }

        Inventario inventario = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inventario no encontrado"));

        repo.findByProductoId(dto.getProductoId()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new RuntimeException("Ya existe inventario para ese producto");
            }
        });

        inventario.setProductoId(dto.getProductoId());
        inventario.setStockActual(dto.getStockActual());
        inventario.setStockMinimo(dto.getStockMinimo());

        return mapToResponse(repo.save(inventario), token);
    }

    public InventarioResponse aumentarStock(Long productoId, AjusteStockRequest dto, String token) {

        Inventario inventario = repo.findByProductoId(productoId)
                .orElseThrow(() -> new EntityNotFoundException("Inventario no encontrado para el producto"));

        inventario.setStockActual(inventario.getStockActual() + dto.getCantidad());

        log.info("Stock aumentado {} {}",
                keyValue("productoId", productoId),
                keyValue("cantidad", dto.getCantidad()));

        return mapToResponse(repo.save(inventario), token);
    }

    public InventarioResponse descontarStock(Long productoId, AjusteStockRequest dto, String token) {

        Inventario inventario = repo.findByProductoId(productoId)
                .orElseThrow(() -> new EntityNotFoundException("Inventario no encontrado para el producto"));

        if (inventario.getStockActual() < dto.getCantidad()) {
            throw new RuntimeException("Stock insuficiente");
        }

        inventario.setStockActual(inventario.getStockActual() - dto.getCantidad());

        log.info("Stock descontado {} {}",
                keyValue("productoId", productoId),
                keyValue("cantidad", dto.getCantidad()));

        return mapToResponse(repo.save(inventario), token);
    }

    public void eliminar(Long id) {

        Inventario inventario = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inventario no encontrado"));

        repo.delete(inventario);

        log.info("Inventario eliminado {}", keyValue("id", id));
    }

    private InventarioResponse mapToResponse(Inventario inventario, String token) {

        var producto = productoClient.obtenerProducto(inventario.getProductoId(), token);

        return InventarioResponse.builder()
                .id(inventario.getId())
                .productoId(inventario.getProductoId())
                .stockActual(inventario.getStockActual())
                .stockMinimo(inventario.getStockMinimo())
                .producto(producto)
                .build();
    }
}