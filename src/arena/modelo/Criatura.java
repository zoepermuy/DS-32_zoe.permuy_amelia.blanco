package arena.modelo;

import arena.alteraciones.Alteracion;

public class Criatura {
    private final String nombre;
    private final int pvMaximos;
    private int pvActuales;
    private final int ataque;
    private final int defensa;
    private Alteracion alteracion;
    private final Movimiento movimiento1;
    private final Movimiento movimiento2;

    public Criatura(String nombre, int pvMaximos, int ataque, int defensa, Movimiento movimiento1, Movimiento movimiento2) {
        if (nombre == null || nombre.trim().isEmpty())
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        if (pvMaximos <= 0) throw new IllegalArgumentException("Los PV máximos deben ser positivos");
        if (ataque < 0) throw new IllegalArgumentException("El ataque no puede ser negativo");
        if (defensa <= 0) throw new IllegalArgumentException("La defensa debe ser positiva");
        if (movimiento1 == null || movimiento2 == null)
            throw new IllegalArgumentException("La criatura debe tener dos movimientos");

        this.nombre = nombre;
        this.pvMaximos = pvMaximos;
        this.pvActuales = pvMaximos;
        this.ataque = ataque;
        this.defensa = defensa;
        this.movimiento1 = movimiento1;
        this.movimiento2 = movimiento2;
    }

    public String getNombre() { return nombre; }
    public int getPvMaximos() { return pvMaximos; }
    public int getPvActuales() { return pvActuales; }
    public int getAtaque() { return ataque; }
    public int getDefensa() { return defensa; }
    public Movimiento getMovimiento1() { return movimiento1; }
    public Movimiento getMovimiento2() { return movimiento2; }

    public void recibirDano(int cantidad) {
        if (cantidad < 0) throw new IllegalArgumentException("El daño no puede ser negativo");
        pvActuales = Math.max(0, pvActuales - cantidad);
    }

    public void recuperarVida(int cantidad) {
        if (cantidad < 0) throw new IllegalArgumentException("La curación no puede ser negativa");
        if (!estaDebilitada()) pvActuales = (int) Math.min(pvMaximos, (long) pvActuales + cantidad);
    }

    public boolean estaDebilitada() { return pvActuales == 0; }
    public boolean tieneAlteracion() { return alteracion != null; }
    public Alteracion getAlteracion() { return alteracion; }

    public void aplicarAlteracion(Alteracion alteracion) {
        if (!estaDebilitada() && this.alteracion == null && alteracion != null) {
            this.alteracion = alteracion;
        }
    }

    public void quitarAlteracion() {
        this.alteracion = null;
    }

    public boolean puedeActuar() {
        return !estaDebilitada() && (alteracion == null || alteracion.puedeActuar());
    }

    public void aplicarEfectoAlteracion() {
        if (alteracion != null && !estaDebilitada()) alteracion.aplicarEfecto(this);
    }

    public void finalizarTurnoAlteracion() {
        if (alteracion != null) {
            alteracion.avanzarTurno();
            if (alteracion.haTerminado()) quitarAlteracion();
        }
    }
}
