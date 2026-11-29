// AMPLIACION

package eventos;

import alteraciones.EstadoAlteracion;
import modelo.Criatura;
import modelo.Entrenador;
import movimientos.Movimiento;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ComentaristaCombate implements ObservadorCombate {

    private final List<String> comentarios = new ArrayList<>();

    public List<String> getComentarios() {
        return Collections.unmodifiableList(comentarios);
    }

    @Override
    public void alDebilitarseCriatura(Criatura criatura) {
        comentarios.add("[Comentarista] ¡Qué golpe! " + criatura.getNombre() + " ha caído fuera de combate.");
    }

    @Override
    public void alTerminarCombate(Entrenador ganador, int turnos) {
        comentarios.add("[Comentarista] ¡Se acabó! " + ganador.getNombre()
                + " se lleva la victoria tras " + turnos + " turnos.");
    }

    @Override
    public void alEnviarCriaturaInicial(Entrenador entrenador, Criatura criatura) {
    }

    @Override
    public void alIniciarTurno(int turno, Entrenador entrenador) {
    }

    @Override
    public void alEnviarCriatura(Entrenador entrenador, Criatura criatura) {
    }

    @Override
    public void alCambiarCriatura(Entrenador entrenador, Criatura saliente, Criatura entrante) {
    }

    @Override
    public void alUsarPocion(Entrenador entrenador, Criatura criatura, int pvRecuperados, int pocionesRestantes) {
    }

    @Override
    public void alUsarMovimiento(Criatura usuario, Movimiento movimiento) {
    }

    @Override
    public void alRecibirDano(Criatura objetivo, int dano) {
    }

    @Override
    public void alRecuperarPv(Criatura objetivo, int pvRecuperados) {
    }

    @Override
    public void alAplicarAlteracion(Criatura objetivo, String nombreAlteracion) {
    }

    @Override
    public void alAlteracionSinEfecto(Criatura objetivo) {
    }

    @Override
    public void alBloquearPorAlteracion(Criatura criatura, EstadoAlteracion estado) {
    }

    @Override
    public void alSufrirDanoPorAlteracion(Criatura criatura, EstadoAlteracion estado, int dano) {
    }

    @Override
    public void alFinalizarAlteracion(Criatura criatura, EstadoAlteracion estado) {
    }
}