package com.example.ms_orden.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ms_orden.model.DetalleOrden;

public interface DetalleOrdenRepository extends JpaRepository<DetalleOrden, Long> {
}