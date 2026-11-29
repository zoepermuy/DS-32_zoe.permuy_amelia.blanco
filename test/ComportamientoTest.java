import alteraciones.Dormido;
import alteraciones.Envenenado;
import comportamientos.ComportamientoAlterador;
import comportamientos.ComportamientoDefensivo;
import comportamientos.ComportamientoOfensivo;
import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;
import movimientos.MovimientoAlteracion;
import movimientos.MovimientoCuracion;
import movimientos.MovimientoDano;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComportamientoTest {

    @Test
    void ofensivoUsaPocionSoloConMenosDelDiezPorCientoDePv() {
        MovimientoDano golpe = new MovimientoDano("Golpe", 40);
        Criatura c1 = new Criatura("C1", 100, 60, 50, golpe, golpe);
        Criatura c2 = new Criatura("C2", 100, 50, 50, golpe, golpe);

        Entrenador ofensivo = new Entrenador("Ofensivo", List.of(c1), new ComportamientoOfensivo());
        Entrenador rival = new Entrenador("Rival", List.of(c2), new ComportamientoOfensivo());
        Combate combate = new Combate(ofensivo, rival);

        c1.recibirDano(90);
        ofensivo.ejecutarTurno(combate, rival);
        assertEquals(3, ofensivo.getPocionesRestantes());
        assertTrue(c2.getPvActuales() < 100);

        c1.recibirDano(1);
        ofensivo.ejecutarTurno(combate, rival);
        assertEquals(2, ofensivo.getPocionesRestantes());
        assertEquals(39, c1.getPvActuales());
    }

    @Test
    void defensivoCambiaDeCriaturaSiSufreAlteracionYHayReservaSana() {
        MovimientoDano golpe = new MovimientoDano("Golpe", 40);
        Criatura activa = new Criatura("Activa", 80, 50, 50, golpe, golpe);
        Criatura reserva1 = new Criatura("Reserva1", 70, 50, 50, golpe, golpe);
        Criatura reserva2 = new Criatura("Reserva2", 95, 50, 50, golpe, golpe);
        Criatura rivalCriatura = new Criatura("Rival", 100, 50, 50, golpe, golpe);

        activa.setEstadoAlteracion(new Envenenado());

        Entrenador defensivo = new Entrenador("Defensivo",
                List.of(activa, reserva1, reserva2), new ComportamientoDefensivo());
        Entrenador rival = new Entrenador("Rival", List.of(rivalCriatura), new ComportamientoOfensivo());
        Combate combate = new Combate(defensivo, rival);

        defensivo.ejecutarTurno(combate, rival);

        assertSame(reserva2, defensivo.getCriaturaActiva());
        assertTrue(activa.tieneAlteracion());
    }

    @Test
    void defensivoCuraConMenosDelCincuentaPorCientoSiNoTieneAlteracion() {
        MovimientoDano golpe = new MovimientoDano("Golpe", 40);
        MovimientoCuracion cura = new MovimientoCuracion("Manantial", 25);
        Criatura activa = new Criatura("Tidefin", 100, 50, 50, golpe, cura);
        Criatura rivalCriatura = new Criatura("Rival", 100, 50, 50, golpe, golpe);

        activa.recibirDano(55);

        Entrenador defensivo = new Entrenador("Defensivo", List.of(activa), new ComportamientoDefensivo());
        Entrenador rival = new Entrenador("Rival", List.of(rivalCriatura), new ComportamientoOfensivo());
        Combate combate = new Combate(defensivo, rival);

        defensivo.ejecutarTurno(combate, rival);
        assertEquals(70, activa.getPvActuales());
    }

    @Test
    void comportamientoAlteradorPriorizaAlterarAntesDeAtacar() {
        MovimientoDano golpe = new MovimientoDano("Golpe", 50);
        MovimientoAlteracion dormir = new MovimientoAlteracion("Nana", "dormido", Dormido::new);

        Criatura c1 = new Criatura("Aquabub", 95, 45, 50, golpe, dormir);
        Criatura c2 = new Criatura("Rival", 100, 50, 50, golpe, golpe);

        Entrenador alterador = new Entrenador("Alt", List.of(c1), new ComportamientoAlterador());
        Entrenador rival = new Entrenador("Rival", List.of(c2), new ComportamientoOfensivo());
        Combate combate = new Combate(alterador, rival);

        alterador.ejecutarTurno(combate, rival);
        assertTrue(c2.tieneAlteracion());
        assertEquals(100, c2.getPvActuales());

        alterador.ejecutarTurno(combate, rival);
        assertTrue(c2.getPvActuales() < 100);
    }
}