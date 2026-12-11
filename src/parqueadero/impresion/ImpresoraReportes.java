package parqueadero.impresion;

import java.util.Map;

import parqueadero.modelo.TipoVehiculo;

public class ImpresoraReportes {

    private static final String LINEA = "==============================";

    public void imprimirCierreCaja(double efectivo, double tarjeta, double nequi, double total) {
        System.out.println("======= CIERRE DE CAJA =======");
        System.out.println("Efectivo: " + FormatoMoneda.formatear(efectivo));
        System.out.println("Tarjeta:  " + FormatoMoneda.formatear(tarjeta));
        System.out.println("Nequi:    " + FormatoMoneda.formatear(nequi));
        System.out.println("Total:    " + FormatoMoneda.formatear(total));
        System.out.println(LINEA);
    }

    public void imprimirReporteMensual(Map<TipoVehiculo, Integer> vehiculosPorTipo, double ingresos) {
        System.out.println("====== REPORTE MENSUAL =======");
        for (Map.Entry<TipoVehiculo, Integer> fila : vehiculosPorTipo.entrySet()) {
            System.out.println(String.format("%-11s %d", fila.getKey().getNombrePlural() + ":", fila.getValue()));
        }
        System.out.println("Ingresos:   " + FormatoMoneda.formatear(ingresos));
        System.out.println(LINEA);
    }

    public void terminarOperacion() {
        System.out.println();
    }
}
