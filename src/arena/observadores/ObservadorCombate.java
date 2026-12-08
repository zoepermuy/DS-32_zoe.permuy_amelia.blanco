package arena.observadores;

import arena.modelo.Criatura;
import arena.modelo.Entrenador;

public interface ObservadorCombate {
    void criaturaDebilitada(Entrenador entrenador, Criatura criatura);
}
