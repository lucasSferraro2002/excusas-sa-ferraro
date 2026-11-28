package com.excusas.api.service;

import com.excusas.api.dto.CambioModoRequest;
import com.excusas.api.dto.EncargadoRequest;
import com.excusas.api.dto.EncargadoResponse;
import com.excusas.api.mapper.EncargadoMapper;
import com.excusas.chain.Encargado;
import com.excusas.chain.EncargadoDinamico;
import com.excusas.model.Motivo;
import com.excusas.service.EmailSender;
import com.excusas.strategy.ModoTrabajo;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class EncargadoService {
    private final LineaDeEncargados linea;
    private final EncargadoMapper mapper;
    private final EmailSender emailSender;

    public EncargadoService(LineaDeEncargados linea, EncargadoMapper mapper, EmailSender emailSender) {
        this.linea = linea;
        this.mapper = mapper;
        this.emailSender = emailSender;
    }

    public List<EncargadoResponse> listar() {
        return linea.encargados().stream().map(this::aResponse).toList();
    }

    public EncargadoResponse agregar(EncargadoRequest request) {
        Set<Motivo> motivos = EnumSet.noneOf(Motivo.class);
        request.motivos().forEach(texto -> motivos.add(Motivo.desde(texto)));
        Encargado nuevo = new EncargadoDinamico(request.nombre().trim(), request.email().trim(), request.legajo(),
                emailSender, request.cargo(), motivos);
        return aResponse(linea.agregar(nuevo, request.posicion()));
    }

    public EncargadoResponse cambiarModo(CambioModoRequest request) {
        ModoTrabajo modo = ModoTrabajo.desde(request.modo());
        return aResponse(linea.cambiarModo(request.legajo(), modo));
    }

    private EncargadoResponse aResponse(Encargado encargado) {
        return mapper.aResponse(linea.ordenDe(encargado), encargado);
    }
}
