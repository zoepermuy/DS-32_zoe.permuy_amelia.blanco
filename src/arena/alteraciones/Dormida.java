package arena.alteraciones;
import arena.modelo.Criatura;

public class Dormida extends AlteracionTemporal{
    @Override
    public boolean puedeActuar() {
        return false;
    }

    @Override
    public void aplicarEfecto(Criatura criatura){
        //ni produce daño ni modifica PV
    }
}
