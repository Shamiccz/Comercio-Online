package com.example.ms_pagos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ms_pagos.model.Pagos;

public interface PagosRepository extends JpaRepository<Pagos, Long> {
    List<Pagos> findByOrdenId(Long ordenId);
    Optional<Pagos> findByReferencia(String referencia);
    boolean existsByReferencia(String referencia);
    boolean existsByOrdenIdAndEstado(Long ordenId, String estado);
}