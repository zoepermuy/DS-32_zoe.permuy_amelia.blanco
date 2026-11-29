import alteraciones.Dormido;
import alteraciones.Envenenado;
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

class MovimientoTest {

    private Criatura crearCriatura(String nombre, int pv, int ataque, int defensa) {
        MovimientoDano dummy = new MovimientoDano("Golpe", 30);
        return new Criatura(nombre, pv, ataque, defensa, dummy, dummy);
    }

    @Test
    void movimientoDanoCalculaFormulaConSueloYMinimoUno() {
        MovimientoDano latigo = new MovimientoDano("Látigo de Zarza", 45);
        MovimientoDano toque = new MovimientoDano("Toque Suave", 1);
        Criatura thornox = crearCriatura("Thornox", 100, 55, 50);
        Criatura flameling = crearCriatura("Flameling", 80, 55, 40);

        assertEquals(30, latigo.calcularDano(thornox, flameling));

        Criatura muro = crearCriatura("Muro", 100, 10, 200);
        assertEquals(1, toque.calcularDano(thornox, muro));
    }

    @Test
    void movimientoDanoReducePvYDebilitaAlLlegarACero() {
        MovimientoDano torrente = new MovimientoDano("Torrente", 50);
        Criatura atacante = crearCriatura("Tidefin", 85, 80, 55);
        Criatura objetivo = crearCriatura("Objetivo", 30, 40, 40);

        Entrenador e1 = new Entrenador("E1", List.of(atacante), new ComportamientoOfensivo());
        Entrenador e2 = new Entrenador("E2", List.of(objetivo), new ComportamientoOfensivo());
        Combate combate = new Combate(e1, e2);

        torrente.ejecutar(combate, e1, atacante, e2, objetivo);

        assertEquals(0, objetivo.getPvActuales());
        assertTrue(objetivo.estaDebilitada());
    }

    @Test
    void movimientoAlteracionAplicaEstadoSoloSiRivalNoTieneNinguno() {
        MovimientoAlteracion niebla = new MovimientoAlteracion("Niebla Tóxica", "envenenado", Envenenado::new);
        MovimientoAlteracion nana = new MovimientoAlteracion("Nana", "dormido", Dormido::new);

        Criatura atacante = crearCriatura("Atacante", 80, 50, 50);
        Criatura objetivo = crearCriatura("Objetivo", 90, 50, 50);

        Entrenador e1 = new Entrenador("E1", List.of(atacante), new ComportamientoOfensivo());
        Entrenador e2 = new Entrenador("E2", List.of(objetivo), new ComportamientoOfensivo());
        Combate combate = new Combate(e1, e2);

        niebla.ejecutar(combate, e1, atacante, e2, objetivo);
        assertTrue(objetivo.tieneAlteracion());
        assertEquals("envenenado", objetivo.getEstadoAlteracion().getNombre());

        nana.ejecutar(combate, e1, atacante, e2, objetivo);
        assertEquals("envenenado", objetivo.getEstadoAlteracion().getNombre());
    }

    @Test
    void movimientoCuracionRespetaMaximoDePvYLimiteDeDosUsos() {
        MovimientoCuracion rocio = new MovimientoCuracion("Rocío Curativo", 25);
        Criatura leafbit = crearCriatura("Leafbit", 85, 45, 50);
        Criatura rival = crearCriatura("Rival", 90, 50, 50);

        Entrenador e1 = new Entrenador("E1", List.of(leafbit), new ComportamientoOfensivo());
        Entrenador e2 = new Entrenador("E2", List.of(rival), new ComportamientoOfensivo());
        Combate combate = new Combate(e1, e2);

        leafbit.recibirDano(40);
        assertEquals(2, rocio.getUsosRestantes());

        rocio.ejecutar(combate, e1, leafbit, e2, rival);
        assertEquals(70, leafbit.getPvActuales());
        assertEquals(1, rocio.getUsosRestantes());
        assertTrue(rocio.puedeUsarse());

        rocio.ejecutar(combate, e1, leafbit, e2, rival);
        assertEquals(85, leafbit.getPvActuales());
        assertEquals(0, rocio.getUsosRestantes());
        assertFalse(rocio.puedeUsarse());

        leafbit.recibirDano(30);
        rocio.ejecutar(combate, e1, leafbit, e2, rival);
        assertEquals(55, leafbit.getPvActuales());
    }
}