package alteraciones;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;

public class Envenenado implements EstadoAlteracion {

    public static final int DURACION_TURNOS = 3;
    private int turnosRestantes = DURACION_TURNOS;

    @Override
    public String getNombre() {
        return "envenenado";
    }

    @Override
    public boolean tieneAlteracion() {
        return true;
    }

    @Override
    public boolean alIntentarActuar(Combate combate, Entrenador entrenador, Criatura criatura, Entrenador rival) {
        return !criatura.estaDebilitada(); // Puede actuar con normalidad en su turno
    }

    @Override
    public void alFinalizarTurnoCriatura(Combate combate, Entrenador entrenador, Criatura criatura) {
        if (criatura.estaDebilitada()) {
            return;
        }
        int danoVeneno = Math.max(1, criatura.getPvMaximos() / 8);
        int danoReal = criatura.recibirDano(danoVeneno);
        combate.notificarDanoPorAlteracion(criatura, this, danoReal);

        if (criatura.estaDebilitada()) {
            combate.notificarDebilitamiento(criatura);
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