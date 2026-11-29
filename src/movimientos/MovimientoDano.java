package movimientos;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;

public class MovimientoDano implements Movimiento {

    private final String nombre;
    private final int potencia;

    public MovimientoDano(String nombre, int potencia) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del movimiento no puede estar vacío");
        }
        if (potencia <= 0) {
            throw new IllegalArgumentException("La potencia debe ser positiva");
        }
        this.nombre = nombre;
        this.potencia = potencia;
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    public int getPotencia() {
        return potencia;
    }

    @Override
    public boolean puedeUsarse() {
        return true;
    }

    public int calcularDano(Criatura atacante, Criatura defensor) {
        double raw = (double) (potencia * atacante.getAtaque()) / (2.0 * defensor.getDefensa());
        int calculado = (int) Math.floor(raw);
        return Math.max(1, calculado);
    }

    @Override
    public void ejecutar(Combate combate, Entrenador usuarioEntrenador, Criatura usuario,
                         Entrenador rivalEntrenador, Criatura objetivo) {
        combate.notificarUsoMovimiento(usuario, this);
        int danoCalculado = calcularDano(usuario, objetivo);
        int danoReal = objetivo.recibirDano(danoCalculado);
        combate.notificarDano(objetivo, danoReal);
        if (objetivo.estaDebilitada()) {
            combate.notificarDebilitamiento(objetivo);
        }
    }
}

