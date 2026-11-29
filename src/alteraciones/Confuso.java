package alteraciones;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;

public class Confuso implements EstadoAlteracion {

    public static final int DURACION_TURNOS = 3;
    private int turnosRestantes = DURACION_TURNOS;

    @Override
    public String getNombre() {
        return "confuso";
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
        int danoConfusion = Math.max(1, criatura.getPvMaximos() / 8);
        int danoReal = criatura.recibirDano(danoConfusion);
        combate.notificarDanoPorAlteracion(criatura, this, danoReal);

        if (criatura.estaDebilitada()) {
            combate.notificarDebilitamiento(criatura);
            return false;
        }
        return true;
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