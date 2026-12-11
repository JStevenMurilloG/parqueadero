package parqueadero.modelo;

public class Vehiculo {

    protected String placa;
    protected TipoVehiculo tipo;

    public Vehiculo(TipoVehiculo tipo, String placa) {
        this.placa = placa;
        this.tipo = tipo;
    }

    public String getPlaca() {
        return placa;
    }

    public TipoVehiculo getTipo() {
        return tipo;
    }
}
