package alteraciones;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;

public class Debilitado implements EstadoAlteracion {

    @Override
    public String getNombre() {
        return "debilitado";
    }

    @Override
    public boolean tieneAlteracion() {
        return false; // No es una alteración de estado aplicable como Dormido/Envenenado/Confuso[cite: 3]
    }

    @Override
    public boolean alIntentarActuar(Combate combate, Entrenador entrenador, Criatura criatura, Entrenador rival) {
        return false;
    }

    @Override
    public void alFinalizarTurnoCriatura(Combate combate, Entrenador entrenador, Criatura criatura) {
        // Ya debilitada; no avanza alteraciones ni sufre daño adicional
    }

    @Override
    public void alDebilitarse(Criatura criatura) {
        // Ya está en estado Debilitado
    }
}