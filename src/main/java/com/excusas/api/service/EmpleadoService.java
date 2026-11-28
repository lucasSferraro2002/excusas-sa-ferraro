package com.excusas.api.service;

import com.excusas.api.dto.EmpleadoRequest;
import com.excusas.api.dto.EmpleadoResponse;
import com.excusas.api.entity.EmpleadoEntity;
import com.excusas.api.exception.ConflictoException;
import com.excusas.api.mapper.EmpleadoMapper;
import com.excusas.api.repository.EmpleadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmpleadoService {
    private final EmpleadoRepository repositorio;
    private final EmpleadoMapper mapper;

    public EmpleadoService(EmpleadoRepository repositorio, EmpleadoMapper mapper) {
        this.repositorio = repositorio;
        this.mapper = mapper;
    }

    @Transactional
    public EmpleadoResponse registrar(EmpleadoRequest request) {
        if (repositorio.existsById(request.legajo())) {
            throw new ConflictoException("Ya existe un empleado con legajo " + request.legajo());
        }
        EmpleadoEntity guardado = repositorio.save(mapper.aEntidad(request));
        return mapper.aResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<EmpleadoResponse> listar() {
        return repositorio.findAll().stream().map(mapper::aResponse).toList();
    }
}
