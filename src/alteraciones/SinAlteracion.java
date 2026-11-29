package alteraciones;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;

public class SinAlteracion implements EstadoAlteracion {

    @Override
    public String getNombre() {
        return "sin alteración";
    }

    @Override
    public boolean tieneAlteracion() {
        return false;
    }

    @Override
    public boolean alIntentarActuar(Combate combate, Entrenador entrenador, Criatura criatura, Entrenador rival) {
        return !criatura.estaDebilitada();
    }

    @Override
    public void alFinalizarTurnoCriatura(Combate combate, Entrenador entrenador, Criatura criatura) {
        // Nada que avanzar
    }

    @Override
    public void alDebilitarse(Criatura criatura) {
        criatura.setEstadoAlteracion(new Debilitado());
    }
}