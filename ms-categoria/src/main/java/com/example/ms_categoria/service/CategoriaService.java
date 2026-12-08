package com.example.ms_categoria.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.ms_categoria.dto.CategoriaRequest;
import com.example.ms_categoria.dto.CategoriaResponse;
import com.example.ms_categoria.model.Categoria;
import com.example.ms_categoria.repository.CategoriaRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoriaService {

    private final CategoriaRepository repo;

    public CategoriaResponse crear(CategoriaRequest dto) {
        log.info("Crear categoria {}", keyValue("nombre", dto.getNombre()));

        if (repo.existsByNombre(dto.getNombre())) {
            throw new RuntimeException("La categoria ya existe");
        }

        Categoria categoria = Categoria.builder()
                .nombre(dto.getNombre())
                .descripcion(dto.getDescripcion())
                .build();

        return mapToResponse(repo.save(categoria));
    }

    public List<CategoriaResponse> listar() {
        log.info("Listar categorias");

        return repo.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public CategoriaResponse obtener(Long id) {
        log.info("Obtener categoria {}", keyValue("id", id));

        Categoria categoria = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Categoria no encontrada"));

        return mapToResponse(categoria);
    }

    public CategoriaResponse actualizar(Long id, CategoriaRequest dto) {
        log.info("Actualizar categoria {}", keyValue("id", id));

        Categoria categoria = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Categoria no encontrada"));

        if (!categoria.getNombre().equalsIgnoreCase(dto.getNombre())
                && repo.existsByNombre(dto.getNombre())) {
            throw new RuntimeException("Ya existe una categoria con ese nombre");
        }

        categoria.setNombre(dto.getNombre());
        categoria.setDescripcion(dto.getDescripcion());

        return mapToResponse(repo.save(categoria));
    }

    public void eliminar(Long id) {
        log.info("Eliminar categoria {}", keyValue("id", id));

        Categoria categoria = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Categoria no encontrada"));

        repo.delete(categoria);
    }

    private CategoriaResponse mapToResponse(Categoria categoria) {
        return CategoriaResponse.builder()
                .id(categoria.getId())
                .nombre(categoria.getNombre())
                .descripcion(categoria.getDescripcion())
                .build();
    }
}