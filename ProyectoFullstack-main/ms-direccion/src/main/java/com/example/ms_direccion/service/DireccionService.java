package com.example.ms_direccion.service;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.ms_direccion.client.ClienteClient;
import com.example.ms_direccion.dto.DireccionRequest;
import com.example.ms_direccion.dto.DireccionResponse;
import com.example.ms_direccion.model.Direccion;
import com.example.ms_direccion.repository.DireccionRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DireccionService {

    private final DireccionRepository repo;
    private final ClienteClient clienteClient;

    public DireccionResponse crear(DireccionRequest dto, String token) {

        var cliente = clienteClient.obtenerCliente(dto.getClienteId(), token);

        if (cliente == null) {
            throw new RuntimeException("Cliente no existe");
        }

        if (Boolean.TRUE.equals(dto.getPrincipal())) {
            repo.findByClienteIdAndPrincipalTrue(dto.getClienteId()).ifPresent(d -> {
                d.setPrincipal(false);
                repo.save(d);
            });
        }

        Direccion direccion = repo.save(
                Direccion.builder()
                        .clienteId(dto.getClienteId())
                        .calle(dto.getCalle())
                        .numero(dto.getNumero())
                        .comuna(dto.getComuna())
                        .ciudad(dto.getCiudad())
                        .region(dto.getRegion())
                        .codigoPostal(dto.getCodigoPostal())
                        .referencia(dto.getReferencia())
                        .principal(dto.getPrincipal())
                        .build()
        );

        log.info("Direccion creada {}", keyValue("id", direccion.getId()));

        return mapToResponse(direccion, token);
    }

    public List<DireccionResponse> listar(String token) {
        return repo.findAll()
                .stream()
                .map(d -> mapToResponse(d, token))
                .toList();
    }

    public DireccionResponse obtener(Long id, String token) {
        Direccion direccion = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Direccion no encontrada"));

        return mapToResponse(direccion, token);
    }

    public List<DireccionResponse> listarPorCliente(Long clienteId, String token) {
        return repo.findByClienteId(clienteId)
                .stream()
                .map(d -> mapToResponse(d, token))
                .toList();
    }

    public DireccionResponse actualizar(Long id, DireccionRequest dto, String token) {

        var cliente = clienteClient.obtenerCliente(dto.getClienteId(), token);

        if (cliente == null) {
            throw new RuntimeException("Cliente no existe");
        }

        Direccion direccion = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Direccion no encontrada"));

        if (Boolean.TRUE.equals(dto.getPrincipal())) {
            repo.findByClienteIdAndPrincipalTrue(dto.getClienteId()).ifPresent(d -> {
                if (!d.getId().equals(id)) {
                    d.setPrincipal(false);
                    repo.save(d);
                }
            });
        }

        direccion.setClienteId(dto.getClienteId());
        direccion.setCalle(dto.getCalle());
        direccion.setNumero(dto.getNumero());
        direccion.setComuna(dto.getComuna());
        direccion.setCiudad(dto.getCiudad());
        direccion.setRegion(dto.getRegion());
        direccion.setCodigoPostal(dto.getCodigoPostal());
        direccion.setReferencia(dto.getReferencia());
        direccion.setPrincipal(dto.getPrincipal());

        log.info("Direccion actualizada {}", keyValue("id", id));

        return mapToResponse(repo.save(direccion), token);
    }

    public void eliminar(Long id) {
        Direccion direccion = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Direccion no encontrada"));

        repo.delete(direccion);

        log.info("Direccion eliminada {}", keyValue("id", id));
    }

    private DireccionResponse mapToResponse(Direccion direccion, String token) {

        var cliente = clienteClient.obtenerCliente(direccion.getClienteId(), token);

        return DireccionResponse.builder()
                .id(direccion.getId())
                .clienteId(direccion.getClienteId())
                .calle(direccion.getCalle())
                .numero(direccion.getNumero())
                .comuna(direccion.getComuna())
                .ciudad(direccion.getCiudad())
                .region(direccion.getRegion())
                .codigoPostal(direccion.getCodigoPostal())
                .referencia(direccion.getReferencia())
                .principal(direccion.getPrincipal())
                .cliente(cliente)
                .build();
    }
}