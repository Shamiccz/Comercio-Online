package com.example.ms_producto.repository;

import com.example.ms_producto.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    boolean existsBySkuIgnoreCase(String sku);
    Optional<Producto> findBySkuIgnoreCase(String sku);
    List<Producto> findByCategoriaId(Long categoriaId);
}