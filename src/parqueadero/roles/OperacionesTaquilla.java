package parqueadero.roles;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.MedioPago;

/** Lo que necesita quien atiende la taquilla. */
public interface OperacionesTaquilla {

    void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora);

    void registrarSalida(String identificador, LocalDateTime hora, MedioPago medioPago);
}
