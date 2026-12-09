import arena.alteraciones.Envenenada;
import arena.alteraciones.Dormida;
import arena.modelo.Criatura;
import arena.modelo.MovimientoCuracion;
import arena.modelo.MovimientoDano;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CriaturaTest {

    private Criatura crearCriatura() {
        return new Criatura("Test", 80, 50, 40, new MovimientoDano("Golpe", 40), new MovimientoCuracion("Cura", 20));
    }

    @Test
    void criaturaEmpiezaConVidaAlMaximoYSinAlteraciones() {
        Criatura c = crearCriatura();

        assertEquals("Test", c.getNombre());
        assertEquals(80, c.getPvMaximos());
        assertEquals(80, c.getPvActuales());
        assertEquals(50, c.getAtaque());
        assertEquals(40, c.getDefensa());
        assertNotNull(c.getMovimiento1());
        assertNotNull(c.getMovimiento2());
        assertFalse(c.tieneAlteracion());
        assertFalse(c.estaDebilitada());
        assertTrue(c.puedeActuar());
    }

    @Test
    void constructorRechazaDatosIncorrectos() {
        MovimientoDano golpe = new MovimientoDano("Golpe", 40);
        MovimientoCuracion cura = new MovimientoCuracion("Cura", 20);

        assertThrows(IllegalArgumentException.class, () -> new Criatura("", 80, 50, 40, golpe, cura));
        assertThrows(IllegalArgumentException.class, () -> new Criatura(null, 80, 50, 40, golpe, cura));
        assertThrows(IllegalArgumentException.class, () -> new Criatura("Test", 0, 50, 40, golpe, cura));
        assertThrows(IllegalArgumentException.class, () -> new Criatura("Test", 80, -1, 40, golpe, cura));
        assertThrows(IllegalArgumentException.class, () -> new Criatura("Test", 80, 50, 0, golpe, cura));
        assertThrows(IllegalArgumentException.class, () -> new Criatura("Test", 80, 50, 40, null, cura));
        assertThrows(IllegalArgumentException.class, () -> new Criatura("Test", 80, 50, 40, golpe, null));
    }

    @Test
    void recibirDanoReduceLosPuntosDeVida() {
        Criatura c = crearCriatura();

        c.recibirDano(20);
        assertEquals(60, c.getPvActuales());
        assertFalse(c.estaDebilitada());
    }

    @Test
    void losPuntosDeVidaNoPuedenSerNegativos() {
        Criatura c = crearCriatura();

        c.recibirDano(200);
        assertEquals(0, c.getPvActuales());
        assertTrue(c.estaDebilitada());
    }

    @Test
    void recibirDanoCeroNoModificaLaVida() {
        Criatura c = crearCriatura();

        c.recibirDano(0);
        assertEquals(80, c.getPvActuales());
    }

    @Test
    void recibirDanoNegativoLanzaExcepcion() {
        Criatura c = crearCriatura();

        assertThrows(IllegalArgumentException.class, () -> c.recibirDano(-10));
    }

    @Test
    void recuperarVidaAumentaLosPuntosDeVida() {
        Criatura c = crearCriatura();

        c.recibirDano(30);
        c.recuperarVida(20);
        assertEquals(70, c.getPvActuales());
    }

    @Test
    void recuperarVidaNoSuperaElMaximo() {
        Criatura c = crearCriatura();

        c.recuperarVida(50);
        assertEquals(80, c.getPvActuales());
    }

    @Test
    void recuperarVidaNoFuncionaSiEstaDebilitada() {
        Criatura c = crearCriatura();

        c.recibirDano(80);
        c.recuperarVida(30);

        assertEquals(0, c.getPvActuales());
        assertTrue(c.estaDebilitada());
    }

    @Test
    void recuperarVidaNegativaLanzaExcepcion() {
        Criatura c = crearCriatura();

        assertThrows(IllegalArgumentException.class, () -> c.recuperarVida(-10));
    }

    @Test
    void puedeAplicarUnaAlteracionSiNoTieneOtra() {
        Criatura c = crearCriatura();

        c.aplicarAlteracion(new Envenenada());
        assertTrue(c.tieneAlteracion());
        assertInstanceOf(Envenenada.class, c.getAlteracion());
    }

    @Test
    void noPuedeAplicarUnaSegundaAlteracion() {
        Criatura c = crearCriatura();

        c.aplicarAlteracion(new Envenenada());
        c.aplicarAlteracion(new Dormida());
        assertInstanceOf(Envenenada.class, c.getAlteracion());
    }

    @Test
    void noPuedeAplicarAlteracionSiEstaDebilitada() {
        Criatura c = crearCriatura();

        c.recibirDano(80);
        c.aplicarAlteracion(new Envenenada());

        assertFalse(c.tieneAlteracion());
    }

    @Test
    void noPuedeAplicarUnaAlteracionNula() {
        Criatura c = crearCriatura();

        c.aplicarAlteracion(null);
        assertFalse(c.tieneAlteracion());
    }

    @Test
    void puedeQuitarUnaAlteracion() {
        Criatura c = crearCriatura();

        c.aplicarAlteracion(new Envenenada());
        c.quitarAlteracion();

        assertFalse(c.tieneAlteracion());
        assertNull(c.getAlteracion());
    }

    @Test
    void puedeActuarCuandoNoTieneAlteraciones() {
        Criatura c = crearCriatura();
        assertTrue(c.puedeActuar());
    }

    @Test
    void dormidaNoPuedeActuar() {
        Criatura c = crearCriatura();

        c.aplicarAlteracion(new Dormida());
        assertFalse(c.puedeActuar());
    }

    @Test
    void envenenadaPuedeActuar() {
        Criatura c = crearCriatura();

        c.aplicarAlteracion(new Envenenada());
        assertTrue(c.puedeActuar());
    }

    @Test
    void criaturaDebilitadaNoPuedeActuar() {
        Criatura c = crearCriatura();

        c.recibirDano(80);
        assertFalse(c.puedeActuar());
    }

    @Test
    void aplicarEfectoDeVenenoReduceLaVida() {
        Criatura c = crearCriatura();

        c.aplicarAlteracion(new Envenenada());
        c.aplicarEfectoAlteracion();
        assertEquals(70, c.getPvActuales());
    }

    @Test
    void finalizarAlteracionTrasTresTurnos() {
        Criatura c = crearCriatura();
        c.aplicarAlteracion(new Envenenada());

        c.finalizarTurnoAlteracion();
        assertTrue(c.tieneAlteracion());

        c.finalizarTurnoAlteracion();
        assertTrue(c.tieneAlteracion());

        c.finalizarTurnoAlteracion();
        assertFalse(c.tieneAlteracion());
    }

    @Test
    void finalizarTurnoSinAlteracionNoProduceErrores() {
        Criatura c = crearCriatura();

        c.finalizarTurnoAlteracion();
        assertFalse(c.tieneAlteracion());
    }
}
