package parqueadero.cobro;

import parqueadero.impresion.FormatoMoneda;

public class DescuentoEstudiante implements PlanCobro {

    private final double descuento;

    /** @param descuento fracción que se descuenta, por ejemplo 0.10 para un 10 % */
    public DescuentoEstudiante(double descuento) {
        this.descuento = descuento;
    }

    @Override
    public double calcularValor(double valorTarifa) {
        return valorTarifa - (valorTarifa * descuento);
    }

    @Override
    public String describirValor(double valorCobrado) {
        return FormatoMoneda.formatear(valorCobrado);
    }
}
