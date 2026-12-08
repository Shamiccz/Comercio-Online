package com.example.ms_carrito.service;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.ms_carrito.client.ClienteClient;
import com.example.ms_carrito.client.ProductoClient;
import com.example.ms_carrito.dto.ActualizarCantidadRequest;
import com.example.ms_carrito.dto.AgregarItemRequest;
import com.example.ms_carrito.dto.CarritoRequest;
import com.example.ms_carrito.dto.CarritoResponse;
import com.example.ms_carrito.dto.ItemCarritoResponse;
import com.example.ms_carrito.model.Carrito;
import com.example.ms_carrito.model.ItemCarrito;
import com.example.ms_carrito.repository.CarritoRepository;
import com.example.ms_carrito.repository.ItemCarritoRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CarritoService {

    private final CarritoRepository carritoRepo;
    private final ItemCarritoRepository itemRepo;
    private final ClienteClient clienteClient;
    private final ProductoClient productoClient;

    public CarritoResponse crear(CarritoRequest dto, String token) {

        var cliente = clienteClient.obtenerCliente(dto.getClienteId(), token);

        if (cliente == null) {
            throw new RuntimeException("Cliente no existe");
        }

        if (carritoRepo.existsByClienteId(dto.getClienteId())) {
            throw new RuntimeException("El cliente ya tiene un carrito");
        }

        Carrito carrito = carritoRepo.save(
                Carrito.builder()
                        .clienteId(dto.getClienteId())
                        .build()
        );

        log.info("Carrito creado {}", keyValue("id", carrito.getId()));

        return mapToResponse(carrito, token);
    }

    public List<CarritoResponse> listar(String token) {
        return carritoRepo.findAll()
                .stream()
                .map(c -> mapToResponse(c, token))
                .toList();
    }

    public CarritoResponse obtener(Long id, String token) {
        Carrito carrito = carritoRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Carrito no encontrado"));

        return mapToResponse(carrito, token);
    }

    public CarritoResponse agregarItem(Long carritoId, AgregarItemRequest dto, String token) {

        Carrito carrito = carritoRepo.findById(carritoId)
                .orElseThrow(() -> new EntityNotFoundException("Carrito no encontrado"));

        var producto = productoClient.obtenerProducto(dto.getProductoId(), token);

        if (producto == null) {
            throw new RuntimeException("Producto no existe");
        }

        ItemCarrito item = itemRepo.findByCarritoIdAndProductoId(carritoId, dto.getProductoId())
                .orElse(
                        ItemCarrito.builder()
                                .productoId(dto.getProductoId())
                                .cantidad(0)
                                .carrito(carrito)
                                .build()
                );

        item.setCantidad(item.getCantidad() + dto.getCantidad());
        itemRepo.save(item);

        log.info("Item agregado al carrito {} {}",
                keyValue("carritoId", carritoId),
                keyValue("productoId", dto.getProductoId()));

        return mapToResponse(carritoRepo.findById(carritoId).orElseThrow(), token);
    }

    public CarritoResponse actualizarCantidad(Long itemId, ActualizarCantidadRequest dto, String token) {

        ItemCarrito item = itemRepo.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item no encontrado"));

        item.setCantidad(dto.getCantidad());
        itemRepo.save(item);

        log.info("Cantidad actualizada {}", keyValue("itemId", itemId));

        return mapToResponse(item.getCarrito(), token);
    }

    public CarritoResponse quitarItem(Long itemId, String token) {

        ItemCarrito item = itemRepo.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Item no encontrado"));

        Carrito carrito = item.getCarrito();
        itemRepo.delete(item);

        log.info("Item eliminado {}", keyValue("itemId", itemId));

        return mapToResponse(carrito, token);
    }

    public void eliminar(Long id) {
        Carrito carrito = carritoRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Carrito no encontrado"));

        carritoRepo.delete(carrito);

        log.info("Carrito eliminado {}", keyValue("id", id));
    }

    private CarritoResponse mapToResponse(Carrito carrito, String token) {

        var cliente = clienteClient.obtenerCliente(carrito.getClienteId(), token);

        List<ItemCarritoResponse> items = carrito.getItems()
                .stream()
                .map(item -> ItemCarritoResponse.builder()
                        .id(item.getId())
                        .productoId(item.getProductoId())
                        .cantidad(item.getCantidad())
                        .producto(productoClient.obtenerProducto(item.getProductoId(), token))
                        .build())
                .toList();

        return CarritoResponse.builder()
                .id(carrito.getId())
                .clienteId(carrito.getClienteId())
                .cliente(cliente)
                .items(items)
                .build();
    }
}