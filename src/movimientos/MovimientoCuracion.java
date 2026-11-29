package movimientos;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;

public class MovimientoCuracion implements Movimiento {

    public static final int MAX_USOS_POR_COMBATE = 2;

    private final String nombre;
    private final int cantidadCuracion;
    private int usosRealizados = 0;

    public MovimientoCuracion(String nombre, int cantidadCuracion) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del movimiento no puede estar vacío");
        }
        if (cantidadCuracion <= 0) {
            throw new IllegalArgumentException("La cantidad de curación debe ser positiva");
        }
        this.nombre = nombre;
        this.cantidadCuracion = cantidadCuracion;
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    public int getCantidadCuracion() {
        return cantidadCuracion;
    }

    public int getUsosRealizados() {
        return usosRealizados;
    }

    public int getUsosRestantes() {
        return Math.max(0, MAX_USOS_POR_COMBATE - usosRealizados);
    }

    @Override
    public boolean puedeUsarse() {
        return usosRealizados < MAX_USOS_POR_COMBATE;
    }

    @Override
    public void ejecutar(Combate combate, Entrenador usuarioEntrenador, Criatura usuario,
                         Entrenador rivalEntrenador, Criatura objetivo) {
        combate.notificarUsoMovimiento(usuario, this);

        if (!puedeUsarse() || usuario.estaDebilitada()) {
            return;
        }

        usosRealizados++;
        int pvRecuperados = usuario.curar(cantidadCuracion);
        combate.notificarCuracion(usuario, pvRecuperados);
    }
}