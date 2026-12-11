package parqueadero.impresion;

import java.util.Map;

import parqueadero.modelo.TipoVehiculo;
import parqueadero.pago.MedioPago;

public class ImpresoraReportesConsola implements ImpresoraReportes {

    private static final String LINEA = "==============================";

    @Override
    public void imprimirCierreCaja(Map<MedioPago, Double> totalesPorMedio, double total) {
        System.out.println("======= CIERRE DE CAJA =======");
        for (Map.Entry<MedioPago, Double> fila : totalesPorMedio.entrySet()) {
            System.out.println(String.format("%-9s %s", fila.getKey().getNombreCierre() + ":",
                    FormatoMoneda.formatear(fila.getValue())));
        }
        System.out.println("Total:    " + FormatoMoneda.formatear(total));
        System.out.println(LINEA);
    }

    @Override
    public void imprimirReporteMensual(Map<TipoVehiculo, Integer> vehiculosPorTipo, double ingresos) {
        System.out.println("====== REPORTE MENSUAL =======");
        for (Map.Entry<TipoVehiculo, Integer> fila : vehiculosPorTipo.entrySet()) {
            System.out.println(String.format("%-11s %d", fila.getKey().getNombrePlural() + ":", fila.getValue()));
        }
        System.out.println("Ingresos:   " + FormatoMoneda.formatear(ingresos));
        System.out.println(LINEA);
    }

    @Override
    public void terminarOperacion() {
        System.out.println();
    }
}
