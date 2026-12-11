package parqueadero.pago;

/**
 * Pago por una billetera digital (Nequi, Daviplata...): sin recargo y con una
 * referencia NOMBRE-consecutivo que empieza en el número indicado.
 */
public class PagoBilleteraDigital implements MedioPago {

    private final String nombre;
    private final String nombreCierre;
    private int siguienteConsecutivo;

    public PagoBilleteraDigital(String nombre, String nombreCierre, int primerConsecutivo) {
        this.nombre = nombre;
        this.nombreCierre = nombreCierre;
        this.siguienteConsecutivo = primerConsecutivo;
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public String getNombreCierre() {
        return nombreCierre;
    }

    @Override
    public Pago cobrar(double valor) {
        String referencia = nombre + "-" + siguienteConsecutivo;
        siguienteConsecutivo++;
        return new Pago(this, valor, referencia);
    }
}
