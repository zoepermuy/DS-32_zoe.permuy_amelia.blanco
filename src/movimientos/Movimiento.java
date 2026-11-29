package movimientos;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;

public interface Movimiento {

    String getNombre();

    boolean puedeUsarse();

    void ejecutar(Combate combate, Entrenador usuarioEntrenador, Criatura usuario,
                  Entrenador rivalEntrenador, Criatura objetivo);
}