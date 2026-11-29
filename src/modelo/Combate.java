package modelo;

import alteraciones.EstadoAlteracion;
import eventos.ObservadorCombate;
import movimientos.Movimiento;

import java.util.ArrayList;
import java.util.List;

public class Combate {

    private final Entrenador entrenador1;
    private final Entrenador entrenador2;
    private final List<ObservadorCombate> observadores = new ArrayList<>();

    private int numeroTurno = 0;
    private boolean terminado = false;
    private Entrenador ganador = null;

    public Combate(Entrenador entrenador1, Entrenador entrenador2) {
        if (entrenador1 == null || entrenador2 == null) {
            throw new IllegalArgumentException("El combate requiere dos entrenadores");
        }
        this.entrenador1 = entrenador1;
        this.entrenador2 = entrenador2;
    }

    public void agregarObservador(ObservadorCombate observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public int getNumeroTurno() {
        return numeroTurno;
    }

    public boolean isTerminado() {
        return terminado;
    }

    public Entrenador getGanador() {
        return ganador;
    }

    public void iniciar() {
        if (terminado) {
            return;
        }
        entrenador1.prepararInicioCombate();
        entrenador2.prepararInicioCombate();
        notificarEnvioInicial(entrenador1);
        notificarEnvioInicial(entrenador2);
        comprobarFinCombate(null);
    }

    public void ejecutarSiguienteTurno() {
        if (terminado) {
            return;
        }

        numeroTurno++;
        Entrenador turnoActual = (numeroTurno % 2 == 1) ? entrenador1 : entrenador2;
        Entrenador rival = (turnoActual == entrenador1) ? entrenador2 : entrenador1;

        notificarInicioTurno(numeroTurno, turnoActual);

        turnoActual.ejecutarTurno(this, rival);

        Criatura activaActual = turnoActual.getCriaturaActiva();
        if (activaActual != null && !activaActual.estaDebilitada()) {
            activaActual.getEstadoAlteracion().alFinalizarTurnoCriatura(this, turnoActual, activaActual);
        }

        sustituirSiDebilitada(turnoActual);
        sustituirSiDebilitada(rival);

        comprobarFinCombate(turnoActual);
    }

    public void simularCombateCompleto() {
        iniciar();
        while (!terminado) {
            ejecutarSiguienteTurno();
        }
    }

    private void sustituirSiDebilitada(Entrenador entrenador) {
        Criatura activa = entrenador.getCriaturaActiva();
        if (activa != null && activa.estaDebilitada()) {
            Criatura sustituta = entrenador.elegirSustituta();
            if (sustituta != null) {
                entrenador.enviarCriatura(sustituta);
                notificarEnvioCriatura(entrenador, sustituta);
            }
        }
    }

    private void comprobarFinCombate(Entrenador entrenadorConTurno) {
        boolean sinCriaturas1 = !entrenador1.tieneCriaturasDisponibles();
        boolean sinCriaturas2 = !entrenador2.tieneCriaturasDisponibles();

        if (sinCriaturas1 && sinCriaturas2) {
            this.ganador = (entrenadorConTurno != null) ? entrenadorConTurno : entrenador1;
            this.terminado = true;
            notificarFinCombate(this.ganador, this.numeroTurno);
        } else if (sinCriaturas1) {
            this.ganador = entrenador2;
            this.terminado = true;
            notificarFinCombate(this.ganador, this.numeroTurno);
        } else if (sinCriaturas2) {
            this.ganador = entrenador1;
            this.terminado = true;
            notificarFinCombate(this.ganador, this.numeroTurno);
        }
    }

    public void notificarEnvioInicial(Entrenador entrenador) {
        Criatura activa = entrenador.getCriaturaActiva();
        if (activa != null) {
            for (ObservadorCombate obs : observadores) {
                obs.alEnviarCriaturaInicial(entrenador, activa);
            }
        }
    }

    public void notificarInicioTurno(int turno, Entrenador entrenador) {
        for (ObservadorCombate obs : observadores) {
            obs.alIniciarTurno(turno, entrenador);
        }
    }

    public void notificarEnvioCriatura(Entrenador entrenador, Criatura nuevaCriatura) {
        for (ObservadorCombate obs : observadores) {
            obs.alEnviarCriatura(entrenador, nuevaCriatura);
        }
    }

    public void notificarCambioCriatura(Entrenador entrenador, Criatura saliente, Criatura entrante) {
        for (ObservadorCombate obs : observadores) {
            obs.alCambiarCriatura(entrenador, saliente, entrante);
        }
    }

    public void notificarUsoPocion(Entrenador entrenador, Criatura criatura, int pvRecuperados, int pocionesRestantes) {
        for (ObservadorCombate obs : observadores) {
            obs.alUsarPocion(entrenador, criatura, pvRecuperados, pocionesRestantes);
        }
    }

    public void notificarUsoMovimiento(Criatura usuario, Movimiento movimiento) {
        for (ObservadorCombate obs : observadores) {
            obs.alUsarMovimiento(usuario, movimiento);
        }
    }

    public void notificarDano(Criatura objetivo, int dano) {
        for (ObservadorCombate obs : observadores) {
            obs.alRecibirDano(objetivo, dano);
        }
    }

    public void notificarCuracion(Criatura objetivo, int pvRecuperados) {
        for (ObservadorCombate obs : observadores) {
            obs.alRecuperarPv(objetivo, pvRecuperados);
        }
    }

    public void notificarNuevaAlteracion(Criatura objetivo, String nombreAlteracion) {
        for (ObservadorCombate obs : observadores) {
            obs.alAplicarAlteracion(objetivo, nombreAlteracion);
        }
    }

    public void notificarAlteracionSinEfecto(Criatura objetivo) {
        for (ObservadorCombate obs : observadores) {
            obs.alAlteracionSinEfecto(objetivo);
        }
    }

    public void notificarBloqueoPorAlteracion(Criatura criatura, EstadoAlteracion estado) {
        for (ObservadorCombate obs : observadores) {
            obs.alBloquearPorAlteracion(criatura, estado);
        }
    }

    public void notificarDanoPorAlteracion(Criatura criatura, EstadoAlteracion estado, int dano) {
        for (ObservadorCombate obs : observadores) {
            obs.alSufrirDanoPorAlteracion(criatura, estado, dano);
        }
    }

    public void notificarFinAlteracion(Criatura criatura, EstadoAlteracion estado) {
        for (ObservadorCombate obs : observadores) {
            obs.alFinalizarAlteracion(criatura, estado);
        }
    }

    public void notificarDebilitamiento(Criatura criatura) {
        for (ObservadorCombate obs : observadores) {
            obs.alDebilitarseCriatura(criatura);
        }
    }

    private void notificarFinCombate(Entrenador ganador, int turnos) {
        for (ObservadorCombate obs : observadores) {
            obs.alTerminarCombate(ganador, turnos);
        }
    }
}