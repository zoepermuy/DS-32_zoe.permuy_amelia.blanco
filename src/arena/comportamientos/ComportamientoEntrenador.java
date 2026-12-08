package arena.comportamientos;
import arena.modelo.Combate;
import arena.modelo.Entrenador;

public interface ComportamientoEntrenador {
    void ejecutarTurno(Combate combate); //cualquier comportamiento de entrenador debe saber ejecutar un turno
    int elegirSustituto(Entrenador entrenador); //cualquier comportamiento de entrenador debe saber elegir un sustituto
}

