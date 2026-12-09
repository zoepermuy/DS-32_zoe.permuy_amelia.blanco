package arena.modelo;

public class MovimientoCuracion extends Movimiento {
    private final int cantidadCuracion;
    private int usosRestantes;

    public MovimientoCuracion(String nombre, int cantidadCuracion) {
        super(nombre);
        if (cantidadCuracion <= 0)
            throw new IllegalArgumentException("La curación debe ser positiva");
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

    public boolean puedeUsarse() { return usosRestantes > 0; }
    public void reiniciarUsos() { usosRestantes = 2; }
    public int getUsosRestantes() {
        return usosRestantes;
    }
}

