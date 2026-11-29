package comportamientos;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;

import java.util.List;

public interface ComportamientoEntrenador {

    void decidirAccion(Combate combate, Entrenador entrenador, Entrenador rival);

    Criatura elegirSustituta(Entrenador entrenador, List<Criatura> reservaDisponible);
}