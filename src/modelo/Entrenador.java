package modelo;

import comportamientos.ComportamientoEntrenador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Entrenador {

    public static final int POCIONES_INICIALES = 3;
    public static final int CURACION_POCION = 30;
    public static final int MAX_CRIATURAS = 3;

    private final String nombre;
    private final List<Criatura> equipo;
    private int pocionesRestantes;
    private ComportamientoEntrenador comportamiento;
    private Criatura criaturaActiva;

    public Entrenador(String nombre, List<Criatura> equipo, ComportamientoEntrenador comportamiento) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del entrenador no puede estar vacío");
        }
        if (equipo == null || equipo.isEmpty() || equipo.size() > MAX_CRIATURAS) {
            throw new IllegalArgumentException("El equipo debe tener entre 1 y 3 criaturas");
        }
        for (Criatura c : equipo) {
            if (c == null) {
                throw new IllegalArgumentException("El equipo no puede contener criaturas nulas");
            }
        }
        if (comportamiento == null) {
            throw new IllegalArgumentException("El entrenador debe tener un comportamiento asignado");
        }

        this.nombre = nombre;
        this.equipo = new ArrayList<>(equipo);
        this.pocionesRestantes = POCIONES_INICIALES;
        this.comportamiento = comportamiento;
        this.criaturaActiva = this.equipo.get(0);
    }

    public String getNombre() {
        return nombre;
    }

    public List<Criatura> getEquipo() {
        return Collections.unmodifiableList(equipo);
    }

    public int getPocionesRestantes() {
        return pocionesRestantes;
    }

    public boolean tienePociones() {
        return pocionesRestantes > 0;
    }

    public void consumirPocion() {
        if (pocionesRestantes <= 0) {
            throw new IllegalStateException("No quedan pociones disponibles");
        }
        pocionesRestantes--;
    }

    public ComportamientoEntrenador getComportamiento() {
        return comportamiento;
    }

    public void setComportamiento(ComportamientoEntrenador comportamiento) {
        if (comportamiento != null) {
            this.comportamiento = comportamiento;
        }
    }

    public Criatura getCriaturaActiva() {
        return criaturaActiva;
    }

    public void prepararInicioCombate() {
        this.criaturaActiva = equipo.get(0);
    }

    public List<Criatura> getReservaNoDebilitada() {
        List<Criatura> reserva = new ArrayList<>();
        for (Criatura c : equipo) {
            if (c != criaturaActiva && !c.estaDebilitada()) {
                reserva.add(c);
            }
        }
        return reserva;
    }

    public boolean tieneCriaturasDisponibles() {
        for (Criatura c : equipo) {
            if (!c.estaDebilitada()) {
                return true;
            }
        }
        return false;
    }

    public Criatura elegirSustituta() {
        List<Criatura> reserva = getReservaNoDebilitada();
        if (reserva.isEmpty()) {
            return null;
        }
        return comportamiento.elegirSustituta(this, reserva);
    }

    public void enviarCriatura(Criatura nuevaCriatura) {
        if (nuevaCriatura == null || nuevaCriatura.estaDebilitada()) {
            throw new IllegalArgumentException("La criatura enviada debe existir y no estar debilitada");
        }
        this.criaturaActiva = nuevaCriatura;
    }

    public void cambiarCriatura(Combate combate, Criatura nuevaCriatura) {
        if (nuevaCriatura == null || nuevaCriatura == criaturaActiva || nuevaCriatura.estaDebilitada()) {
            throw new IllegalArgumentException("Cambio de criatura no válido");
        }
        Criatura saliente = this.criaturaActiva;
        this.criaturaActiva = nuevaCriatura;
        combate.notificarCambioCriatura(this, saliente, nuevaCriatura);
    }

    public void usarPocionEnActiva(Combate combate) {
        if (!tienePociones() || criaturaActiva == null || criaturaActiva.estaDebilitada()) {
            throw new IllegalStateException("No se puede usar una poción en este momento");
        }
        consumirPocion();
        int recuperados = criaturaActiva.curar(CURACION_POCION);
        combate.notificarUsoPocion(this, criaturaActiva, recuperados, pocionesRestantes);
    }

    public void ejecutarTurno(Combate combate, Entrenador rival) {
        if (criaturaActiva == null || criaturaActiva.estaDebilitada()) {
            return;
        }
        comportamiento.decidirAccion(combate, this, rival);
    }
}