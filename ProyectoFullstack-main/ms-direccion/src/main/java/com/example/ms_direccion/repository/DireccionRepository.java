package com.example.ms_direccion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ms_direccion.model.Direccion;

public interface DireccionRepository extends JpaRepository<Direccion, Long> {
    List<Direccion> findByClienteId(Long clienteId);
    Optional<Direccion> findByClienteIdAndPrincipalTrue(Long clienteId);
}