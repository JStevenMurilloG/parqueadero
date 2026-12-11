package parqueadero.cobro;

/** Cómo se le cobra a un cliente lo que marca la tarifa del vehículo. */
public interface PlanCobro {

    double calcularValor(double valorTarifa);

    /** Texto que se muestra en la línea Valor del tiquete de salida. */
    String describirValor(double valorCobrado);
}
