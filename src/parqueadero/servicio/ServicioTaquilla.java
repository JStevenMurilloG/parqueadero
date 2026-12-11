package parqueadero.servicio;

import java.time.LocalDateTime;
import java.util.Optional;

import parqueadero.caja.Caja;
import parqueadero.impresion.ImpresoraTiquetes;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.pago.MedioPago;
import parqueadero.pago.Pago;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.roles.OperacionesTaquilla;

/** Reglas de la taquilla: controla los cupos a la entrada y cobra a la salida. */
public class ServicioTaquilla implements OperacionesTaquilla {

    private final RepositorioRegistros repositorio;
    private final Caja caja;
    private final ImpresoraTiquetes impresora;
    private final Notificador notificador;

    public ServicioTaquilla(RepositorioRegistros repositorio, Caja caja, ImpresoraTiquetes impresora,
            Notificador notificador) {
        this.repositorio = repositorio;
        this.caja = caja;
        this.impresora = impresora;
        this.notificador = notificador;
    }

    @Override
    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        int ocupados = repositorio.contarActivosPorTipo(vehiculo.getTipo());
        if (!vehiculo.getTipo().hayCupo(ocupados)) {
            impresora.imprimirSinCupo(vehiculo);
            impresora.terminarOperacion();
            return;
        }

        Registro registro = new Registro(vehiculo, cliente, hora);
        repositorio.guardar(registro);

        impresora.imprimirEntrada(registro);
        impresora.terminarOperacion();
    }

    @Override
    public void registrarSalida(String identificador, LocalDateTime hora, MedioPago medioPago) {
        Optional<Registro> encontrado = repositorio.buscarActivo(identificador);
        if (encontrado.isEmpty()) {
            impresora.imprimirNoEncontrado(identificador);
            impresora.terminarOperacion();
            return;
        }
        Registro registro = encontrado.get();
        Cliente cliente = registro.getCliente();

        long horas = registro.horasCobradas(hora);
        double valor = cliente.calcularValor(registro.getTipo().calcularValor(horas));

        Pago pago = medioPago.cobrar(valor);
        caja.registrar(pago);
        cliente.pagar(pago.getValor());
        registro.registrarSalida(hora, pago);

        impresora.imprimirSalida(registro, horas);
        notificador.notificar(cliente, "Salida registrada",
                "Su vehiculo " + registro.getIdentificador() + " salio a las " + hora.toLocalTime() + ".");
        impresora.terminarOperacion();
    }
}
