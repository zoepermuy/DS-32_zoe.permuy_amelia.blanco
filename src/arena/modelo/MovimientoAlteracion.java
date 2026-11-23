
package arena.modelo;

import arena.alteraciones.Alteracion;

public class MovimientoAlteracion extends Movimiento {

    private Alteracion alteracion; //POLIMORFISMO -> guardamos cualquier objetoq ue implemente Alteracion

    public MovimientoAlteracion(String nombre, Alteracion alteracion) {
        super(nombre);
        this.alteracion = alteracion;
    }

    @Override
    public void ejecutar(Criatura user, Criatura objetivo) {
        if (!objetivo.estaDebilitada() && !objetivo.tieneAlteracion()) {objetivo.aplicarAlteracion(alteracion);
        }
    }
}
