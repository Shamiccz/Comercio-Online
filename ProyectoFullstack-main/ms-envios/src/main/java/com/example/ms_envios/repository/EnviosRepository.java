package com.example.ms_envios.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ms_envios.model.Envios;

public interface EnviosRepository extends JpaRepository<Envios, Long> {
    List<Envios> findByOrdenId(Long ordenId);
    Optional<Envios> findByNumeroSeguimiento(String numeroSeguimiento);
    boolean existsByNumeroSeguimiento(String numeroSeguimiento);
}