package arena;

import arena.modelo.Combate;

public class PresentadorCombate {
    public void mostrarResultados(Combate combate) {
        System.out.println("\n===== ESTADÍSTICAS FINALES =====");
        System.out.println("Turnos: " + combate.getTurnos());
        System.out.println("Daño total: " + combate.getDanoTotal());
        System.out.println("Pociones utilizadas: " + combate.getPocionesUtilizadas());
        System.out.println("Criaturas debilitadas: " + combate.getCriaturasDebilitadas());
        if (combate.geteGanador() != null)
            System.out.println("Ganador: " + combate.geteGanador().getNombre());
    }
}
