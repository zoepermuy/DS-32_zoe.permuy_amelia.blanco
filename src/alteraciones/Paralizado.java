package alteraciones;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;

public class Paralizado implements EstadoAlteracion {

    public static final int DURACION_TURNOS = 3;
    private int turnosRestantes = DURACION_TURNOS;
    private boolean puedeMoverseEsteTurno = false; // Empieza por no poder en el primero[cite: 5]

    @Override
    public String getNombre() {
        return "paralizado";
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
        boolean puedeActuar = puedeMoverseEsteTurno;
        // Alterna para la siguiente ocasión en que intente actuar[cite: 5]
        puedeMoverseEsteTurno = !puedeMoverseEsteTurno;

        if (!puedeActuar) {
            combate.notificarBloqueoPorAlteracion(criatura, this);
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