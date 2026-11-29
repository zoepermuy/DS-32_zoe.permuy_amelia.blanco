package alteraciones;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;

public class Dormido implements EstadoAlteracion {

    public static final int DURACION_TURNOS = 3;
    private int turnosRestantes = DURACION_TURNOS;

    @Override
    public String getNombre() {
        return "dormido";
    }

    @Override
    public boolean tieneAlteracion() {
        return true;
    }

    @Override
    public boolean alIntentarActuar(Combate combate, Entrenador entrenador, Criatura criatura, Entrenador rival) {
        if (criatura.estaDebilitada()) {
            return false;
        }
        combate.notificarBloqueoPorAlteracion(criatura, this);
        return false; // Dormida no puede usar movimientos
    }

    @Override
    public void alFinalizarTurnoCriatura(Combate combate, Entrenador entrenador, Criatura criatura) {
        if (criatura.estaDebilitada()) {
            return;
        }
        turnosRestantes--;
        if (turnosRestantes <= 0) {
            criatura.setEstadoAlteracion(new SinAlteracion());
            combate.notificarFinAlteracion(criatura, this);
        }
    }

    @Override
    public void alDebilitarse(Criatura criatura) {
        criatura.setEstadoAlteracion(new Debilitado());
    }
}