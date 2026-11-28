package com.excusas.api.controller;

import com.excusas.api.dto.CambioModoRequest;
import com.excusas.api.dto.EncargadoRequest;
import com.excusas.api.dto.EncargadoResponse;
import com.excusas.api.service.EncargadoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/encargados")
public class EncargadoController {
    private final EncargadoService servicio;

    public EncargadoController(EncargadoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public ResponseEntity<List<EncargadoResponse>> listar() {
        return ResponseEntity.ok(servicio.listar());
    }

    @PostMapping
    public ResponseEntity<EncargadoResponse> agregar(@Valid @RequestBody EncargadoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.agregar(request));
    }

    @PutMapping("/modo")
    public ResponseEntity<EncargadoResponse> cambiarModo(@Valid @RequestBody CambioModoRequest request) {
        return ResponseEntity.ok(servicio.cambiarModo(request));
    }
}
