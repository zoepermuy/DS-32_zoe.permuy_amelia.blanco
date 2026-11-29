package alteraciones;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;

public interface EstadoAlteracion {

    String getNombre();

    boolean tieneAlteracion();

    boolean alIntentarActuar(Combate combate, Entrenador entrenador, Criatura criatura, Entrenador rival);

    void alFinalizarTurnoCriatura(Combate combate, Entrenador entrenador, Criatura criatura);

    void alDebilitarse(Criatura criatura);
}