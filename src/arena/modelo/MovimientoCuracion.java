
package arena.modelo;

public class MovimientoCuracion extends Movimiento {

    private int cantidadCuracion; //cuantos PV recupera
    private int usosRestantes;

    public MovimientoCuracion(String nombre, int cantidadCuracion) {
        super(nombre);
        this.cantidadCuracion = cantidadCuracion;
        this.usosRestantes = 2;
    }

    @Override
    public void ejecutar(Criatura user, Criatura objetivo) {
        if (usosRestantes > 0 && !user.estaDebilitada()) {
            user.recuperarVida(cantidadCuracion);
            usosRestantes--;
        }
    }

    public int getUsosRestantes() {
        return usosRestantes;
    }

    public boolean puedeUsarse() {
        return usosRestantes > 0;
    }
}

