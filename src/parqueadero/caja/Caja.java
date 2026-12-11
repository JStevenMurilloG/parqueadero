package parqueadero.caja;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import parqueadero.pago.MedioPago;
import parqueadero.pago.Pago;

/** Acumula lo recaudado por cada medio de pago, en el orden en que se aceptan. */
public class Caja {

    private final Map<MedioPago, Double> totales = new LinkedHashMap<>();

    public Caja(List<MedioPago> mediosAceptados) {
        for (MedioPago medio : mediosAceptados) {
            totales.put(medio, 0.0);
        }
    }

    public void registrar(Pago pago) {
        totales.merge(pago.getMedio(), pago.getValor(), Double::sum);
    }

    public Map<MedioPago, Double> getTotalesPorMedio() {
        return Collections.unmodifiableMap(totales);
    }

    public double getTotal() {
        double total = 0;
        for (double valor : totales.values()) {
            total = total + valor;
        }
        return total;
    }

    public void reiniciar() {
        totales.replaceAll((medio, valor) -> 0.0);
    }
}
