import arena.PresentadorCombate;
import arena.alteraciones.Confusa;
import arena.alteraciones.Dormida;
import arena.alteraciones.Envenenada;
import arena.comportamientos.Defensivo;
import arena.comportamientos.Alterador;
import arena.comportamientos.Ofensivo;
import arena.modelo.*;
import arena.observadores.Comentarista;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        // CRIATURAS
        Criatura Flameling = new Criatura("Flameling", 80, 55, 40,
                new MovimientoDano("Brasa", 40),
                new MovimientoAlteracion("Niebla Toxica", Envenenada::new));

        Criatura Blazetail = new Criatura("Blazetail", 90, 50, 45,
                new MovimientoDano("Chorro de Fuego", 50),
                new MovimientoAlteracion("Destello Aturdidor", Confusa::new));

        Criatura Aquabub = new Criatura("Aquabub", 95, 45, 50,
                new MovimientoDano("Chorro de Agua", 40),
                new MovimientoAlteracion("Nana", Dormida::new));

        Criatura Tidefin = new Criatura("Tidefin", 85, 55, 40,
                new MovimientoDano("Torrente", 50),
                new MovimientoCuracion("Manantial", 25));

        Criatura Leafbit = new Criatura("Leafbit", 85, 45, 50,
                new MovimientoDano("Hoja Cortante", 40),
                new MovimientoCuracion("Rocio Curativo", 25));

        Criatura Thornox = new Criatura("Thornox", 100, 50, 55,
                new MovimientoDano("Latigo de Zarza", 45),
                new MovimientoAlteracion("Espora Venenosa", Envenenada::new));

        // ENTRENADORES
        Entrenador entrenador1 = new Entrenador("Jugador", Arrays.asList(Flameling, Blazetail, Aquabub));
        Entrenador entrenador2 = new Entrenador("Rival", Arrays.asList(Tidefin, Leafbit, Thornox));

        // ESTRATEGIAS
        entrenador1.setComportamiento(new Ofensivo());

        if (args.length > 0 && args[0].equalsIgnoreCase("alterador")) {
            entrenador2.setComportamiento(new Alterador());
        } else {
            entrenador2.setComportamiento(new Defensivo());
        }

        Combate combate = new Combate(entrenador1, entrenador2);
        combate.agregarObservador(new Comentarista());

        // COMBATE
        System.out.println("===== COMIENZA EL COMBATE =====");
        System.out.println("Jugador envía a " + entrenador1.getCriaturaActiva().getNombre() + ".");
        System.out.println("Rival envía a " + entrenador2.getCriaturaActiva().getNombre() + ".");

        while (!combate.isTerminado()) {
            String jugador;
            if (combate.getEActual() == entrenador1) {
                jugador = "Jugador";
            } else {
                jugador = "Rival";
            }
            System.out.println("\n------ TURNO " + (combate.getTurnos() + 1) + " (" + jugador + ") ------");
            combate.getEActual().getComportamiento().ejecutarTurno(combate);

            Criatura aJugador = entrenador1.getCriaturaActiva();
            Criatura aRival = entrenador2.getCriaturaActiva();

            System.out.println(aJugador.getNombre() + " [" + aJugador.getPvActuales() + "/" + aJugador.getPvMaximos() + " PV]");
            System.out.println(aRival.getNombre() + " [" + aRival.getPvActuales() + "/" + aRival.getPvMaximos() + " PV]");
        }

        // RESULTADOS FINALES
        PresentadorCombate presentador = new PresentadorCombate();
        presentador.mostrarResultados(combate);
    }
}
