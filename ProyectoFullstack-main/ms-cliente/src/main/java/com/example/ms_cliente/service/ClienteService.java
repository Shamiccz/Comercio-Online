package com.example.ms_cliente.service;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.ms_cliente.dto.ClienteRequest;
import com.example.ms_cliente.dto.ClienteResponse;
import com.example.ms_cliente.model.Cliente;
import com.example.ms_cliente.repository.ClienteRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClienteService {

    private final ClienteRepository repo;

    public ClienteResponse crear(ClienteRequest dto) {

        log.info("Crear cliente {}", keyValue("correo", dto.getCorreo()));

        if (repo.existsByCorreo(dto.getCorreo())) {
            throw new RuntimeException("El correo ya esta registrado");
        }

        if (repo.existsByTelefono(dto.getTelefono())) {
            throw new RuntimeException("El telefono ya esta registrado");
        }

        Cliente cliente = repo.save(
                Cliente.builder()
                        .nombre(dto.getNombre())
                        .apellido(dto.getApellido())
                        .correo(dto.getCorreo())
                        .telefono(dto.getTelefono())
                        .direccion(dto.getDireccion())
                        .build()
        );

        return mapToResponse(cliente);
    }

    public List<ClienteResponse> listar() {
        return repo.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ClienteResponse obtener(Long id) {
        Cliente cliente = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado"));

        return mapToResponse(cliente);
    }

    public ClienteResponse actualizar(Long id, ClienteRequest dto) {

        Cliente cliente = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado"));

        if (!cliente.getCorreo().equals(dto.getCorreo()) && repo.existsByCorreo(dto.getCorreo())) {
            throw new RuntimeException("El correo ya esta registrado");
        }

        if (!cliente.getTelefono().equals(dto.getTelefono()) && repo.existsByTelefono(dto.getTelefono())) {
            throw new RuntimeException("El telefono ya esta registrado");
        }

        cliente.setNombre(dto.getNombre());
        cliente.setApellido(dto.getApellido());
        cliente.setCorreo(dto.getCorreo());
        cliente.setTelefono(dto.getTelefono());
        cliente.setDireccion(dto.getDireccion());

        log.info("Cliente actualizado {}", keyValue("id", id));

        return mapToResponse(repo.save(cliente));
    }

    public void eliminar(Long id) {
        Cliente cliente = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado"));

        repo.delete(cliente);

        log.info("Cliente eliminado {}", keyValue("id", id));
    }

    private ClienteResponse mapToResponse(Cliente cliente) {
        return ClienteResponse.builder()
                .id(cliente.getId())
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellido())
                .correo(cliente.getCorreo())
                .telefono(cliente.getTelefono())
                .direccion(cliente.getDireccion())
                .build();
    }
}