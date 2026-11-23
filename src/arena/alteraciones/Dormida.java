package arena.alteraciones;

import arena.modelo.Criatura;

public class Dormida extends AlteracionTemporal{ //PONER INFORME QUE NO TENEMOS QUE USAR NI AVANZAR TURNO NI HA TERMINADO YA QUE ES HEREDADA DE ALTERACIONTEMPORAL
    @Override
    public boolean puedeActuar() {
        return false;
    }

    @Override
    public void aplicarEfecto(Criatura criatura){
        //ni produce daño ni modifica PV
    }
}
