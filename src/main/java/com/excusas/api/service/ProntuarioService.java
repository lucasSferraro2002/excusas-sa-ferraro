package com.excusas.api.service;

import com.excusas.api.dto.ProntuarioResponse;
import com.excusas.api.entity.ExcusaEntity;
import com.excusas.api.entity.ProntuarioEntity;
import com.excusas.api.mapper.ExcusaMapper;
import com.excusas.api.repository.ProntuarioRepository;
import com.excusas.model.Excusa;
import com.excusas.model.Prontuario;
import com.excusas.service.DirectivoObserver;
import com.excusas.service.EmailSender;
import com.excusas.service.EquipoDeDireccion;
import com.excusas.service.RegistroDeProntuarios;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProntuarioService implements RegistroDeProntuarios {
    private final ProntuarioRepository repositorio;
    private final ExcusaMapper mapper;
    private final List<DirectivoObserver> observadores = new ArrayList<>();
    private final List<Prontuario> generados = new ArrayList<>();

    public ProntuarioService(ProntuarioRepository repositorio, ExcusaMapper mapper, EmailSender emailSender) {
        this.repositorio = repositorio;
        this.mapper = mapper;
        this.observadores.add(new EquipoDeDireccion(emailSender));
    }

    @Override
    public synchronized void registrarProntuario(Excusa excusa) {
        Prontuario prontuario = new Prontuario(excusa);
        generados.add(prontuario);
        observadores.forEach(observador -> observador.actualizar(prontuario));
    }

    @Transactional
    public synchronized void guardarGenerados(ExcusaEntity excusaGuardada) {
        generados.forEach(prontuario -> repositorio.save(new ProntuarioEntity(excusaGuardada)));
        generados.clear();
    }

    @Transactional(readOnly = true)
    public List<ProntuarioResponse> listar() {
        return repositorio.findAll().stream().map(mapper::aResponse).toList();
    }
}
