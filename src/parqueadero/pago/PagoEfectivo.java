package parqueadero.pago;

public class PagoEfectivo implements MedioPago {

    @Override
    public String getNombre() {
        return "EFECTIVO";
    }

    @Override
    public String getNombreCierre() {
        return "Efectivo";
    }

    @Override
    public Pago cobrar(double valor) {
        return new Pago(this, valor);
    }
}
