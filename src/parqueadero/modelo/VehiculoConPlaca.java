package parqueadero.modelo;

/** Vehículo que se identifica por su placa: carros, motos... */
public class VehiculoConPlaca extends Vehiculo {

    private final String placa;

    public VehiculoConPlaca(TipoVehiculo tipo, String placa) {
        super(tipo);
        this.placa = placa;
    }

    @Override
    public String getIdentificador() {
        return placa;
    }
}
