package eventos;

import alteraciones.EstadoAlteracion;
import modelo.Criatura;
import modelo.Entrenador;
import movimientos.Movimiento;

public class EstadisticasCombate implements ObservadorCombate {

    private int turnosJugados = 0;
    private int danoTotal = 0;
    private int pocionesUsadas = 0;
    private int criaturasDebilitadas = 0;

    public int getTurnosJugados() {
        return turnosJugados;
    }

    public int getDanoTotal() {
        return danoTotal;
    }

    public int getPocionesUsadas() {
        return pocionesUsadas;
    }

    public int getCriaturasDebilitadas() {
        return criaturasDebilitadas;
    }

    public String resumenEstadisticas() {
        return "ESTADÍSTICAS" + System.lineSeparator()
                + "Turnos: " + turnosJugados + System.lineSeparator()
                + "Daño total: " + danoTotal + System.lineSeparator()
                + "Pociones usadas: " + pocionesUsadas + System.lineSeparator()
                + "Criaturas debilitadas: " + criaturasDebilitadas;
    }

    @Override
    public void alEnviarCriaturaInicial(Entrenador entrenador, Criatura criatura) {
    }

    @Override
    public void alIniciarTurno(int turno, Entrenador entrenador) {
        this.turnosJugados = turno;
    }

    @Override
    public void alEnviarCriatura(Entrenador entrenador, Criatura criatura) {
    }

    @Override
    public void alCambiarCriatura(Entrenador entrenador, Criatura saliente, Criatura entrante) {
    }

    @Override
    public void alUsarPocion(Entrenador entrenador, Criatura criatura, int pvRecuperados, int pocionesRestantes) {
        this.pocionesUsadas++;
    }

    @Override
    public void alUsarMovimiento(Criatura usuario, Movimiento movimiento) {
    }

    @Override
    public void alRecibirDano(Criatura objetivo, int dano) {
        this.danoTotal += dano;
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
        this.danoTotal += dano;
    }

    @Override
    public void alFinalizarAlteracion(Criatura criatura, EstadoAlteracion estado) {
    }

    @Override
    public void alDebilitarseCriatura(Criatura criatura) {
        this.criaturasDebilitadas++;
    }

    @Override
    public void alTerminarCombate(Entrenador ganador, int turnos) {
        this.turnosJugados = turnos;
    }
}