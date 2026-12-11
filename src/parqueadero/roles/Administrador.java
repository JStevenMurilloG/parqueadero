package parqueadero.roles;

import parqueadero.servicio.ServicioAdministracion;

public class Administrador implements OperacionesAdministracion {

    private final String nombre;
    private final ServicioAdministracion servicio;

    public Administrador(String nombre, ServicioAdministracion servicio) {
        this.nombre = nombre;
        this.servicio = servicio;
    }

    @Override
    public void cerrarCaja() {
        servicio.cerrarCaja();
    }

    @Override
    public void generarReporteMensual() {
        servicio.generarReporteMensual();
    }

    @Override
    public void enviarCorreoPromocional(String mensaje) {
        servicio.enviarCorreoPromocional(mensaje);
    }

    public String getNombre() {
        return nombre;
    }
}
