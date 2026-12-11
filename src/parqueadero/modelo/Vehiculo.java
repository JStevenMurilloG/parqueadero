package parqueadero.modelo;

/**
 * Todo vehículo tiene un tipo y un identificador con el que se busca a la salida.
 * Cada subclase decide de dónde sale su identificador (placa, ficha...).
 */
public abstract class Vehiculo {

    private final TipoVehiculo tipo;

    protected Vehiculo(TipoVehiculo tipo) {
        this.tipo = tipo;
    }

    public abstract String getIdentificador();

    public TipoVehiculo getTipo() {
        return tipo;
    }
}
