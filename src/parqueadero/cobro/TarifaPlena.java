package parqueadero.cobro;

import parqueadero.impresion.FormatoMoneda;

public class TarifaPlena implements PlanCobro {

    @Override
    public double calcularValor(double valorTarifa) {
        return valorTarifa;
    }

    @Override
    public String describirValor(double valorCobrado) {
        return FormatoMoneda.formatear(valorCobrado);
    }
}
