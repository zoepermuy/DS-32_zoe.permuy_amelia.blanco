package arena.observadores;

import arena.modelo.Criatura;
import arena.modelo.Entrenador;

public class Comentarista implements ObservadorCombate {
    @Override
    public void criaturaDebilitada(Entrenador entrenador, Criatura criatura) {
        System.out.println("¡" + criatura.getNombre() + " (" + entrenador.getNombre() + ") se ha debilitado!");
    }
}
