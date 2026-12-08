package arena.comportamientos;

import arena.modelo.*;
import java.util.List;

public class Defensivo implements ComportamientoEntrenador {

    @Override
    public void ejecutarTurno(Combate combate) {
        combate.iniciarTurno();
        Entrenador propio = combate.getEActual();
        Criatura activa = propio.getCriaturaActiva();
        Criatura rival = combate.obtenerRival().getCriaturaActiva();

        //si tiene menos del 30% de vida usa una poción
        if (activa.getPvActuales() < activa.getPvMaximos() * 0.30 && propio.getPocRestantes() > 0) {
            combate.usarPocion();
            return;
        }

        //si está alterada, intenta cambiar a una criatura de reserva que no esté alterada ni debilitada
        if (activa.tieneAlteracion()) {
            int mejorReserva = elegirReserva(propio);
            if (mejorReserva != -1) {
                combate.cambiarCriatura(mejorReserva);
                return;
            }
        }

        //si tiene menos del 50% de vida, intenta curarse
        if (activa.getPvActuales() < activa.getPvMaximos() * 0.50) {
            Movimiento[] movimientos = {
                    activa.getMovimiento1(),
                    activa.getMovimiento2()
            };

            for (Movimiento movimiento : movimientos) {
                if (movimiento instanceof MovimientoCuracion) {
                    MovimientoCuracion curacion = (MovimientoCuracion) movimiento;

                    if (curacion.puedeUsarse()) {
                        combate.realizarMovimiento(movimiento);
                        return;
                    }
                }
            }
        }

        //si el rival no está alterado, intenta alterarlo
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

        //si no se cumple nada anterior, elige el ataque que produzca más daño
        Movimiento mejorMovimiento = elegirMejorAtaque(activa, rival);
        if (mejorMovimiento != null) {
            combate.realizarMovimiento(mejorMovimiento);
        }
    }

    @Override
    public int elegirSustituto(Entrenador entrenador) {
        List<Criatura> equipo = entrenador.getEquipo();
        int mejorIndice = -1;
        int maxPv = -1;

        for (int i = 0; i < equipo.size(); i++) {
            Criatura criatura = equipo.get(i);
            if (criatura != entrenador.getCriaturaActiva() && !criatura.estaDebilitada()) {
                if (criatura.getPvActuales() > maxPv) {
                    maxPv = criatura.getPvActuales();
                    mejorIndice = i;
                }
            }
        }
        return mejorIndice;
    }

    private int elegirReserva(Entrenador entrenador) {
        List<Criatura> equipo = entrenador.getEquipo();

        int mejorIndice = -1;
        int mayorVida = -1;

        for (int i = 0; i < equipo.size(); i++) {
            Criatura criatura = equipo.get(i);
            if (criatura != entrenador.getCriaturaActiva() && !criatura.estaDebilitada() && !criatura.tieneAlteracion()) {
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

        //si no hay movimientos de daño, elegimos uno disponible
        if (mejor == null) {
            mejor = propia.getMovimiento1();
            if (mejor instanceof MovimientoCuracion && !((MovimientoCuracion) mejor).puedeUsarse()) {
                mejor = propia.getMovimiento2();
            }
        }
        return mejor;
    }
}
