package arena.modelo;

public class MovimientoDano extends Movimiento {
    private final int potencia;

    public MovimientoDano(String nombre, int potencia) {
        super(nombre);
        if (potencia <= 0)
            throw new IllegalArgumentException("La potencia debe ser positiva");
        this.potencia = potencia;
    }

    @Override
    public void ejecutar(Criatura user, Criatura objetivo) {
        int dano = (int) (((long) user.getAtaque() * potencia) / (2L * objetivo.getDefensa()));
        objetivo.recibirDano(Math.max(1, dano));
    }

    public int getPotencia() { return potencia; }
}
