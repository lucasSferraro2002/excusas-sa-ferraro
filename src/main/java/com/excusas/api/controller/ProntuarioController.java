package com.excusas.api.controller;

import com.excusas.api.dto.ProntuarioResponse;
import com.excusas.api.service.ProntuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/prontuarios")
public class ProntuarioController {
    private final ProntuarioService servicio;

    public ProntuarioController(ProntuarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public ResponseEntity<List<ProntuarioResponse>> listar() {
        return ResponseEntity.ok(servicio.listar());
    }
}
