package arena.alteraciones;

import arena.modelo.Criatura;

public class Paralizada extends AlteracionTemporal {
    private boolean puedeActuar;

    public Paralizada() {
        super();
        this.puedeActuar = false;
    }

    @Override
    public boolean puedeActuar() {
        return puedeActuar;
    }

    @Override
    public void aplicarEfecto(Criatura criatura) {
        // la parálisis no causa daño
    }

    @Override
    public void avanzarTurno() {
        super.avanzarTurno();
        puedeActuar = !puedeActuar;
    }
}
