import arena.alteraciones.Envenenada;
import arena.modelo.*;
import arena.comportamientos.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComportamientoTest {

    private Criatura crearCriatura(String nombre, int vida, int ataque, Movimiento movimiento1, Movimiento movimiento2) {
        return new Criatura(nombre, vida, ataque, 50, movimiento1, movimiento2);
    }

    @Test
    void ofensivoUsaPocionCuandoTieneMenosDelDiezPorCientoDeVida() {
        Criatura activa = crearCriatura("Activa", 100, 50, new MovimientoDano("Golpe", 40), new MovimientoDano("Brasa", 60));
        Criatura rival = crearCriatura("Rival", 200, 50, new MovimientoDano("Golpe", 40), new MovimientoDano("Brasa", 60));

        Entrenador e1 = new Entrenador("E1", List.of(activa));
        Entrenador e2 = new Entrenador("E2", List.of(rival));

        Ofensivo ofensivo = new Ofensivo();
        e1.setComportamiento(ofensivo);
        e2.setComportamiento(new Ofensivo());

        Combate combate = new Combate(e1, e2);

        activa.recibirDano(95);
        ofensivo.ejecutarTurno(combate);

        assertEquals(35, activa.getPvActuales());
        assertEquals(2, e1.getPocRestantes());
    }

    @Test
    void ofensivoEligeElMovimientoQueHaceMasDano() {
        MovimientoDano golpeDebil = new MovimientoDano("Debil", 20);
        MovimientoDano golpeFuerte = new MovimientoDano("Fuerte", 60);

        Criatura activa = crearCriatura("Activa", 100, 50, golpeDebil, golpeFuerte);
        Criatura rival = crearCriatura("Rival", 200, 50, new MovimientoDano("Golpe", 20), new MovimientoDano("Brasa", 30));

        Entrenador e1 = new Entrenador("E1", List.of(activa));
        Entrenador e2 = new Entrenador("E2", List.of(rival));

        Ofensivo ofensivo = new Ofensivo();
        e1.setComportamiento(ofensivo);
        e2.setComportamiento(new Ofensivo());

        Combate combate = new Combate(e1, e2);
        ofensivo.ejecutarTurno(combate);
        assertEquals(170, rival.getPvActuales());
    }

    @Test
    void ofensivoEligeComoSustitutaLaCriaturaConMasAtaque() {
        Criatura c1 = crearCriatura("C1", 100, 30, new MovimientoDano("Golpe", 20), new MovimientoDano("Brasa", 30));
        Criatura c2 = crearCriatura("C2", 100, 70, new MovimientoDano("Golpe", 20), new MovimientoDano("Brasa", 30));
        Criatura c3 = crearCriatura("C3", 100, 55, new MovimientoDano("Golpe", 20), new MovimientoDano("Brasa", 30));

        Entrenador entrenador = new Entrenador("E1", List.of(c1, c2, c3));
        Ofensivo ofensivo = new Ofensivo();
        entrenador.setComportamiento(ofensivo);

        c1.recibirDano(100);
        assertEquals(1, ofensivo.elegirSustituto(entrenador));
    }

    @Test
    void defensivoUsaPocionPorDebajoDelTreintaPorCiento() {
        Criatura activa = crearCriatura("Activa", 100, 50, new MovimientoDano("Golpe", 40), new MovimientoDano("Brasa", 60));
        Criatura rival = crearCriatura("Rival", 200, 50, new MovimientoDano("Golpe", 40), new MovimientoDano("Brasa", 60));

        Entrenador e1 = new Entrenador("E1", List.of(activa));
        Entrenador e2 = new Entrenador("E2", List.of(rival));

        Defensivo defensivo = new Defensivo();
        e1.setComportamiento(defensivo);
        e2.setComportamiento(new Ofensivo());

        Combate combate = new Combate(e1, e2);

        activa.recibirDano(75);
        defensivo.ejecutarTurno(combate);

        assertEquals(55, activa.getPvActuales());
        assertEquals(2, e1.getPocRestantes());
    }

    @Test
    void defensivoCambiaSiTieneUnaAlteracionYHayUnaReservaSinAlterar() {
        Criatura activa = crearCriatura("Activa", 100, 50, new MovimientoDano("Golpe", 40), new MovimientoDano("Brasa", 60));
        Criatura reserva1 = crearCriatura("Reserva1", 70, 40, new MovimientoDano("Golpe", 40), new MovimientoDano("Brasa", 60));
        Criatura reserva2 = crearCriatura("Reserva2", 95, 45, new MovimientoDano("Golpe", 40), new MovimientoDano("Brasa", 60));
        Criatura rival = crearCriatura("Rival", 200, 50, new MovimientoDano("Golpe", 40), new MovimientoDano("Brasa", 60));

        Entrenador e1 = new Entrenador("E1", List.of(activa, reserva1, reserva2));
        Entrenador e2 = new Entrenador("E2", List.of(rival));

        Defensivo defensivo = new Defensivo();
        e1.setComportamiento(defensivo);
        e2.setComportamiento(new Ofensivo());

        Combate combate = new Combate(e1, e2);
        activa.aplicarAlteracion(new Envenenada());
        defensivo.ejecutarTurno(combate);
        assertSame(reserva2, e1.getCriaturaActiva());
    }

    @Test
    void defensivoUsaMovimientoDeCuracionSiTieneMenosDeLaMitadDeVida() {
        MovimientoCuracion cura = new MovimientoCuracion("Cura", 20);

        Criatura activa = crearCriatura("Activa", 100, 50, cura, new MovimientoDano("Golpe", 40));
        Criatura rival = crearCriatura("Rival", 200, 50, new MovimientoDano("Golpe", 40), new MovimientoDano("Brasa", 60));

        Entrenador e1 = new Entrenador("E1", List.of(activa));
        Entrenador e2 = new Entrenador("E2", List.of(rival));

        Defensivo defensivo = new Defensivo();
        e1.setComportamiento(defensivo);
        e2.setComportamiento(new Ofensivo());

        Combate combate = new Combate(e1, e2);

        // se gastan las pociones antes de quitarle vida a la criatura
        e1.usarPoc();
        e1.usarPoc();
        e1.usarPoc();
        activa.recibirDano(60);

        defensivo.ejecutarTurno(combate);

        assertEquals(60, activa.getPvActuales());
        assertEquals(0, e1.getPocRestantes());
        assertEquals(1, cura.getUsosRestantes());
    }

    @Test
    void defensivoIntentaAlterarAlRivalSiNoTieneNinguna() {
        MovimientoAlteracion veneno = new MovimientoAlteracion("Veneno", Envenenada::new);

        Criatura activa = crearCriatura("Activa", 100, 50, new MovimientoDano("Golpe", 40), veneno);
        Criatura rival = crearCriatura("Rival", 200, 50, new MovimientoDano("Golpe", 40), new MovimientoDano("Brasa", 60));

        Entrenador e1 = new Entrenador("E1", List.of(activa));
        Entrenador e2 = new Entrenador("E2", List.of(rival));

        Defensivo defensivo = new Defensivo();
        e1.setComportamiento(defensivo);
        e2.setComportamiento(new Ofensivo());

        Combate combate = new Combate(e1, e2);

        defensivo.ejecutarTurno(combate);

        assertTrue(rival.tieneAlteracion());
        assertInstanceOf(Envenenada.class, rival.getAlteracion());
    }

    @Test
    void alteradorAplicaUnaAlteracionAlRival() {
        MovimientoAlteracion veneno = new MovimientoAlteracion("Veneno", Envenenada::new);

        Criatura activa = crearCriatura("Activa", 100, 50, new MovimientoDano("Golpe", 20), veneno);
        Criatura rival = crearCriatura("Rival", 200, 50, new MovimientoDano("Golpe", 20), new MovimientoDano("Brasa", 30));

        Entrenador e1 = new Entrenador("E1", List.of(activa));
        Entrenador e2 = new Entrenador("E2", List.of(rival));

        Alterador alterador = new Alterador();
        e1.setComportamiento(alterador);
        e2.setComportamiento(new Ofensivo());

        Combate combate = new Combate(e1, e2);
        alterador.ejecutarTurno(combate);

        assertTrue(rival.tieneAlteracion());
        assertInstanceOf(Envenenada.class, rival.getAlteracion());
    }

    @Test
    void alteradorAtacaSiElRivalYaTieneUnaAlteracion() {
        MovimientoDano golpeDebil = new MovimientoDano("Debil", 20);
        MovimientoDano golpeFuerte = new MovimientoDano("Fuerte", 60);

        Criatura activa = crearCriatura("Activa", 100, 50, golpeDebil, golpeFuerte);
        Criatura rival = crearCriatura("Rival", 200, 50, new MovimientoDano("Golpe", 20), new MovimientoDano("Brasa", 30));

        rival.aplicarAlteracion(new Envenenada());

        Entrenador e1 = new Entrenador("E1", List.of(activa));
        Entrenador e2 = new Entrenador("E2", List.of(rival));

        Alterador alterador = new Alterador();
        e1.setComportamiento(alterador);
        e2.setComportamiento(new Ofensivo());

        Combate combate = new Combate(e1, e2);
        alterador.ejecutarTurno(combate);

        assertEquals(170, rival.getPvActuales());
    }

    @Test
    void alteradorEligeLaCriaturaConMasVidaComoSustituta() {
        Criatura c1 = crearCriatura("C1", 100, 30, new MovimientoDano("Golpe", 20), new MovimientoDano("Brasa", 30));
        Criatura c2 = crearCriatura("C2", 100, 70, new MovimientoDano("Golpe", 20), new MovimientoDano("Brasa", 30));
        Criatura c3 = crearCriatura("C3", 100, 55, new MovimientoDano("Golpe", 20), new MovimientoDano("Brasa", 30));

        Entrenador entrenador = new Entrenador("E1", List.of(c1, c2, c3));
        Alterador alterador = new Alterador();
        entrenador.setComportamiento(alterador);

        c1.recibirDano(100);
        c2.recibirDano(40);

        assertEquals(2, alterador.elegirSustituto(entrenador));
    }
}