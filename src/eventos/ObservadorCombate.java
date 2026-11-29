package eventos;

import alteraciones.EstadoAlteracion;
import modelo.Criatura;
import modelo.Entrenador;
import movimientos.Movimiento;

public interface ObservadorCombate {

    void alEnviarCriaturaInicial(Entrenador entrenador, Criatura criatura);

    void alIniciarTurno(int turno, Entrenador entrenador);

    void alEnviarCriatura(Entrenador entrenador, Criatura criatura);

    void alCambiarCriatura(Entrenador entrenador, Criatura saliente, Criatura entrante);

    void alUsarPocion(Entrenador entrenador, Criatura criatura, int pvRecuperados, int pocionesRestantes);

    void alUsarMovimiento(Criatura usuario, Movimiento movimiento);

    void alRecibirDano(Criatura objetivo, int dano);

    void alRecuperarPv(Criatura objetivo, int pvRecuperados);

    void alAplicarAlteracion(Criatura objetivo, String nombreAlteracion);

    void alAlteracionSinEfecto(Criatura objetivo);

    void alBloquearPorAlteracion(Criatura criatura, EstadoAlteracion estado);

    void alSufrirDanoPorAlteracion(Criatura criatura, EstadoAlteracion estado, int dano);

    void alFinalizarAlteracion(Criatura criatura, EstadoAlteracion estado);

    void alDebilitarseCriatura(Criatura criatura);

    void alTerminarCombate(Entrenador ganador, int turnos);
}