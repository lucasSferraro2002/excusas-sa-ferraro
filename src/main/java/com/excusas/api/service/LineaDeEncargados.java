package com.excusas.api.service;

import com.excusas.api.exception.ConflictoException;
import com.excusas.api.exception.RecursoNoEncontradoException;
import com.excusas.chain.CEO;
import com.excusas.chain.CadenaBuilder;
import com.excusas.chain.Encargado;
import com.excusas.chain.GerenteHR;
import com.excusas.chain.Recepcionista;
import com.excusas.chain.Responsable;
import com.excusas.chain.SupervisoraArea;
import com.excusas.model.DatoInvalidoException;
import com.excusas.model.Excusa;
import com.excusas.service.EmailSender;
import com.excusas.strategy.ModoTrabajo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LineaDeEncargados {
    private final List<Encargado> encargados = new ArrayList<>();
    private Responsable cadena;

    public LineaDeEncargados(EmailSender emailSender, ProntuarioService prontuarios) {
        encargados.add(new Recepcionista("Ana", "Recepcionista@excusas.com", 101, emailSender));
        encargados.add(new SupervisoraArea("Laura", "Supervisora@excusas.com", 102, emailSender));
        encargados.add(new GerenteHR("Carlos", "Gerente@excusas.com", 103, emailSender));
        encargados.add(new CEO("Roberto", "CEO@excusas.com", 1, emailSender, prontuarios));
        reconstruirCadena();
    }

    public synchronized void evaluar(Excusa excusa) {
        cadena.revisarExcusa(excusa);
    }

    public synchronized List<Encargado> encargados() {
        return List.copyOf(encargados);
    }

    public synchronized int ordenDe(Encargado encargado) {
        return encargados.indexOf(encargado) + 1;
    }

    public synchronized Encargado agregar(Encargado nuevo, Integer posicion) {
        boolean legajoRepetido = encargados.stream().anyMatch(e -> e.getLegajo() == nuevo.getLegajo());
        if (legajoRepetido) {
            throw new ConflictoException("Ya existe un encargado con legajo " + nuevo.getLegajo());
        }
        int indice = posicion == null ? encargados.size() - 1 : posicion - 1;
        if (indice < 0 || indice > encargados.size()) {
            throw new DatoInvalidoException("La posición debe estar entre 1 y " + (encargados.size() + 1));
        }
        encargados.add(indice, nuevo);
        reconstruirCadena();
        return nuevo;
    }

    public synchronized Encargado cambiarModo(int legajo, ModoTrabajo modo) {
        Encargado encargado = encargados.stream()
                .filter(e -> e.getLegajo() == legajo)
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un encargado con legajo " + legajo));
        encargado.cambiarModo(modo);
        return encargado;
    }

    private void reconstruirCadena() {
        CadenaBuilder builder = new CadenaBuilder();
        encargados.forEach(builder::agregarResponsable);
        this.cadena = builder.construir();
    }
}
