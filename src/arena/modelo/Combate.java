package arena.modelo;

import arena.comportamientos.ComportamientoEntrenador;
import arena.observadores.ObservadorCombate;

import java.util.ArrayList;
import java.util.List;

public class Combate {
    private final Entrenador e1;
    private final Entrenador e2;
    private Entrenador eActual;
    private Entrenador eGanador;
    private boolean terminado;
    private Criatura ctrTurno;
    private boolean turnoPreparado;

    private final List<ObservadorCombate> observadores;
    private final List<String> registro;
    private int turnos;
    private int danoTotal;
    private int pocionesUtilizadas;
    private int criaturasDebilitadas;

    public Combate(Entrenador e1, Entrenador e2) {
        if (e1 == null || e2 == null || e1 == e2) {
            throw new IllegalArgumentException("Se necesitan dos entrenadores válidos y distintos");
        }
        if (!e1.hayCtrDisponible() || !e2.hayCtrDisponible()) {
            throw new IllegalArgumentException("Ambos entrenadores necesitan criaturas disponibles");
        }

        this.e1 = e1;
        this.e2 = e2;
        this.eActual = e1;
        this.eGanador = null;
        this.terminado = false;
        this.ctrTurno = null;
        this.turnoPreparado = false;
        this.observadores = new ArrayList<>();
        this.registro = new ArrayList<>();
        this.turnos = 0;
        this.danoTotal = 0;
        this.pocionesUtilizadas = 0;
        this.criaturasDebilitadas = 0;

        reiniciarRecursos(e1);
        reiniciarRecursos(e2);
    }

    private void reiniciarRecursos(Entrenador entrenador) {
        entrenador.reiniciarPociones();
        for (Criatura criatura : entrenador.getEquipo()) {
            if (criatura.getMovimiento1() instanceof MovimientoCuracion) {
                ((MovimientoCuracion) criatura.getMovimiento1()).reiniciarUsos();
            }
            if (criatura.getMovimiento2() instanceof MovimientoCuracion) {
                ((MovimientoCuracion) criatura.getMovimiento2()).reiniciarUsos();
            }
        }
    }

    public Entrenador getEActual() { return eActual; }
    public Entrenador geteGanador() { return eGanador; }
    public boolean isTerminado() { return terminado; }
    public int getTurnos() { return turnos; }
    public int getDanoTotal() { return danoTotal; }
    public int getPocionesUtilizadas() { return pocionesUtilizadas; }
    public int getCriaturasDebilitadas() { return criaturasDebilitadas; }
    public List<String> getRegistro() { return new ArrayList<>(registro); } //consultar eventos registrados

    private void registrarEvento(String evento) {
        registro.add(evento);
        System.out.println(evento);
    }

    private void prepararTurno() {
        if (turnoPreparado || terminado) return;

        if (eActual.getCriaturaActiva().estaDebilitada()) {
            cambiarAuto(eActual);
        }
        ctrTurno = eActual.getCriaturaActiva();
        turnoPreparado = true;
    }

    private void cambiarAuto(Entrenador entrenador) {
        Criatura anterior = entrenador.getCriaturaActiva();
        ComportamientoEntrenador comportamiento = entrenador.getComportamiento();
        boolean cambiado = false;
        if (comportamiento != null) {
            int nuevoIndice = comportamiento.elegirSustituto(entrenador);
            if (nuevoIndice != -1) cambiado = entrenador.cambiarCtr(nuevoIndice);
        }
        if (!cambiado) cambiado = entrenador.cambiarAutomaticamente();
        if (cambiado) {
            registrarEvento(entrenador.getNombre() + " sustituye automáticamente a "
                    + anterior.getNombre() + " por " + entrenador.getCriaturaActiva().getNombre() + ".");
        }
    }

