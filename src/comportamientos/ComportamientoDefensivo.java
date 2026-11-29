package comportamientos;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;
import movimientos.Movimiento;
import movimientos.MovimientoAlteracion;
import movimientos.MovimientoCuracion;
import movimientos.MovimientoDano;

import java.util.Comparator;
import java.util.List;

public class ComportamientoDefensivo implements ComportamientoEntrenador {

    @Override
    public void decidirAccion(Combate combate, Entrenador entrenador, Entrenador rival) {
        Criatura activa = entrenador.getCriaturaActiva();
        Criatura objetivo = rival.getCriaturaActiva();

        // 1. Menos del 30% de PV máximos y pociones disponibles[cite: 4]
        if (activa.getPvActuales() * 100 < activa.getPvMaximos() * 30 && entrenador.tienePociones()) {
            entrenador.usarPocionEnActiva(combate);
            return;
        }

        // 2. Si sufre alteración y en la reserva hay criatura no debilitada sin alteración, cambiar a la de más PV[cite: 4]
        if (activa.tieneAlteracion()) {
            Criatura candidataCambio = entrenador.getReservaNoDebilitada().stream()
                    .filter(c -> !c.tieneAlteracion())
                    .max(Comparator.comparingInt(Criatura::getPvActuales))
                    .orElse(null);
            if (candidataCambio != null) {
                entrenador.cambiarCriatura(combate, candidataCambio);
                return;
            }
        }

        // Comprobar si la criatura puede actuar según su estado de alteración[cite: 3, 5]
        boolean puedeActuar = activa.getEstadoAlteracion()
                .alIntentarActuar(combate, entrenador, activa, rival);
        if (!puedeActuar || activa.estaDebilitada()) {
            return;
        }

        // 3. Menos del 50% de PV máximos y movimiento de curación utilizable[cite: 4]
        if (activa.getPvActuales() * 2 < activa.getPvMaximos()) {
            Movimiento curacion = buscarPrimerMovimiento(activa, MovimientoCuracion.class);
            if (curacion != null) {
                curacion.ejecutar(combate, entrenador, activa, rival, objetivo);
                return;
            }
        }

        // 4. Rival sin alteración y movimiento de alteración disponible[cite: 4]
        if (!objetivo.tieneAlteracion()) {
            Movimiento alteracion = buscarPrimerMovimiento(activa, MovimientoAlteracion.class);
            if (alteracion != null) {
                alteracion.ejecutar(combate, entrenador, activa, rival, objetivo);
                return;
            }
        }

        // 5. Movimiento que más daño hace al rival[cite: 4]
        Movimiento dano = elegirMovimientoMasDano(activa, objetivo);
        if (dano != null) {
            dano.ejecutar(combate, entrenador, activa, rival, objetivo);
        }
    }

    @Override
    public Criatura elegirSustituta(Entrenador entrenador, List<Criatura> reservaDisponible) {
        // 6. Criatura no debilitada de la reserva con más PV[cite: 4]
        return reservaDisponible.stream()
                .max(Comparator.comparingInt(Criatura::getPvActuales))
                .orElse(null);
    }

    private <T extends Movimiento> Movimiento buscarPrimerMovimiento(Criatura criatura, Class<T> tipo) {
        for (Movimiento m : criatura.getMovimientos()) {
            if (tipo.isInstance(m) && m.puedeUsarse()) {
                return m;
            }
        }
        return null;
    }

    private Movimiento elegirMovimientoMasDano(Criatura atacante, Criatura defensor) {
        Movimiento mejor = null;
        int mayorDano = -1;

        for (Movimiento m : atacante.getMovimientos()) {
            if (m instanceof MovimientoDano danoMov && danoMov.puedeUsarse()) {
                int dano = danoMov.calcularDano(atacante, defensor);
                if (dano > mayorDano) {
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