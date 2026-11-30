package arena.alteraciones;

public abstract class AlteracionTemporal implements Alteracion {
    private int turnosRestantes;

    public AlteracionTemporal() {
        this.turnosRestantes = 3;
    }

    @Override
    public void avanzarTurno() {
        if (turnosRestantes > 0) {
            turnosRestantes--;
        }
    }

    @Override
    public boolean haTerminado() {
        return turnosRestantes == 0;
    }

}
