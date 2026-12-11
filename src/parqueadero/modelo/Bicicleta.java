package parqueadero.modelo;

/** Las bicicletas no tienen placa: se identifican por el código de la ficha que se les entrega. */
public class Bicicleta extends Vehiculo {

    private final String codigoFicha;

    public Bicicleta(TipoVehiculo tipo, String codigoFicha) {
        super(tipo);
        this.codigoFicha = codigoFicha;
    }

    @Override
    public String getIdentificador() {
        return codigoFicha;
    }
}
