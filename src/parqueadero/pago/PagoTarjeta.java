package parqueadero.pago;

public class PagoTarjeta implements MedioPago {

    private final double recargo;

    /** @param recargo fracción que se suma al valor, por ejemplo 0.03 para un 3 % */
    public PagoTarjeta(double recargo) {
        this.recargo = recargo;
    }

    @Override
    public String getNombre() {
        return "TARJETA";
    }

    @Override
    public String getNombreCierre() {
        return "Tarjeta";
    }

    @Override
    public Pago cobrar(double valor) {
        return new Pago(this, valor + (valor * recargo));
    }
}
