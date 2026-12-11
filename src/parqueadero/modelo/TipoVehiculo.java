package parqueadero.modelo;

/**
 * Lo que distingue a un tipo de vehículo para el parqueadero: su tarifa, sus cupos
 * y cómo se nombra en el reporte. Un tipo nuevo es un objeto nuevo, no un if nuevo.
 */
public class TipoVehiculo {

    private final String nombre;
    private final String nombrePlural;
    private final double tarifaPorHora;
    private final int cupos;

    public TipoVehiculo(String nombre, String nombrePlural, double tarifaPorHora, int cupos) {
        this.nombre = nombre;
        this.nombrePlural = nombrePlural;
        this.tarifaPorHora = tarifaPorHora;
        this.cupos = cupos;
    }

    public double calcularValor(long horas) {
        return horas * tarifaPorHora;
    }

    public boolean hayCupo(int ocupados) {
        return ocupados < cupos;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNombrePlural() {
        return nombrePlural;
    }
}
