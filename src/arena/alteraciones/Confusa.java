package arena.alteraciones;

import arena.modelo.Criatura;

public class Confusa extends AlteracionTemporal {

    @Override
    public boolean puedeActuar() {
        return true;
    }

    @Override
    public void aplicarEfecto(Criatura criatura) {
        int dano = Math.max(1, criatura.getPvMaximos() / 8); //operacion igual que envenenada, pero en este caso, ella se hace daño a si misma
        criatura.recibirDano(dano);
    }
}
