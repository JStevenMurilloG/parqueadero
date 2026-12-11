package parqueadero.roles;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.MedioPago;

public class Taquillero implements OperacionesTaquilla {

    private final String nombre;
    private final OperacionesTaquilla operaciones;

    public Taquillero(String nombre, OperacionesTaquilla operaciones) {
        this.nombre = nombre;
        this.operaciones = operaciones;
    }

    @Override
    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        operaciones.registrarEntrada(vehiculo, cliente, hora);
    }

    @Override
    public void registrarSalida(String identificador, LocalDateTime hora, MedioPago medioPago) {
        operaciones.registrarSalida(identificador, hora, medioPago);
    }

    public String getNombre() {
        return nombre;
    }
}
