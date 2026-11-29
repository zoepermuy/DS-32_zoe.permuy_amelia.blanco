import alteraciones.Confuso;
import alteraciones.Debilitado;
import alteraciones.Dormido;
import alteraciones.Envenenado;
import alteraciones.Paralizado;
import comportamientos.ComportamientoOfensivo;
import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;
import movimientos.MovimientoAlteracion;
import movimientos.MovimientoDano;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AlteracionesTest {

    private Criatura crearCriaturaDummy(String nombre, int pv) {
        MovimientoDano golpe = new MovimientoDano("Golpe", 40);
        return new Criatura(nombre, pv, 50, 50, golpe, golpe);
    }

    @Test
    void noSeAplicaAlteracionSiYaTieneOtraActiva() {
        MovimientoAlteracion venenoMov = new MovimientoAlteracion("Espora", "envenenado", Envenenado::new);
        MovimientoAlteracion suenoMov = new MovimientoAlteracion("Nana", "dormido", Dormido::new);

        Criatura atacante = new Criatura("Atacante", 80, 50, 50, venenoMov, suenoMov);
        Criatura objetivo = crearCriaturaDummy("Objetivo", 80);

        Entrenador e1 = new Entrenador("E1", List.of(atacante), new ComportamientoOfensivo());
        Entrenador e2 = new Entrenador("E2", List.of(objetivo), new ComportamientoOfensivo());
        Combate combate = new Combate(e1, e2);

        venenoMov.ejecutar(combate, e1, atacante, e2, objetivo);
        assertEquals("envenenado", objetivo.getEstadoAlteracion().getNombre());

        suenoMov.ejecutar(combate, e1, atacante, e2, objetivo);
        assertEquals("envenenado", objetivo.getEstadoAlteracion().getNombre());
    }

    @Test
    void envenenadoCausaUnOctavoDePvMaximosYDuraTresTurnos() {
        Criatura c = crearCriaturaDummy("Thornox", 100);
        c.setEstadoAlteracion(new Envenenado());

        Entrenador e1 = new Entrenador("Rival", List.of(c), new ComportamientoOfensivo());
        Entrenador e2 = new Entrenador("Otro", List.of(crearCriaturaDummy("Dummy", 100)), new ComportamientoOfensivo());
        Combate combate = new Combate(e1, e2);

        c.getEstadoAlteracion().alFinalizarTurnoCriatura(combate, e1, c);
        assertEquals(88, c.getPvActuales());
        assertTrue(c.tieneAlteracion());

        c.getEstadoAlteracion().alFinalizarTurnoCriatura(combate, e1, c);
        assertEquals(76, c.getPvActuales());
        assertTrue(c.tieneAlteracion());

        c.getEstadoAlteracion().alFinalizarTurnoCriatura(combate, e1, c);
        assertEquals(64, c.getPvActuales());
        assertFalse(c.tieneAlteracion());
    }

    @Test
    void dormidoImpideActuarDuranteTresTurnos() {
        Criatura c = crearCriaturaDummy("Aquabub", 95);
        c.setEstadoAlteracion(new Dormido());

        Entrenador e1 = new Entrenador("E1", List.of(c), new ComportamientoOfensivo());
        Entrenador e2 = new Entrenador("E2", List.of(crearCriaturaDummy("Rival", 95)), new ComportamientoOfensivo());
        Combate combate = new Combate(e1, e2);

        for (int i = 0; i < 3; i++) {
            assertFalse(c.getEstadoAlteracion().alIntentarActuar(combate, e1, c, e2));
            c.getEstadoAlteracion().alFinalizarTurnoCriatura(combate, e1, c);
        }

        assertFalse(c.tieneAlteracion());
        assertTrue(c.getEstadoAlteracion().alIntentarActuar(combate, e1, c, e2));
    }

    @Test
    void confusoGolpeaAlActuarYDuraTresTurnos() {
        Criatura c = crearCriaturaDummy("Blazetail", 90); // 90 / 8 = 11
        c.setEstadoAlteracion(new Confuso());

        Entrenador e1 = new Entrenador("E1", List.of(c), new ComportamientoOfensivo());
        Entrenador e2 = new Entrenador("E2", List.of(crearCriaturaDummy("Rival", 90)), new ComportamientoOfensivo());
        Combate combate = new Combate(e1, e2);

        assertEquals("confuso", c.getEstadoAlteracion().getNombre());
        assertTrue(c.getEstadoAlteracion().alIntentarActuar(combate, e1, c, e2));
        assertEquals(79, c.getPvActuales());
        c.getEstadoAlteracion().alFinalizarTurnoCriatura(combate, e1, c);

        assertTrue(c.getEstadoAlteracion().alIntentarActuar(combate, e1, c, e2));
        assertEquals(68, c.getPvActuales());
        c.getEstadoAlteracion().alFinalizarTurnoCriatura(combate, e1, c);

        assertTrue(c.getEstadoAlteracion().alIntentarActuar(combate, e1, c, e2));
        assertEquals(57, c.getPvActuales());
        c.getEstadoAlteracion().alFinalizarTurnoCriatura(combate, e1, c);

        assertFalse(c.tieneAlteracion());
    }

    @Test
    void paralizadoActuaEnTurnosAlternosEmpezandoSinPoder() {
        Criatura c = crearCriaturaDummy("Leafbit", 85);
        c.setEstadoAlteracion(new Paralizado());

        Entrenador e1 = new Entrenador("E1", List.of(c), new ComportamientoOfensivo());
        Entrenador e2 = new Entrenador("E2", List.of(crearCriaturaDummy("Rival", 85)), new ComportamientoOfensivo());
        Combate combate = new Combate(e1, e2);

        assertFalse(c.getEstadoAlteracion().alIntentarActuar(combate, e1, c, e2));
        c.getEstadoAlteracion().alFinalizarTurnoCriatura(combate, e1, c);

        assertTrue(c.getEstadoAlteracion().alIntentarActuar(combate, e1, c, e2));
        c.getEstadoAlteracion().alFinalizarTurnoCriatura(combate, e1, c);

        assertFalse(c.getEstadoAlteracion().alIntentarActuar(combate, e1, c, e2));
        c.getEstadoAlteracion().alFinalizarTurnoCriatura(combate, e1, c);

        assertFalse(c.tieneAlteracion());
    }

    @Test
    void estadoDebilitadoNoActuaNiAvanzaTurnos() {
        Criatura c = crearCriaturaDummy("Caida", 20);
        c.recibirDano(20);
        assertTrue(c.estaDebilitada());
        assertInstanceOf(Debilitado.class, c.getEstadoAlteracion());

        Entrenador e1 = new Entrenador("E1", List.of(c), new ComportamientoOfensivo());
        Entrenador e2 = new Entrenador("E2", List.of(crearCriaturaDummy("Rival", 50)), new ComportamientoOfensivo());
        Combate combate = new Combate(e1, e2);

        assertEquals("debilitado", c.getEstadoAlteracion().getNombre());
        assertFalse(c.getEstadoAlteracion().tieneAlteracion());
        assertFalse(c.getEstadoAlteracion().alIntentarActuar(combate, e1, c, e2));
        assertDoesNotThrow(() -> c.getEstadoAlteracion().alFinalizarTurnoCriatura(combate, e1, c));
        assertDoesNotThrow(() -> c.getEstadoAlteracion().alDebilitarse(c));
    }
}