package parqueadero.impresion;

import java.util.Map;

import parqueadero.modelo.TipoVehiculo;
import parqueadero.pago.MedioPago;

/** Lo que la administración necesita presentar. */
public interface ImpresoraReportes {

    void imprimirCierreCaja(Map<MedioPago, Double> totalesPorMedio, double total);

    void imprimirReporteMensual(Map<TipoVehiculo, Integer> vehiculosPorTipo, double ingresos);

    /** Marca el final de una operación de administración. */
    void terminarOperacion();
}
