package arena.alteraciones;

import arena.modelo.Criatura;

public interface Alteracion {
    boolean puedeActuar();
    void aplicarEfecto(Criatura criatura);
    void avanzarTurno();
    boolean haTerminado();
}
