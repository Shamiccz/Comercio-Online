package com.example.ms_producto.service;

import org.springframework.stereotype.Service;

import com.example.ms_producto.client.CategoriaClient;
import com.example.ms_producto.dto.ProductoRequest;
import com.example.ms_producto.dto.ProductoResponse;
import com.example.ms_producto.model.Producto;
import com.example.ms_producto.repository.ProductoRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductoService {
 
    private final ProductoRepository repo;
    
    private final CategoriaClient categoriaClient;

    public ProductoResponse  crear(ProductoRequest dto, String token) {

        log.info("Crear producto", keyValue("nombre", dto.getNombre()));

        var categoria = categoriaClient.obtenerCategoria(dto.getCategoriaId(), token);

        if (categoria == null) {
            throw new RuntimeException("Categoria no existe");
        }

        Producto producto = repo.save(
                new Producto(null, dto.getNombre(), dto.getSku(), dto.getPrecio(), dto.getDescripcion(), dto.getCategoriaId())
        );

        return mapToResponse(producto, token);
    }


    public List<ProductoResponse> listar(String token) {

        return repo.findAll()
                .stream()
                .map(l -> mapToResponse(l, token))
                .toList();
    }

    public ProductoResponse obtener(Long id, String token) {

        Producto producto = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        return mapToResponse(producto, token);
    }

    public ProductoResponse actualizar(Long id, ProductoRequest dto, String token) {

        var categoria = categoriaClient.obtenerCategoria(dto.getCategoriaId(), token);

        if (categoria == null) {
            throw new RuntimeException("Categoria no existe");
        }

        Producto p = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        p.setNombre(dto.getNombre());
        p.setSku(dto.getSku());
        p.setPrecio(dto.getPrecio());
        p.setDescripcion(dto.getDescripcion());
        p.setCategoriaId(dto.getCategoriaId());

        return mapToResponse(repo.save(p), token);
    }

    public void eliminar(Long id) {
        repo.deleteById(id);
    }

    private ProductoResponse mapToResponse(Producto producto, String token) {

        var categoria = categoriaClient.obtenerCategoria(producto.getCategoriaId(), token);

        return ProductoResponse.builder()
                .id(producto.getId())
                .nombre(producto.getNombre())
                .sku(producto.getSku())
                .precio(producto.getPrecio())
                .descripcion(producto.getDescripcion())
                .categoria(categoria)
                .build();
               
    }
}
