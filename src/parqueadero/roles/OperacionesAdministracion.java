package parqueadero.roles;

/** Lo que necesita quien administra el parqueadero. */
public interface OperacionesAdministracion {

    void cerrarCaja();

    void generarReporteMensual();

    void enviarCorreoPromocional(String mensaje);
}
