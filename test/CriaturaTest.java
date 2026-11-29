import alteraciones.Envenenado;
import comportamientos.ComportamientoOfensivo;
import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;
import movimientos.MovimientoCuracion;
import movimientos.MovimientoDano;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CriaturaTest {

    @Test
    void criaturaEmpiezaConVidaAlMaximoYSinAlteraciones() {
        Criatura flameling = new Criatura("Flameling", 80, 55, 40,
                new MovimientoDano("Brasa", 40),
                new MovimientoCuracion("Recuperar", 20));

        assertEquals(80, flameling.getPvActuales());
        assertEquals(80, flameling.getPvMaximos());
        assertFalse(flameling.tieneAlteracion());
        assertFalse(flameling.estaDebilitada());
    }

    @Test
    void pvNuncaBajanDeCeroNiSuperanElMaximo() {
        Criatura c = new Criatura("Test", 50, 40, 40,
                new MovimientoDano("Golpe", 30),
                new MovimientoCuracion("Cura", 25));

        int curadoAlMaximo = c.curar(30);
        assertEquals(0, curadoAlMaximo);
        assertEquals(50, c.getPvActuales());

        int danoAplicado = c.recibirDano(120);
        assertEquals(50, danoAplicado);
        assertEquals(0, c.getPvActuales());
        assertTrue(c.estaDebilitada());

        assertEquals(0, c.curar(25));
        assertEquals(0, c.getPvActuales());
    }

    @Test
    void formulaDeDanoCalculaSueloYMinimoUno() {
        MovimientoDano brasa = new MovimientoDano("Brasa", 40);
        MovimientoDano golpeDebil = new MovimientoDano("Toque", 1);
        Criatura flameling = new Criatura("Flameling", 80, 55, 40, brasa, golpeDebil);
        Criatura thornox = new Criatura("Thornox", 100, 55, 50, brasa, golpeDebil);

        assertEquals(22, brasa.calcularDano(flameling, thornox));
        assertEquals(1, golpeDebil.calcularDano(flameling, thornox));
    }

    @Test
    void movimientoCuracionTieneMaximoDosUsosPorCombate() {
        MovimientoCuracion manantial = new MovimientoCuracion("Manantial", 25);
        MovimientoDano torrente = new MovimientoDano("Torrente", 50);

        Criatura tidefin = new Criatura("Tidefin", 100, 40, 85, torrente, manantial);
        Criatura rival = new Criatura("Rival", 100, 40, 50, torrente, torrente);

        Entrenador e1 = new Entrenador("Jugador", List.of(tidefin), new ComportamientoOfensivo());
        Entrenador e2 = new Entrenador("Rival", List.of(rival), new ComportamientoOfensivo());
        Combate combate = new Combate(e1, e2);

        tidefin.recibirDano(80);
        assertTrue(manantial.puedeUsarse());

        manantial.ejecutar(combate, e1, tidefin, e2, rival);
        assertEquals(45, tidefin.getPvActuales());
        assertTrue(manantial.puedeUsarse());

        manantial.ejecutar(combate, e1, tidefin, e2, rival);
        assertEquals(70, tidefin.getPvActuales());
        assertFalse(manantial.puedeUsarse());
    }
}