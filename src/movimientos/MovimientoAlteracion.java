package movimientos;

import alteraciones.EstadoAlteracion;
import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;

import java.util.function.Supplier;

public class MovimientoAlteracion implements Movimiento {

    private final String nombre;
    private final String nombreAlteracion;
    private final Supplier<EstadoAlteracion> creadorEstado;

    public MovimientoAlteracion(String nombre, String nombreAlteracion,
                                Supplier<EstadoAlteracion> creadorEstado) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del movimiento no puede estar vacío");
        }
        if (nombreAlteracion == null || nombreAlteracion.isBlank()) {
            throw new IllegalArgumentException("El nombre de la alteración no puede estar vacío");
        }
        if (creadorEstado == null) {
            throw new IllegalArgumentException("Debe indicarse cómo crear el estado de alteración");
        }
        this.nombre = nombre;
        this.nombreAlteracion = nombreAlteracion;
        this.creadorEstado = creadorEstado;
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    public String getNombreAlteracion() {
        return nombreAlteracion;
    }

    @Override
    public boolean puedeUsarse() {
        return true;
    }

    @Override
    public void ejecutar(Combate combate, Entrenador usuarioEntrenador, Criatura usuario,
                         Entrenador rivalEntrenador, Criatura objetivo) {
        combate.notificarUsoMovimiento(usuario, this);

        if (objetivo.estaDebilitada()) {
            return;
        }

        if (objetivo.tieneAlteracion()) {
            combate.notificarAlteracionSinEfecto(objetivo);
            return;
        }

        EstadoAlteracion nuevoEstado = creadorEstado.get();
        objetivo.setEstadoAlteracion(nuevoEstado);
        combate.notificarNuevaAlteracion(objetivo, nombreAlteracion);
    }
}