package arena.modelo;

public abstract class Movimiento {
    private String nombre;

    public Movimiento(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public abstract void ejecutar(Criatura user, Criatura objectivo); //abstracto ya que cada tipo de movimiento lo utiliza de una forma diferente
}
