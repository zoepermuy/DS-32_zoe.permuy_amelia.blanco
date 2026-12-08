package arena.modelo;

import arena.alteraciones.Alteracion;
import java.util.function.Supplier;

public class MovimientoAlteracion extends Movimiento {
    private final Supplier<Alteracion> fabricaAlteracion;

    public MovimientoAlteracion(String nombre, Supplier<Alteracion> fabricaAlteracion) {
        super(nombre);
        if (fabricaAlteracion == null)
            throw new IllegalArgumentException("La fábrica no puede ser null");
        this.fabricaAlteracion = fabricaAlteracion;
    }

    @Override
    public void ejecutar(Criatura user, Criatura objetivo) {
        if (!objetivo.estaDebilitada() && !objetivo.tieneAlteracion()) {
            Alteracion nueva = fabricaAlteracion.get();
            if (nueva == null)
                throw new IllegalStateException("La fábrica ha devuelto una alteración null");
            objetivo.aplicarAlteracion(nueva);
        }
    }
}


