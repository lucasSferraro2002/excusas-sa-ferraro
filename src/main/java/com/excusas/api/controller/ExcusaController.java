package com.excusas.api.controller;

import com.excusas.api.dto.EliminacionResponse;
import com.excusas.api.dto.ExcusaRequest;
import com.excusas.api.dto.ExcusaResponse;
import com.excusas.api.service.ExcusaService;
import com.excusas.api.service.FiltroExcusas;
import com.excusas.model.Motivo;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/excusas")
public class ExcusaController {
    private final ExcusaService servicio;

    public ExcusaController(ExcusaService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    public ResponseEntity<ExcusaResponse> registrar(@Valid @RequestBody ExcusaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.registrar(request));
    }

    @GetMapping
    public ResponseEntity<List<ExcusaResponse>> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(required = false) String motivo,
            @RequestParam(required = false) Integer encargado) {
        Motivo motivoFiltro = motivo == null ? null : Motivo.desde(motivo);
        FiltroExcusas filtro = new FiltroExcusas(null, fechaDesde, fechaHasta, motivoFiltro, encargado, null);
        return ResponseEntity.ok(servicio.listar(filtro));
    }

    @GetMapping("/busqueda")
    public ResponseEntity<List<ExcusaResponse>> buscar(
            @RequestParam int legajo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta) {
        FiltroExcusas filtro = new FiltroExcusas(null, fechaDesde, fechaHasta, null, null, null);
        return ResponseEntity.ok(servicio.listarDeEmpleado(legajo, filtro));
    }

    @GetMapping("/rechazadas")
    public ResponseEntity<List<ExcusaResponse>> rechazadas() {
        return ResponseEntity.ok(servicio.listarRechazadas());
    }

    @GetMapping("/{legajo}")
    public ResponseEntity<List<ExcusaResponse>> deEmpleado(@PathVariable int legajo) {
        return ResponseEntity.ok(servicio.listarDeEmpleado(legajo, FiltroExcusas.vacio()));
    }

    @DeleteMapping("/eliminar")
    public ResponseEntity<EliminacionResponse> eliminar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaLimite) {
        return ResponseEntity.ok(servicio.eliminarAnterioresA(fechaLimite));
    }
}
