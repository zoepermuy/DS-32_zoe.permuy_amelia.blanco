package arena.modelo;

public abstract class Movimiento {
    private final String nombre;

    public Movimiento(String nombre) {
        if (nombre == null || nombre.trim().isEmpty())
            throw new IllegalArgumentException("El nombre del movimiento no puede estar vacío");
        this.nombre = nombre;
    }

    public String getNombre() { return nombre; }
    public abstract void ejecutar(Criatura user, Criatura objetivo);
}
