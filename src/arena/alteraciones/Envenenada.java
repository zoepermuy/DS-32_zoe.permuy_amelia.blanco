package arena.alteraciones;

import arena.modelo.Criatura;

public class Envenenada extends AlteracionTemporal {
    @Override
    public boolean puedeActuar() {
        return true; //aun que este envenenada puede utilizar movimientos, solo que pierde vida en cada turno
    }

    @Override
    public void aplicarEfecto(Criatura criatura) {
        int dano = Math.max(1, criatura.getPvMaximos() / 8);
        criatura.recibirDano(dano);
    }
}
