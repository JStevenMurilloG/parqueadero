package parqueadero.impresion;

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

    public void imprimirReporteMensual(int carros, int motos, int bicicletas, double ingresos) {
        System.out.println("====== REPORTE MENSUAL =======");
        System.out.println("Carros:     " + carros);
        System.out.println("Motos:      " + motos);
        System.out.println("Bicicletas: " + bicicletas);
        System.out.println("Ingresos:   " + FormatoMoneda.formatear(ingresos));
        System.out.println(LINEA);
    }

    public void terminarOperacion() {
        System.out.println();
    }
}
