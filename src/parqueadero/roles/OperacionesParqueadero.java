package parqueadero.roles;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.MedioPago;

public interface OperacionesParqueadero {

    void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora);

    void registrarSalida(String identificador, LocalDateTime hora, MedioPago medioPago);

    void cerrarCaja();

    void generarReporteMensual();

    void enviarCorreoPromocional(String mensaje);
}
