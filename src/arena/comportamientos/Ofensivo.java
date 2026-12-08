package arena.comportamientos;

import arena.modelo.*;
import java.util.List;

public class Ofensivo implements ComportamientoEntrenador {
    @Override
    public void ejecutarTurno(Combate combate) {
        combate.iniciarTurno();

        Entrenador actual = combate.getEActual();
        Criatura activa = actual.getCriaturaActiva();
        //usar poción si la criatura tiene menos del 10% de vida y el entrenador tiene pociones restantes
        if (activa.getPvActuales() < activa.getPvMaximos() * 0.10 && actual.getPocRestantes() > 0) {
            combate.usarPocion();
            return;
        }

        Movimiento mejorMov = elegirMejorMovimiento(activa, combate.obtenerRival().getCriaturaActiva());
        if (mejorMov != null) {
            combate.realizarMovimiento(mejorMov);
        }
    }

    @Override
    public int elegirSustituto(Entrenador entrenador) {
        List<Criatura> equipo = entrenador.getEquipo();
        int mejorIndice = -1;
        int mayorAtaque = -1;

        for (int i = 0; i < equipo.size(); i++) {
            Criatura criatura = equipo.get(i);
            if (criatura != entrenador.getCriaturaActiva() && !criatura.estaDebilitada()) {
                int ataqueTotal = criatura.getAtaque();
                if (ataqueTotal > mayorAtaque) {
                    mayorAtaque = ataqueTotal;
                    mejorIndice = i;
                }
            }
        }
        return mejorIndice;
    }

    private Movimiento elegirMejorMovimiento(Criatura propia, Criatura rival) {
        Movimiento mejorMov = null;
        int maxDno = -1;

        Movimiento [] movimientos = {
                propia.getMovimiento1(), propia.getMovimiento2()
        };
        //recorrer los movimientos y calcular el daño esperado
        for (Movimiento movimiento : movimientos) {
            if (movimiento instanceof MovimientoDano) {
                MovimientoDano ataque = (MovimientoDano) movimiento;
                int dano = (propia.getAtaque() * ataque.getPotencia()) / (2 * rival.getDefensa());
                dano = Math.max(1, dano); //para evitar que sea menor que 1

                if (dano > maxDno) {
                    maxDno = dano;
                    mejorMov = movimiento;
                }
            }
        }
        //si no tiene movimientos de daño, elegimos el primero disponible
        if (mejorMov == null) {
            mejorMov = propia.getMovimiento1();
            if (mejorMov instanceof MovimientoCuracion && !((MovimientoCuracion) mejorMov).puedeUsarse()) {
                mejorMov = propia.getMovimiento2();
            }
        }
        return mejorMov;
    }
}
