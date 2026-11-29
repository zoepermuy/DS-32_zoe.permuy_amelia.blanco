package eventos;

import alteraciones.EstadoAlteracion;
import modelo.Criatura;
import modelo.Entrenador;
import movimientos.Movimiento;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LoggerCombate implements ObservadorCombate {

    private final List<String> lineas = new ArrayList<>();
    private boolean omitirSiguienteCuracion = false;

    public List<String> getLineas() {
        return Collections.unmodifiableList(lineas);
    }

    public String getRegistroCompleto() {
        return String.join(System.lineSeparator(), lineas);
    }

    private String formatoPv(Criatura c) {
        return "[" + c.getPvActuales() + "/" + c.getPvMaximos() + " PV]";
    }

    @Override
    public void alEnviarCriaturaInicial(Entrenador entrenador, Criatura criatura) {
        lineas.add(entrenador.getNombre() + " envía a " + criatura.getNombre() + ".");
    }

    @Override
    public void alIniciarTurno(int turno, Entrenador entrenador) {
        lineas.add("Turno " + turno + " (" + entrenador.getNombre() + ")");
    }

    @Override
    public void alEnviarCriatura(Entrenador entrenador, Criatura criatura) {
        lineas.add(entrenador.getNombre() + " envía a " + criatura.getNombre() + ".");
    }

    @Override
    public void alCambiarCriatura(Entrenador entrenador, Criatura saliente, Criatura entrante) {
        lineas.add(entrenador.getNombre() + " retira a " + saliente.getNombre()
                + " y envía a " + entrante.getNombre() + ".");
    }

    @Override
    public void alUsarPocion(Entrenador entrenador, Criatura criatura, int pvRecuperados, int pocionesRestantes) {
        lineas.add(entrenador.getNombre() + " usa una poción en " + criatura.getNombre()
                + " (quedan " + pocionesRestantes + ").");
        lineas.add(criatura.getNombre() + " recupera " + pvRecuperados + " PV. " + formatoPv(criatura));
        omitirSiguienteCuracion = true;
    }

    @Override
    public void alUsarMovimiento(Criatura usuario, Movimiento movimiento) {
        lineas.add(usuario.getNombre() + " usa " + movimiento.getNombre() + ".");
    }

    @Override
    public void alRecibirDano(Criatura objetivo, int dano) {
        lineas.add(objetivo.getNombre() + " recibe " + dano + " puntos de daño. " + formatoPv(objetivo));
    }

    @Override
    public void alRecuperarPv(Criatura objetivo, int pvRecuperados) {
        if (omitirSiguienteCuracion) {
            omitirSiguienteCuracion = false;
            return;
        }
        lineas.add(objetivo.getNombre() + " recupera " + pvRecuperados + " PV. " + formatoPv(objetivo));
    }

    @Override
    public void alAplicarAlteracion(Criatura objetivo, String nombreAlteracion) {
        lineas.add(objetivo.getNombre() + " ahora está " + nombreAlteracion + ".");
    }

    @Override
    public void alAlteracionSinEfecto(Criatura objetivo) {
        lineas.add("No tiene efecto: " + objetivo.getNombre()
                + " ya está " + objetivo.getEstadoAlteracion().getNombre() + ".");
    }

    @Override
    public void alBloquearPorAlteracion(Criatura criatura, EstadoAlteracion estado) {
        lineas.add(criatura.getNombre() + " está " + estado.getNombre() + " y no puede actuar.");
    }

    @Override
    public void alSufrirDanoPorAlteracion(Criatura criatura, EstadoAlteracion estado, int dano) {
        lineas.add(criatura.getNombre() + " está " + estado.getNombre()
                + " y sufre " + dano + " puntos de daño. " + formatoPv(criatura));
    }

    @Override
    public void alFinalizarAlteracion(Criatura criatura, EstadoAlteracion estado) {
        lineas.add(criatura.getNombre() + " ya no está " + estado.getNombre() + ".");
    }

    @Override
    public void alDebilitarseCriatura(Criatura criatura) {
        lineas.add("¡" + criatura.getNombre() + " se ha debilitado!");
    }

    @Override
    public void alTerminarCombate(Entrenador ganador, int turnos) {
        lineas.add("¡" + ganador.getNombre() + " gana el combate en " + turnos + " turnos!");
    }
}