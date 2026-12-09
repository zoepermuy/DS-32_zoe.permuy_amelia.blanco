import arena.alteraciones.*;
import arena.comportamientos.*;
import arena.modelo.*;
import arena.observadores.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class CombateYMovimientosTest {
    private Criatura criatura(String nombre, int pv, Movimiento a, Movimiento b) {
        return new Criatura(nombre, pv, 50, 50, a, b);
    }
    private Criatura criatura(String nombre, int pv) {
        return criatura(nombre, pv, new MovimientoDano("Golpe", 40), new MovimientoDano("Fuerte", 60));
    }
    private Entrenador entrenador(String nombre, Criatura... equipo) {
        return new Entrenador(nombre, Arrays.asList(equipo));
    }

    @Test void danoAplicaFormulaYMinimo() {
        Criatura atacante = criatura("A", 100), objetivo = criatura("B", 100);
        new MovimientoDano("D", 40).ejecutar(atacante, objetivo);
        assertEquals(80, objetivo.getPvActuales());
        Criatura sinAtaque = new Criatura("C", 10, 0, 1, new MovimientoDano("D", 1), new MovimientoDano("E", 1));
        new MovimientoDano("D", 1).ejecutar(sinAtaque, objetivo);
        assertEquals(79, objetivo.getPvActuales());
        assertThrows(IllegalArgumentException.class, () -> new MovimientoDano("D", 0));
        assertThrows(IllegalArgumentException.class, () -> new MovimientoDano(" ", 1));
    }

    @Test void curacionTieneDosUsosYNoReanima() {
        MovimientoCuracion cura = new MovimientoCuracion("Cura", 20);
        Criatura c = criatura("A", 100);
        c.recibirDano(60);
        cura.ejecutar(c, c);
        cura.ejecutar(c, c);
        cura.ejecutar(c, c);
        assertEquals(80, c.getPvActuales());
        assertFalse(cura.puedeUsarse());
        cura.reiniciarUsos();
        assertEquals(2, cura.getUsosRestantes());
        c.recibirDano(100);
        cura.ejecutar(c, c);
        assertEquals(0, c.getPvActuales());
        assertEquals(2, cura.getUsosRestantes());
        assertThrows(IllegalArgumentException.class, () -> new MovimientoCuracion("C", 0));
    }

    @Test void alteracionNoSustituyeOtraYValidaFabrica() {
        Criatura a = criatura("A", 80), b = criatura("B", 80);
        MovimientoAlteracion dormir = new MovimientoAlteracion("Dormir", Dormida::new);
        dormir.ejecutar(a, b);
        new MovimientoAlteracion("Veneno", Envenenada::new).ejecutar(a, b);
        assertInstanceOf(Dormida.class, b.getAlteracion());
        b.quitarAlteracion();
        assertThrows(IllegalStateException.class, () -> new MovimientoAlteracion("X", () -> null).ejecutar(a, b));
        assertThrows(IllegalArgumentException.class, () -> new MovimientoAlteracion("X", null));
    }

    @Test void alteracionesDuranTresTurnosYParalisisAlterna() {
        for (AlteracionTemporal estado : Arrays.asList(new Dormida(), new Envenenada(), new Confusa(), new Paralizada())) {
            Criatura c = criatura("A", 80); c.aplicarAlteracion(estado);
            for (int i = 0; i < 2; i++) {
                c.aplicarEfectoAlteracion();
                c.finalizarTurnoAlteracion();
                assertTrue(c.tieneAlteracion());
            }
            c.aplicarEfectoAlteracion();
            c.finalizarTurnoAlteracion();
            assertFalse(c.tieneAlteracion());
            if (estado instanceof Envenenada || estado instanceof Confusa)
                assertEquals(50, c.getPvActuales());
            else
                assertEquals(80, c.getPvActuales());
            estado.avanzarTurno();
            assertTrue(estado.haTerminado());
        }
        Paralizada p = new Paralizada();
        assertFalse(p.puedeActuar());
        p.avanzarTurno();
        assertTrue(p.puedeActuar());
        p.avanzarTurno();
        assertFalse(p.puedeActuar());
        Criatura pequena = criatura("P", 1); new Confusa().aplicarEfecto(pequena); assertTrue(pequena.estaDebilitada());
    }

    @Test void entrenadorValidaEquipoYRecursos() {
        Criatura a = criatura("A", 100), b = criatura("B", 100);
        assertThrows(IllegalArgumentException.class, () -> entrenador("", a));
        assertThrows(IllegalArgumentException.class, () -> new Entrenador("E", null));
        assertThrows(IllegalArgumentException.class, () -> entrenador("E"));
        assertThrows(IllegalArgumentException.class, () -> entrenador("E", a, b, a, b));
        assertThrows(IllegalArgumentException.class, () -> entrenador("E", a, null));
        Entrenador e = entrenador("E", a, b);
        assertThrows(IllegalArgumentException.class, () -> e.setComportamiento(null));
        e.getEquipo().clear();
        assertEquals(2, e.getEquipo().size());
        assertFalse(e.cambiarCtr(-1));
        assertFalse(e.cambiarCtr(2));
        assertFalse(e.cambiarCtr(0));
        assertTrue(e.cambiarCtr(1));
        assertTrue(e.cambiarAutomaticamente());
        a.recibirDano(90);
        assertTrue(e.usarPoc());
        assertEquals(40, a.getPvActuales());
        assertTrue(e.usarPoc());
        assertTrue(e.usarPoc());
        assertFalse(e.usarPoc());
        e.reiniciarPociones();
        assertEquals(3, e.getPocRestantes());
        b.recibirDano(100);
        assertFalse(e.cambiarCtr(1));
        assertFalse(e.cambiarAutomaticamente());
    }

    @Test void combateAlternaTurnosYRechazaAccionesInvalidas() {
        Criatura a = criatura("A", 100), b = criatura("B", 100), reserva = criatura("R", 100);
        Entrenador e1 = entrenador("E1", a, reserva), e2 = entrenador("E2", b);
        Combate combate = new Combate(e1, e2);
        assertThrows(IllegalArgumentException.class, () -> new Combate(e1, e1));
        assertThrows(IllegalArgumentException.class, () -> new Combate(null, e2));
        assertFalse(combate.realizarMovimiento(null));
        assertFalse(combate.realizarMovimiento(new MovimientoDano("Ajeno", 1)));
        assertFalse(combate.cambiarCriatura(0));
        assertEquals(0, combate.getTurnos());
        assertTrue(combate.realizarMovimiento(a.getMovimiento1()));
        assertEquals(80, b.getPvActuales());
        assertEquals(20, combate.getDanoTotal());
        assertSame(e2, combate.getEActual());
        assertTrue(combate.usarPocion());
        assertEquals(1, combate.getPocionesUtilizadas());
        assertEquals(2, combate.getTurnos());
        assertTrue(combate.cambiarCriatura(1));
        assertSame(reserva, e1.getCriaturaActiva());
        List<String> copia = combate.getRegistro();
        copia.clear();
        assertFalse(combate.getRegistro().isEmpty());
    }

    @Test void dormirPierdeMovimientoPeroPermitePocion() {
        Criatura a = criatura("A", 100), b = criatura("B", 100);
        Entrenador e1 = entrenador("E1", a), e2 = entrenador("E2", b);
        Combate c = new Combate(e1, e2);
        a.aplicarAlteracion(new Dormida());
        a.recibirDano(50);
        assertFalse(c.realizarMovimiento(a.getMovimiento1()));
        assertEquals(1, c.getTurnos());
        assertTrue(c.usarPocion());
        assertTrue(c.usarPocion());
        assertEquals(80, a.getPvActuales());
        assertEquals(3, c.getTurnos());
        assertTrue(a.tieneAlteracion());
    }

    @Test void dobleDebilitamientoDaVictoriaAlEntrenadorDelTurnoYNotifica() {
        Criatura a = criatura("A", 8), b = criatura("B", 8);
        Entrenador e1 = entrenador("E1", a), e2 = entrenador("E2", b);
        Combate c = new Combate(e1, e2);
        a.aplicarAlteracion(new Envenenada()); a.recibirDano(7);
        List<String> avisos = new ArrayList<>();
        ObservadorCombate observador = (e, criatura) -> avisos.add(criatura.getNombre());
        c.agregarObservador(observador);
        c.agregarObservador(observador);
        c.agregarObservador(null);
        assertTrue(c.realizarMovimiento(a.getMovimiento1()));
        assertTrue(c.isTerminado());
        assertSame(e1, c.geteGanador());
        assertEquals(2, c.getCriaturasDebilitadas());
        assertEquals(9, c.getDanoTotal());
        assertEquals(Arrays.asList("A", "B"), avisos);
        assertFalse(c.usarPocion());
        assertFalse(c.cambiarCriatura(0));
        assertFalse(c.realizarMovimiento(a.getMovimiento1()));
        c.eliminarObservador(observador);
    }

    @Test void alDebilitarseSaleLaReservaYAlteracionDeReservaNoAvanza() {
        Criatura a = criatura("A", 100), b = criatura("B", 10), reserva = criatura("R", 100);
        Entrenador e1 = entrenador("E1", a), e2 = entrenador("E2", b, reserva);
        reserva.aplicarAlteracion(new Dormida());
        Combate c = new Combate(e1, e2);
        assertTrue(c.realizarMovimiento(a.getMovimiento1()));
        assertSame(reserva, e2.getCriaturaActiva());
        assertFalse(c.isTerminado());
        assertEquals(1, c.getCriaturasDebilitadas());
        assertFalse(c.realizarMovimiento(reserva.getMovimiento1()));
        assertTrue(reserva.tieneAlteracion());
    }


    @Test
    void mainEjecutaSimulacionEImprimeRegistroEstadisticasYComentarios() {
        java.io.PrintStream salidaOriginal = System.out;
        java.io.ByteArrayOutputStream captura = new java.io.ByteArrayOutputStream();
        try {
            System.setOut(new java.io.PrintStream(captura, true, java.nio.charset.StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setOut(salidaOriginal);
        }

        String salida = captura.toString(java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(salida.contains("Jugador envía a Flameling."));
        assertTrue(salida.contains("Rival envía a Tidefin."));
        assertTrue(salida.contains("ESTADÍSTICAS"));
        assertTrue(salida.contains("Turnos: 44"));
        assertTrue(salida.contains("Ganador: Rival"));
        assertTrue(salida.contains("Daño total: 746"));
    }
}

