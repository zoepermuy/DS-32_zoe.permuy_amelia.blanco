package modelo;

import alteraciones.EstadoAlteracion;
import alteraciones.SinAlteracion;
import movimientos.Movimiento;

import java.util.List;

public class Criatura {

    private final String nombre;
    private final int pvMaximos;
    private int pvActuales;
    private final int ataque;
    private final int defensa;
    private final Movimiento movimiento1;
    private final Movimiento movimiento2;
    private EstadoAlteracion estadoAlteracion;

    public Criatura(String nombre, int pvMaximos, int ataque, int defensa,
                    Movimiento movimiento1, Movimiento movimiento2) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la criatura no puede estar vacío");
        }
        if (pvMaximos <= 0 || ataque <= 0 || defensa <= 0) {
            throw new IllegalArgumentException("PV máximos, ataque y defensa deben ser positivos");
        }
        if (movimiento1 == null || movimiento2 == null) {
            throw new IllegalArgumentException("Cada criatura debe tener dos movimientos");
        }

        this.nombre = nombre;
        this.pvMaximos = pvMaximos;
        this.pvActuales = pvMaximos; // Empieza el combate con la vida al máximo
        this.ataque = ataque;
        this.defensa = defensa;
        this.movimiento1 = movimiento1;
        this.movimiento2 = movimiento2;
        this.estadoAlteracion = new SinAlteracion(); // Empieza sin alteraciones
    }

    public String getNombre() {
        return nombre;
    }

    public int getPvMaximos() {
        return pvMaximos;
    }

    public int getPvActuales() {
        return pvActuales;
    }

    public int getAtaque() {
        return ataque;
    }

    public int getDefensa() {
        return defensa;
    }

    public Movimiento getMovimiento1() {
        return movimiento1;
    }

    public Movimiento getMovimiento2() {
        return movimiento2;
    }

    public List<Movimiento> getMovimientos() {
        return List.of(movimiento1, movimiento2);
    }

    public EstadoAlteracion getEstadoAlteracion() {
        return estadoAlteracion;
    }

    public void setEstadoAlteracion(EstadoAlteracion estadoAlteracion) {
        if (estadoAlteracion != null) {
            this.estadoAlteracion = estadoAlteracion;
        }
    }

    public boolean estaDebilitada() {
        return pvActuales <= 0; // Si llega a 0 PV queda debilitada
    }

    public boolean tieneAlteracion() {
        return estadoAlteracion.tieneAlteracion();
    }

    // Ajusta los PV garantizando 0 <= pvActuales <= pvMaximos
    private void establecerPv(int nuevosPv) {
        if (nuevosPv < 0) {
            this.pvActuales = 0;
        } else if (nuevosPv > pvMaximos) {
            this.pvActuales = pvMaximos;
        } else {
            this.pvActuales = nuevosPv;
        }
    }

    // Devuelve el daño real aplicado (>= 0)
    public int recibirDano(int cantidad) {
        if (cantidad <= 0 || estaDebilitada()) {
            return 0;
        }
        int pvAnteriores = pvActuales;
        establecerPv(pvActuales - cantidad);
        if (estaDebilitada()) {
            estadoAlteracion.alDebilitarse(this);
        }
        return pvAnteriores - pvActuales;
    }

    // Devuelve los PV reales recuperados (>= 0). No cura si está debilitada[cite: 3]
    public int curar(int cantidad) {
        if (cantidad <= 0 || estaDebilitada()) {
            return 0;
        }
        int pvAnteriores = pvActuales;
        establecerPv(pvActuales + cantidad);
        return pvActuales - pvAnteriores;
    }
}