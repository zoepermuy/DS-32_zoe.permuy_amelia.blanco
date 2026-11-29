import alteraciones.Confuso;
import alteraciones.Dormido;
import alteraciones.Envenenado;
import alteraciones.EstadoAlteracion;
import alteraciones.Paralizado;
import alteraciones.SinAlteracion;
import comportamientos.ComportamientoAlterador;
import comportamientos.ComportamientoDefensivo;
import comportamientos.ComportamientoEntrenador;
import comportamientos.ComportamientoOfensivo;
import eventos.ComentaristaCombate;
import eventos.EstadisticasCombate;
import eventos.LoggerCombate;
import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;
import movimientos.MovimientoAlteracion;
import movimientos.MovimientoCuracion;
import movimientos.MovimientoDano;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CoberturaCompletaTest {

    private Criatura crearCriatura(String nombre, int pv, int ataque, int defensa) {
        MovimientoDano golpe = new MovimientoDano("Golpe", 35);
        MovimientoCuracion cura = new MovimientoCuracion("Curar", 20);
        return new Criatura(nombre, pv, ataque, defensa, golpe, cura);
    }

    @Test
    void cubreObservadoresYFlujoDeCombate() {
        LoggerCombate logger = new LoggerCombate();
        EstadisticasCombate stats = new EstadisticasCombate();
        ComentaristaCombate comentarista = new ComentaristaCombate();

        Criatura c1 = crearCriatura("C1", 80, 50, 50);
        Criatura c2 = crearCriatura("C2", 80, 50, 50);
        Entrenador e1 = new Entrenador("E1", List.of(c1, c2), new ComportamientoOfensivo());
        MovimientoDano golpe = new MovimientoDano("Golpe", 30);
        EstadoAlteracion dormido = new Dormido();

        logger.alEnviarCriaturaInicial(e1, c1);
        logger.alIniciarTurno(1, e1);
        logger.alEnviarCriatura(e1, c2);
        logger.alCambiarCriatura(e1, c1, c2);
        logger.alUsarPocion(e1, c1, 20, 2);
        logger.alRecuperarPv(c1, 10);
        logger.alRecuperarPv(c1, 15);
        logger.alUsarMovimiento(c1, golpe);
        logger.alRecibirDano(c2, 12);
        logger.alAplicarAlteracion(c2, "dormido");
        c2.setEstadoAlteracion(dormido);
        logger.alAlteracionSinEfecto(c2);
        logger.alBloquearPorAlteracion(c2, dormido);
        logger.alSufrirDanoPorAlteracion(c2, dormido, 8);
        logger.alFinalizarAlteracion(c2, dormido);
        logger.alDebilitarseCriatura(c2);
        logger.alTerminarCombate(e1, 5);
        assertEquals(16, logger.getLineas().size());

        stats.alEnviarCriaturaInicial(e1, c1);
        stats.alIniciarTurno(1, e1);
        stats.alEnviarCriatura(e1, c2);
        stats.alCambiarCriatura(e1, c1, c2);
        stats.alUsarPocion(e1, c1, 20, 2);
        stats.alUsarMovimiento(c1, golpe);
        stats.alRecibirDano(c2, 12);
        stats.alRecuperarPv(c1, 10);
        stats.alAplicarAlteracion(c2, "dormido");
        stats.alAlteracionSinEfecto(c2);
        stats.alBloquearPorAlteracion(c2, dormido);
        stats.alSufrirDanoPorAlteracion(c2, dormido, 8);
        stats.alFinalizarAlteracion(c2, dormido);
        stats.alDebilitarseCriatura(c2);
        stats.alTerminarCombate(e1, 5);
        assertEquals(20, stats.getDanoTotal());
        assertEquals(1, stats.getPocionesUsadas());
        assertEquals(1, stats.getCriaturasDebilitadas());

        comentarista.alEnviarCriaturaInicial(e1, c1);
        comentarista.alIniciarTurno(1, e1);
        comentarista.alEnviarCriatura(e1, c2);
        comentarista.alCambiarCriatura(e1, c1, c2);
        comentarista.alUsarPocion(e1, c1, 20, 2);
        comentarista.alUsarMovimiento(c1, golpe);
        comentarista.alRecibirDano(c2, 12);
        comentarista.alRecuperarPv(c1, 10);
        comentarista.alAplicarAlteracion(c2, "dormido");
        comentarista.alAlteracionSinEfecto(c2);
        comentarista.alBloquearPorAlteracion(c2, dormido);
        comentarista.alSufrirDanoPorAlteracion(c2, dormido, 8);
        comentarista.alFinalizarAlteracion(c2, dormido);
        comentarista.alDebilitarseCriatura(c2);
        comentarista.alTerminarCombate(e1, 5);
        assertEquals(2, comentarista.getComentarios().size());
    }

    @Test
    void cubreComportamientosCambiosYLimitesDeCuracion() {
        MovimientoDano golpeA = new MovimientoDano("Golpe A", 40);
        MovimientoDano golpeB = new MovimientoDano("Golpe B", 40);
        MovimientoDano golpeFuerte = new MovimientoDano("Golpe Fuerte", 60);
        MovimientoAlteracion veneno = new MovimientoAlteracion("Veneno", "envenenado", Envenenado::new);
        MovimientoCuracion cura = new MovimientoCuracion("Cura", 25);

        Criatura activa = new Criatura("Activa", 100, 50, 50, golpeA, golpeB);
        Criatura reservaConAlteracion = new Criatura("ResAlt", 95, 50, 50, veneno, cura);
        reservaConAlteracion.setEstadoAlteracion(new Confuso());
        Criatura reservaSana = new Criatura("ResSana", 98, 50, 50, golpeA, cura);
        Criatura rival = new Criatura("Rival", 100, 50, 50, golpeA, golpeFuerte);

        activa.setEstadoAlteracion(new Envenenado());
        Entrenador def = new Entrenador("Def",
                List.of(activa, reservaConAlteracion, reservaSana),
                new ComportamientoDefensivo());
        Entrenador of = new Entrenador("Of", List.of(rival), new ComportamientoOfensivo());
        Combate combate = new Combate(def, of);

        def.ejecutarTurno(combate, of);
        assertSame(reservaSana, def.getCriaturaActiva());
        of.ejecutarTurno(combate, def);

        Criatura defCura = new Criatura("DefCura", 100, 50, 50, cura, golpeA);
        defCura.recibirDano(80);
        Entrenador eDefCura = new Entrenador("DefCuraE", List.of(defCura), new ComportamientoDefensivo());
        eDefCura.consumirPocion();
        eDefCura.consumirPocion();
        eDefCura.consumirPocion();
        eDefCura.ejecutarTurno(combate, of);
        assertEquals(45, defCura.getPvActuales());

        cura.ejecutar(combate, eDefCura, defCura, of, rival);
        assertFalse(cura.puedeUsarse());
        int pvAntesTercera = defCura.getPvActuales();
        cura.ejecutar(combate, eDefCura, defCura, of, rival);
        assertEquals(pvAntesTercera, defCura.getPvActuales());

        Criatura defAlt = new Criatura("DefAlt", 100, 50, 50, cura, veneno);
        defAlt.recibirDano(60);
        Entrenador eDefAlt = new Entrenador("DefAltE", List.of(defAlt), new ComportamientoDefensivo());
        eDefAlt.consumirPocion();
        eDefAlt.consumirPocion();
        eDefAlt.consumirPocion();
        eDefAlt.ejecutarTurno(combate, of);
        assertTrue(rival.tieneAlteracion());

        ComportamientoAlterador compAlt = new ComportamientoAlterador();
        Criatura altCriatura = new Criatura("AltC", 100, 50, 50, veneno, cura);
        altCriatura.recibirDano(95);
        Criatura altReserva = new Criatura("AltRes", 85, 70, 50, golpeA, cura);
        Entrenador alt = new Entrenador("Alt", List.of(altCriatura, altReserva), compAlt);
        assertSame(altReserva, compAlt.elegirSustituta(alt, alt.getReservaNoDebilitada()));

        Combate combateAlt = new Combate(alt, of);
        alt.ejecutarTurno(combateAlt, of);
        assertEquals(2, alt.getPocionesRestantes());
        assertEquals(35, altCriatura.getPvActuales());
    }

    @Test
    void cubreEstadosAlteracionVictoriaRivalYEmpateSimultaneo() {
        MovimientoDano golpe = new MovimientoDano("Golpe", 40);
        MovimientoAlteracion dormir = new MovimientoAlteracion("Dormir", "dormido", Dormido::new);

        for (ComportamientoEntrenador comp : List.of(
                new ComportamientoOfensivo(),
                new ComportamientoDefensivo(),
                new ComportamientoAlterador())) {
            Criatura confusa = new Criatura("Confusa", 8, 50, 50, golpe, golpe);
            confusa.recibirDano(7);
            confusa.setEstadoAlteracion(new Confuso());
            Entrenador e1 = new Entrenador("E1", List.of(confusa), comp);
            Entrenador e2 = new Entrenador("E2", List.of(crearCriatura("Rival", 80, 40, 40)), new ComportamientoOfensivo());
            Combate c = new Combate(e1, e2);
            assertDoesNotThrow(() -> e1.ejecutarTurno(c, e2));
        }

        Criatura deb = crearCriatura("Deb", 10, 30, 30);
        deb.recibirDano(10);
        Entrenador e1 = new Entrenador("E1", List.of(deb), new ComportamientoOfensivo());
        Entrenador e2 = new Entrenador("E2", List.of(crearCriatura("Rival", 80, 40, 40)), new ComportamientoOfensivo());
        Combate combate = new Combate(e1, e2);

        dormir.ejecutar(combate, e2, e2.getCriaturaActiva(), e1, deb);

        Confuso conf = new Confuso();
        assertFalse(conf.alIntentarActuar(combate, e1, deb, e2));
        conf.alFinalizarTurnoCriatura(combate, e1, deb);

        Dormido dorm = new Dormido();
        assertFalse(dorm.alIntentarActuar(combate, e1, deb, e2));
        dorm.alFinalizarTurnoCriatura(combate, e1, deb);

        Envenenado env = new Envenenado();
        assertFalse(env.alIntentarActuar(combate, e1, deb, e2));
        env.alFinalizarTurnoCriatura(combate, e1, deb);
        env.alDebilitarse(deb);

        Paralizado par = new Paralizado();
        assertEquals("paralizado", par.getNombre());
        assertFalse(par.alIntentarActuar(combate, e1, deb, e2));
        par.alFinalizarTurnoCriatura(combate, e1, deb);
        par.alDebilitarse(deb);

        SinAlteracion sin = new SinAlteracion();
        assertEquals("sin alteración", sin.getNombre());
        assertFalse(sin.tieneAlteracion());
        assertFalse(sin.alIntentarActuar(combate, e1, deb, e2));
        sin.alFinalizarTurnoCriatura(combate, e1, deb);
        sin.alDebilitarse(deb);

        Criatura sana2 = crearCriatura("Sana2", 50, 50, 50);
        Entrenador eGana2A = new Entrenador("EA", List.of(deb), new ComportamientoOfensivo());
        Entrenador eGana2B = new Entrenador("EB", List.of(sana2), new ComportamientoOfensivo());
        Combate combateGana2 = new Combate(eGana2A, eGana2B);
        combateGana2.iniciar();
        assertTrue(combateGana2.isTerminado());
        assertSame(eGana2B, combateGana2.getGanador());

        Criatura c1 = new Criatura("C1", 8, 50, 50, golpe, golpe);
        c1.recibirDano(7);
        c1.setEstadoAlteracion(new Envenenado());
        Criatura c2 = crearCriatura("C2", 1, 50, 50);
        Entrenador emp1 = new Entrenador("Emp1", List.of(c1), new ComportamientoOfensivo());
        Entrenador emp2 = new Entrenador("Emp2", List.of(c2), new ComportamientoOfensivo());
        Combate combateEmpate = new Combate(emp1, emp2);
        combateEmpate.iniciar();
        combateEmpate.ejecutarSiguienteTurno();
        assertTrue(combateEmpate.isTerminado());
        assertSame(emp1, combateEmpate.getGanador());
        assertTrue(combateEmpate.getNumeroTurno() > 0);
    }
}