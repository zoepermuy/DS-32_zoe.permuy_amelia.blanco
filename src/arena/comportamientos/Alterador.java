package arena.comportamientos;

import arena.modelo.*;
import java.util.List;

public class Alterador implements ComportamientoEntrenador {
    @Override
    public void ejecutarTurno(Combate combate) {
        combate.iniciarTurno();
        Entrenador propio = combate.getEActual();
        Criatura activa = propio.getCriaturaActiva();
        Criatura rival = combate.obtenerRival().getCriaturaActiva();
        //aplicar una alteración si el rival no tiene ninguna
        if (!rival.tieneAlteracion()) {
            Movimiento[] movimientos = {
                    activa.getMovimiento1(),
                    activa.getMovimiento2()
            };

            for (Movimiento movimiento : movimientos) {
                if (movimiento instanceof MovimientoAlteracion) {
                    combate.realizarMovimiento(movimiento);
                    return;
                }
            }
        }
        //si no, usar movimiento que causa mas daño
        Movimiento mejor = elegirMejorAtaque(activa, rival);

        if (mejor != null) {
            combate.realizarMovimiento(mejor);
        }
    }

    @Override
    public int elegirSustituto(Entrenador entrenador) {
        List<Criatura> equipo = entrenador.getEquipo();
        int mejorIndice = -1;
        int mayorVida = -1;

        for (int i = 0; i < equipo.size(); i++) {
            Criatura criatura = equipo.get(i);
            if (criatura != entrenador.getCriaturaActiva() && !criatura.estaDebilitada()) {
                if (criatura.getPvActuales() > mayorVida) {
                    mayorVida = criatura.getPvActuales();
                    mejorIndice = i;
                }
            }
        }
        return mejorIndice;
    }

    private Movimiento elegirMejorAtaque(Criatura propia, Criatura rival) {
        Movimiento mejor = null;
        int mayorDano = -1;

        Movimiento[] movimientos = {
                propia.getMovimiento1(),
                propia.getMovimiento2()
        };

        for (Movimiento movimiento : movimientos) {
            if (movimiento instanceof MovimientoDano) {
                MovimientoDano ataque = (MovimientoDano) movimiento;
                int dano = (propia.getAtaque() * ataque.getPotencia()) / (2 * rival.getDefensa());
                dano = Math.max(1, dano);

                if (dano > mayorDano) {
                    mayorDano = dano;
                    mejor = movimiento;
                }
            }
        }
        return mejor;
    }
}
