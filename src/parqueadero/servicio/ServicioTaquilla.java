package parqueadero.servicio;

import java.time.LocalDateTime;

import parqueadero.caja.Caja;
import parqueadero.impresion.ImpresoraTiquetes;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.pago.MedioPago;
import parqueadero.pago.Pago;
import parqueadero.repositorio.RepositorioMemoria;

public class ServicioTaquilla {

    private final RepositorioMemoria repositorio;
    private final Caja caja;
    private final ImpresoraTiquetes impresora;
    private final NotificadorCorreo notificador;

    public ServicioTaquilla(RepositorioMemoria repositorio, Caja caja, ImpresoraTiquetes impresora,
            NotificadorCorreo notificador) {
        this.repositorio = repositorio;
        this.caja = caja;
        this.impresora = impresora;
        this.notificador = notificador;
    }

    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        if (!vehiculo.getTipo().hayCupo(repositorio.contarActivosPorTipo(vehiculo.getTipo()))) {
            impresora.imprimirSinCupo(vehiculo);
            impresora.terminarOperacion();
            return;
        }

        Registro registro = new Registro(vehiculo, cliente, hora);
        repositorio.guardar(registro);

        impresora.imprimirEntrada(registro);
        impresora.terminarOperacion();
    }

    public void registrarSalida(String identificador, LocalDateTime hora, MedioPago medioPago) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            impresora.imprimirNoEncontrado(identificador);
            impresora.terminarOperacion();
            return;
        }

        long horas = registro.horasCobradas(hora);

        double valor = registro.getCliente().calcularValor(registro.getTipo().calcularValor(horas));

        Pago pago = medioPago.cobrar(valor);
        caja.registrar(pago);

        registro.getCliente().pagar(pago.getValor());

        registro.registrarSalida(hora, pago);

        impresora.imprimirSalida(registro, horas);
        if (registro.getCliente().getCorreo() != null) {
            notificador.enviar(registro.getCliente().getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.getIdentificador() + " salio a las " + hora.toLocalTime() + ".");
        }
        impresora.terminarOperacion();
    }
}
