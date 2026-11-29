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

import java.util.List;

public class Main {

    public static void main(String[] args) {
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
        EstadisticasCombate estadisticas = new EstadisticasCombate();
        ComentaristaCombate comentarista = new ComentaristaCombate();

        combate.agregarObservador(logger);
        combate.agregarObservador(estadisticas);
        combate.agregarObservador(comentarista);

        combate.simularCombateCompleto();

        System.out.println(logger.getRegistroCompleto());
        System.out.println();
        System.out.println(estadisticas.resumenEstadisticas());
        System.out.println();
        for (String comentario : comentarista.getComentarios()) {
            System.out.println(comentario);
        }
    }
}