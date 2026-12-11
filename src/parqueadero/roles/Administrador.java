package parqueadero.roles;

public class Administrador implements OperacionesAdministracion {

    private final String nombre;
    private final OperacionesAdministracion operaciones;

    public Administrador(String nombre, OperacionesAdministracion operaciones) {
        this.nombre = nombre;
        this.operaciones = operaciones;
    }

    @Override
    public void cerrarCaja() {
        operaciones.cerrarCaja();
    }

    @Override
    public void generarReporteMensual() {
        operaciones.generarReporteMensual();
    }

    @Override
    public void enviarCorreoPromocional(String mensaje) {
        operaciones.enviarCorreoPromocional(mensaje);
    }

    public String getNombre() {
        return nombre;
    }
}
