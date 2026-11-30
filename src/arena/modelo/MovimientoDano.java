package arena.modelo;

public class MovimientoDano extends Movimiento {
    private int potencia;

    public MovimientoDano(String nombre, int potencia) {
        super(nombre); //llamamos al constructor de la clase padre
        this.potencia = potencia;
    }

    @Override
    public void ejecutar(Criatura user, Criatura objetivo) {
        int dano = (user.getAtaque() * potencia) / (2 * objetivo.getDefensa());

        dano = Math.max(1, dano); //para evitar que sea menor que 1

        objetivo.recibirDano(dano);
    }
}
