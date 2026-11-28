package com.excusas;

import com.excusas.api.exception.ConflictoException;
import com.excusas.api.exception.RecursoNoEncontradoException;
import com.excusas.api.service.LineaDeEncargados;
import com.excusas.api.service.ProntuarioService;
import com.excusas.chain.Encargado;
import com.excusas.chain.EncargadoDinamico;
import com.excusas.model.DatoInvalidoException;
import com.excusas.model.Empleado;
import com.excusas.model.EstadoExcusa;
import com.excusas.model.Excusa;
import com.excusas.model.Motivo;
import com.excusas.service.EmailSender;
import com.excusas.strategy.ModoTrabajo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LineaDeEncargadosTest {
    @Mock
    private EmailSender sender;
    @Mock
    private ProntuarioService prontuarios;

    private LineaDeEncargados linea;
    private final Empleado empleado = new Empleado("Juan", "juan@x.com", 10);

    @BeforeEach
    void armarLinea() {
        linea = new LineaDeEncargados(sender, prontuarios);
    }

    private Encargado coach(int legajo, Motivo... motivos) {
        return new EncargadoDinamico("Marta", "marta@x.com", legajo, sender, "Coach Motivacional",
                EnumSet.copyOf(List.of(motivos)));
    }

    @Test
    void arrancaConLosCuatroEncargadosEnOrden() {
        List<Encargado> encargados = linea.encargados();

        assertEquals(4, encargados.size());
        assertEquals("Recepcionista", encargados.get(0).getCargo());
        assertEquals("CEO", encargados.get(3).getCargo());
    }

    @Test
    void sinPosicionElNuevoEncargadoVaAntesDelCEO() {
        Encargado nuevo = coach(200, Motivo.INVEROSIMIL);

        linea.agregar(nuevo, null);

        assertEquals(4, linea.ordenDe(nuevo));
        assertEquals("CEO", linea.encargados().get(4).getCargo());
    }

    @Test
    void elNuevoEncargadoAtiendeSusMotivosAntesQueElCEO() {
        Encargado nuevo = coach(200, Motivo.INVEROSIMIL);
        linea.agregar(nuevo, null);
        Excusa excusa = Motivo.INVEROSIMIL.nuevaExcusa(empleado, "me abdujeron");

        linea.evaluar(excusa);

        assertEquals(EstadoExcusa.ACEPTADA, excusa.getEstado());
        assertEquals(200, excusa.getAceptadaPor().getLegajo());
    }

    @Test
    void sePuedeInsertarEnLaPrimeraPosicion() {
        Encargado nuevo = coach(200, Motivo.QUEDARSE_DORMIDO);

        linea.agregar(nuevo, 1);
        Excusa excusa = Motivo.QUEDARSE_DORMIDO.nuevaExcusa(empleado);
        linea.evaluar(excusa);

        assertEquals(1, linea.ordenDe(nuevo));
        assertEquals(200, excusa.getAceptadaPor().getLegajo());
    }

    @Test
    void rechazaLegajoRepetidoYPosicionFueraDeRango() {
        assertThrows(ConflictoException.class, () -> linea.agregar(coach(101, Motivo.INVEROSIMIL), null));
        assertThrows(DatoInvalidoException.class, () -> linea.agregar(coach(200, Motivo.INVEROSIMIL), 7));
    }

    @Test
    void cambiarModoActuaSobreElEncargadoIndicado() {
        Encargado cambiado = linea.cambiarModo(1, ModoTrabajo.VAGO);

        assertEquals("CEO", cambiado.getCargo());
        assertEquals(ModoTrabajo.VAGO, cambiado.getModo());
    }

    @Test
    void cambiarModoDeUnLegajoInexistenteFalla() {
        assertThrows(RecursoNoEncontradoException.class, () -> linea.cambiarModo(999, ModoTrabajo.VAGO));
    }

    @Test
    void siElUltimoEstaVagoLaExcusaSeRechaza() {
        linea.cambiarModo(1, ModoTrabajo.VAGO);
        Excusa excusa = Motivo.INVEROSIMIL.nuevaExcusa(empleado, "me abdujeron");

        linea.evaluar(excusa);

        assertEquals(EstadoExcusa.RECHAZADA, excusa.getEstado());
    }
}