    public boolean realizarMovimiento(Movimiento mov) {
        if (terminado || mov == null) return false;
        prepararTurno();

        Criatura activa = eActual.getCriaturaActiva();
        if (mov != activa.getMovimiento1() && mov != activa.getMovimiento2()) return false;

        // dormida/paralizada: la acción se pierde, pero el turno y la duración avanzan
        if (!activa.puedeActuar()) {
            registrarEvento(activa.getNombre() + " no puede actuar este turno.");
            finalizarTurno();
            return false;
        }

        if (mov instanceof MovimientoCuracion && !((MovimientoCuracion) mov).puedeUsarse()) {
            return false;
        }

        Criatura rival = obtenerRival().getCriaturaActiva();
        int pvAntes = rival.getPvActuales();
        mov.ejecutar(activa, rival);
        int dano = pvAntes - rival.getPvActuales();
        if (dano > 0) danoTotal += dano;

        registrarEvento(activa.getNombre() + " utiliza " + mov.getNombre() + (dano > 0 ? " y causa " + dano + " puntos de daño." : "."));
        finalizarTurno();
        return true;
    }

    public Entrenador obtenerRival() {
        if (eActual == e1) return e2;
        else return e1;
    }

    public boolean cambiarCriatura(int ind) {
        if (terminado) return false;
        prepararTurno();

        Criatura anterior = eActual.getCriaturaActiva();
        boolean cambiado = eActual.cambiarCtr(ind);
        if (cambiado) {
            registrarEvento(eActual.getNombre() + " cambia " + anterior.getNombre() + " por " + eActual.getCriaturaActiva().getNombre() + ".");
            finalizarTurno();
        }
        return cambiado;
    }

    public boolean usarPocion() {
        if (terminado) return false;
        prepararTurno();

        boolean utilizada = eActual.usarPoc();
        if (utilizada) {
            pocionesUtilizadas++;
            registrarEvento(eActual.getNombre() + " utiliza una poción sobre " + eActual.getCriaturaActiva().getNombre() + ".");
            finalizarTurno();
        }
        return utilizada;
    }

    private void finalizarTurno() {
        turnos++;

        //alteracion solo avanza si la criatura que empezo sigue activa, si no, se congela su alteracion
        if (ctrTurno != null && ctrTurno == eActual.getCriaturaActiva()) {
            int pvAntes = ctrTurno.getPvActuales();
            ctrTurno.aplicarEfectoAlteracion();
            int dano = pvAntes - ctrTurno.getPvActuales();
            if (dano > 0) {
                danoTotal += dano;
                registrarEvento(ctrTurno.getNombre() + " recibe " + dano + " puntos de daño por su alteración.");
            }
            ctrTurno.finalizarTurnoAlteracion();
        }

        comprobarDebilitamiento(e1);
        comprobarDebilitamiento(e2);
        comprobarFinCombate();

        if (!terminado) eActual = obtenerRival();
        turnoPreparado = false;
        ctrTurno = null;
    }

    private void comprobarDebilitamiento(Entrenador entrenador) {
        Criatura activa = entrenador.getCriaturaActiva();
        if (activa.estaDebilitada()) {
            criaturasDebilitadas++;
            registrarEvento(activa.getNombre() + " se ha debilitado.");
            notificarDebilitamiento(entrenador, activa);
            cambiarAuto(entrenador);
        }
    }

    private void comprobarFinCombate() {
        boolean quedan1 = e1.hayCtrDisponible();
        boolean quedan2 = e2.hayCtrDisponible();

        if (!quedan1 && !quedan2) {
            //si ambos pierden su última criatura en el mismo turno, gana el entrenador cuyo turno acaba de terminar.
            eGanador = eActual;
            terminado = true;
        } else if (!quedan1) {
            eGanador = e2;
            terminado = true;
        } else if (!quedan2) {
            eGanador = e1;
            terminado = true;
        }
        if (terminado) registrarEvento("Fin del combate. Ganador: " + eGanador.getNombre() + ".");
    }

    public void iniciarTurno() {
        prepararTurno();
    }

    public void agregarObservador(ObservadorCombate observador) {
        if (observador != null && !observadores.contains(observador)) observadores.add(observador);
    }

    public void eliminarObservador(ObservadorCombate observador) { //aun que no se use forma parte de la funcionalidad del patron Observer
        observadores.remove(observador);
    }

    private void notificarDebilitamiento(Entrenador entrenador, Criatura criatura) {
        for (ObservadorCombate observador : new ArrayList<>(observadores)) {
            observador.criaturaDebilitada(entrenador, criatura);
        }
    }
}
