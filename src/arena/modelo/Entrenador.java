package arena.modelo;

import arena.comportamientos.ComportamientoEntrenador;
import java.util.ArrayList;
import java.util.List;

public class Entrenador {
    private final String nombre;
    private final List<Criatura> equipo;
    private int indiceActivo;
    private int pocRestantes;
    private ComportamientoEntrenador comportamiento;

    public Entrenador(String nombre, List<Criatura> equipo) {
        if (nombre == null || nombre.trim().isEmpty())
            throw new IllegalArgumentException("El nombre del entrenador no puede estar vacío");
        if (equipo == null || equipo.isEmpty() || equipo.size() > 3) {
            throw new IllegalArgumentException();
        }

        for (Criatura criatura : equipo) {
            if (criatura == null) {
                throw new IllegalArgumentException();
            }
        }

        this.nombre = nombre;
        this.equipo = new ArrayList<>(equipo);
        this.indiceActivo = 0;
        this.pocRestantes = 3;
    }

    public String getNombre() { return nombre; }
    public List<Criatura> getEquipo() { return new ArrayList<>(equipo); }
    public Criatura getCriaturaActiva() { return equipo.get(indiceActivo); }
    public int getPocRestantes() { return pocRestantes; }
    public ComportamientoEntrenador getComportamiento() { return comportamiento; }

    public boolean hayCtrDisponible() {
        for (Criatura criatura : equipo)
            if (!criatura.estaDebilitada())
                return true;
        return false;
    }

    public boolean cambiarCtr(int nuevoInd) {
        if (nuevoInd < 0 || nuevoInd >= equipo.size() || nuevoInd == indiceActivo) return false;
        if (equipo.get(nuevoInd).estaDebilitada()) return false;
        indiceActivo = nuevoInd;
        return true;
    }

    public boolean cambiarAutomaticamente() {
        for (int i = 0; i < equipo.size(); i++) {
            if (i != indiceActivo && !equipo.get(i).estaDebilitada()) {
                indiceActivo = i;
                return true;
            }
        }
        return false;
    }

    public boolean usarPoc() {
        if (pocRestantes <= 0 || getCriaturaActiva().estaDebilitada()) return false;
        getCriaturaActiva().recuperarVida(30);
        pocRestantes--;
        return true;
    }

    public void reiniciarPociones() {
        pocRestantes = 3;
    }

    public void setComportamiento(ComportamientoEntrenador comportamiento) {
        if (comportamiento == null)
            throw new IllegalArgumentException("El comportamiento no puede ser nulo");
        this.comportamiento = comportamiento;
    }
}
