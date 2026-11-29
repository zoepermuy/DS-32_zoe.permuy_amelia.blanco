package comportamientos;

import modelo.Combate;
import modelo.Criatura;
import modelo.Entrenador;
import movimientos.Movimiento;
import movimientos.MovimientoAlteracion;
import movimientos.MovimientoDano;

import java.util.Comparator;
import java.util.List;

public class ComportamientoAlterador implements ComportamientoEntrenador {

    @Override
    public void decidirAccion(Combate combate, Entrenador entrenador, Entrenador rival) {
        Criatura activa = entrenador.getCriaturaActiva();
        Criatura objetivo = rival.getCriaturaActiva();

        if (activa.getPvActuales() * 10 < activa.getPvMaximos() && entrenador.tienePociones()) {
            entrenador.usarPocionEnActiva(combate);
            return;
        }

        boolean puedeActuar = activa.getEstadoAlteracion()
                .alIntentarActuar(combate, entrenador, activa, rival);
        if (!puedeActuar || activa.estaDebilitada()) {
            return;
        }

        if (!objetivo.tieneAlteracion()) {
            for (Movimiento m : activa.getMovimientos()) {
                if (m instanceof MovimientoAlteracion && m.puedeUsarse()) {
                    m.ejecutar(combate, entrenador, activa, rival, objetivo);
                    return;
                }
            }
        }

        Movimiento mejorDano = activa.getMovimientos().stream()
                .filter(m -> m instanceof MovimientoDano && m.puedeUsarse())
                .map(m -> (MovimientoDano) m)
                .max(Comparator.comparingInt(m -> m.calcularDano(activa, objetivo)))
                .map(m -> (Movimiento) m)
                .orElseGet(() -> activa.getMovimientos().stream()
                        .filter(Movimiento::puedeUsarse)
                        .findFirst()
                        .orElse(null));

        if (mejorDano != null) {
            mejorDano.ejecutar(combate, entrenador, activa, rival, objetivo);
        }
    }

    @Override
    public Criatura elegirSustituta(Entrenador entrenador, List<Criatura> reservaDisponible) {
        return reservaDisponible.stream()
                .max(Comparator.comparingInt(Criatura::getAtaque))
                .orElse(null);
    }
}