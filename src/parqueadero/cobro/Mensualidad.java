package parqueadero.cobro;

/** El cliente ya pagó el mes: cada salida cuesta cero. */
public class Mensualidad implements PlanCobro {

    @Override
    public double calcularValor(double valorTarifa) {
        return 0;
    }

    @Override
    public String describirValor(double valorCobrado) {
        return "Mensualidad";
    }
}
