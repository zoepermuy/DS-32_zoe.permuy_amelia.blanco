package comportamientos;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;
import movimientos.Movimiento;
import movimientos.MovimientoDano;

import java.util.Comparator;
import java.util.List;

public class ComportamientoOfensivo implements ComportamientoEntrenador {

    @Override
    public void decidirAccion(Combate combate, Entrenador entrenador, Entrenador rival) {
        Criatura activa = entrenador.getCriaturaActiva();
        Criatura objetivo = rival.getCriaturaActiva();

        // 1. Menos del 10% de PV máximos y pociones disponibles
        if (activa.getPvActuales() * 10 < activa.getPvMaximos() && entrenador.tienePociones()) {
            entrenador.usarPocionEnActiva(combate);
            return;
        }

        // Comprobar si la criatura puede actuar según su estado de alteración[cite: 3, 5]
        boolean puedeActuar = activa.getEstadoAlteracion()
                .alIntentarActuar(combate, entrenador, activa, rival);
        if (!puedeActuar || activa.estaDebilitada()) {
            return;
        }

        // 2. Movimiento que más daño hace a la criatura rival (primer movimiento en caso de empate)
        Movimiento mejorMovimiento = elegirMovimientoMasDano(activa, objetivo);
        if (mejorMovimiento != null) {
            mejorMovimiento.ejecutar(combate, entrenador, activa, rival, objetivo);
        }
    }

    @Override
    public Criatura elegirSustituta(Entrenador entrenador, List<Criatura> reservaDisponible) {
        // 3. Criatura no debilitada de la reserva con más ataque
        return reservaDisponible.stream()
                .max(Comparator.comparingInt(Criatura::getAtaque))
                .orElse(null);
    }

    private Movimiento elegirMovimientoMasDano(Criatura atacante, Criatura defensor) {
        Movimiento mejor = null;
        int mayorDano = -1;

        for (Movimiento m : atacante.getMovimientos()) {
            if (m instanceof MovimientoDano danoMov && danoMov.puedeUsarse()) {
                int dano = danoMov.calcularDano(atacante, defensor);
                if (dano > mayorDano) { // '>' estricto conserva el primero en caso de empate
                    mayorDano = dano;
                    mejor = m;
                }
            }
        }

        if (mejor != null) {
            return mejor;
        }
        return atacante.getMovimientos().stream()
                .filter(Movimiento::puedeUsarse)
                .findFirst()
                .orElse(null);
    }
}