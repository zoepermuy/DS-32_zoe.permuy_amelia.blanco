import alteraciones.Confuso;
import alteraciones.Dormido;
import alteraciones.Envenenado;
import comportamientos.ComportamientoDefensivo;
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

class CombateEventosTest {

    @Test
    void simulacionCompletaConObservadoresYComentarista() {
        Criatura flameling = new Criatura("Flameling", 80, 55, 40,
                new MovimientoDano("Brasa", 40),
                new MovimientoAlteracion("Niebla Tóxica", "envenenado", Envenenado::new));

        Criatura aquabub = new Criatura("Aquabub", 95, 45, 50,
                new MovimientoDano("Chorro de Agua", 40),
                new MovimientoAlteracion("Nana", "dormido", Dormido::new));

        Criatura leafbit = new Criatura("Leafbit", 85, 45, 50,
                new MovimientoDano("Hoja Cortante", 40),
                new MovimientoCuracion("Rocío Curativo", 25));

        Criatura thornox = new Criatura("Thornox", 100, 55, 50,
                new MovimientoDano("Látigo de Zarza", 45),
                new MovimientoAlteracion("Espora Venenosa", "envenenado", Envenenado::new));

        Criatura tidefin = new Criatura("Tidefin", 85, 40, 55,
                new MovimientoDano("Torrente", 50),
                new MovimientoCuracion("Manantial", 25));

        Criatura blazetail = new Criatura("Blazetail", 90, 45, 50,
                new MovimientoDano("Chorro de Fuego", 50),
                new MovimientoAlteracion("Destello Aturdidor", "confuso", Confuso::new));

        Entrenador jugador = new Entrenador("Jugador",
                List.of(flameling, aquabub, leafbit), new ComportamientoDefensivo());
        Entrenador rival = new Entrenador("Rival",
                List.of(thornox, tidefin, blazetail), new ComportamientoOfensivo());

        Combate combate = new Combate(jugador, rival);
        LoggerCombate logger = new LoggerCombate();
        EstadisticasCombate stats = new EstadisticasCombate();
        ComentaristaCombate comentarista = new ComentaristaCombate();

        combate.agregarObservador(logger);
        combate.agregarObservador(stats);
        combate.agregarObservador(comentarista);

        combate.simularCombateCompleto();

        assertTrue(combate.isTerminado());
        assertNotNull(combate.getGanador());
        assertTrue(stats.getTurnosJugados() > 0);
        assertTrue(stats.getDanoTotal() > 0);
        assertTrue(stats.getCriaturasDebilitadas() >= 3);
        assertFalse(logger.getLineas().isEmpty());
        assertFalse(comentarista.getComentarios().isEmpty());
    }
}