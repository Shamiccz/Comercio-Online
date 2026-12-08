package com.example.ms_envios.service;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.ms_envios.client.DireccionClient;
import com.example.ms_envios.client.OrdenClient;
import com.example.ms_envios.dto.ActualizarEstadoEnviosRequest;
import com.example.ms_envios.dto.EnviosRequest;
import com.example.ms_envios.dto.EnviosResponse;
import com.example.ms_envios.model.Envios;
import com.example.ms_envios.repository.EnviosRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnviosService {

    private final EnviosRepository enviosRepo;
    private final OrdenClient ordenClient;
    private final DireccionClient direccionClient;

    public EnviosResponse crear(EnviosRequest dto, String token) {

        var orden = ordenClient.obtenerOrden(dto.getOrdenId(), token);
        var direccion = direccionClient.obtenerDireccion(dto.getDireccionId(), token);

        if (orden == null) {
            throw new RuntimeException("La orden no existe");
        }

        if (direccion == null) {
            throw new RuntimeException("La direccion no existe");
        }

        if (enviosRepo.existsByNumeroSeguimiento(dto.getNumeroSeguimiento())) {
            throw new RuntimeException("El numero de seguimiento ya existe");
        }

        Envios envios = enviosRepo.save(
                Envios.builder()
                        .ordenId(dto.getOrdenId())
                        .direccionId(dto.getDireccionId())
                        .transportista(dto.getTransportista())
                        .numeroSeguimiento(dto.getNumeroSeguimiento())
                        .estado(dto.getEstado())
                        .fechaEnvio(LocalDateTime.now())
                        .build()
        );

        log.info("Envio creado {} {}",
                keyValue("envioId", envios.getId()),
                keyValue("ordenId", envios.getOrdenId()));

        return mapToResponse(envios, token);
    }

    public List<EnviosResponse> listar(String token) {
        return enviosRepo.findAll()
                .stream()
                .map(e -> mapToResponse(e, token))
                .toList();
    }

    public EnviosResponse obtener(Long id, String token) {
        Envios envios = enviosRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Envio no encontrado"));

        return mapToResponse(envios, token);
    }

    public List<EnviosResponse> listarPorOrden(Long ordenId, String token) {
        return enviosRepo.findByOrdenId(ordenId)
                .stream()
                .map(e -> mapToResponse(e, token))
                .toList();
    }

    public EnviosResponse actualizarEstado(Long id, ActualizarEstadoEnviosRequest dto, String token) {
        Envios envio = enviosRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Envio no encontrado"));

        envio.setEstado(dto.getEstado());

        log.info("Estado de envio actualizado {} {}",
                keyValue("envioId", id),
                keyValue("estado", dto.getEstado()));

        return mapToResponse(enviosRepo.save(envio), token);
    }

    public void eliminar(Long id) {
        Envios envios = enviosRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Envio no encontrado"));

        enviosRepo.delete(envios);

        log.info("Envio eliminado {}", keyValue("envioId", id));
    }

    private EnviosResponse mapToResponse(Envios envios, String token) {
        var orden = ordenClient.obtenerOrden(envios.getOrdenId(), token);
        var direccion = direccionClient.obtenerDireccion(envios.getDireccionId(), token);

        return EnviosResponse.builder()
                .id(envios.getId())
                .ordenId(envios.getOrdenId())
                .direccionId(envios.getDireccionId())
                .transportista(envios.getTransportista())
                .numeroSeguimiento(envios.getNumeroSeguimiento())
                .estado(envios.getEstado())
                .fechaEnvio(envios.getFechaEnvio())
                .orden(orden)
                .direccion(direccion)
                .build();
    }
}