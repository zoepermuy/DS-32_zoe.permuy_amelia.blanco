package arena.modelo;

import arena.alteraciones.Alteracion;

public class Criatura {
    //atributos privados por encapsulacion -> evitar que las otras clases puedan modificarlos
    private String nombre;
    private int pvMaximos;
    private int pvActuales;
    private int ataque;
    private int defensa;
    private Alteracion alteracion;

    private Movimiento movimiento1;
    private Movimiento movimiento2;

    public Criatura(String nombre, int pvMaximos, int ataque, int defensa, Movimiento movimiento1, Movimiento movimiento2) {

        this.nombre = nombre;
        this.pvMaximos = pvMaximos;
        this.pvActuales = pvMaximos; //Todas las criaturas comienzan con la vida al máximo
        this.ataque = ataque;
        this.defensa = defensa;
        this.movimiento1 = movimiento1;
        this.movimiento2 = movimiento2;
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


    public void recibirDano(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("El daño no puede ser negativo");
        }

        pvActuales = Math.max(0, pvActuales - cantidad); //para evitar que los PV sean negativos
    }

    public void recuperarVida(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La curación no puede ser negativa");
        }

        if (!estaDebilitada()) { //comprobamos que no esta debilitada
            pvActuales = Math.min(pvMaximos, pvActuales + cantidad); //nunca puede superar su PV maximo
        }
    }

    public boolean estaDebilitada() {
        return pvActuales == 0;
    }

    public boolean tieneAlteracion() {
        return alteracion != null;
    }

    public Alteracion getAlteracion() {
        return alteracion;
    }

    public void aplicarAlteracion(Alteracion alteracion) { //nos indica que tipo de alteracion tiene la criatura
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
        if (alteracion != null && !estaDebilitada()) {
            alteracion.aplicarEfecto(this);
        }
    }

    public void finalizarTurnoAlteracion() {
        if (alteracion != null) {
            alteracion.avanzarTurno();

            if (alteracion.haTerminado()) {
                quitarAlteracion();
            }
        }
    }

}
