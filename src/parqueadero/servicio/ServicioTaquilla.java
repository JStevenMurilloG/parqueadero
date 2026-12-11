package parqueadero.servicio;

import java.time.LocalDateTime;

import parqueadero.caja.Caja;
import parqueadero.impresion.ImpresoraTiquetes;
import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteMensualidad;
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
        String identificador;
        if (vehiculo instanceof Bicicleta) {
            identificador = ((Bicicleta) vehiculo).getCodigoFicha();
        } else {
            identificador = vehiculo.getPlaca();
        }

        if (!vehiculo.getTipo().hayCupo(repositorio.contarActivosPorTipo(vehiculo.getTipo()))) {
            impresora.imprimirSinCupo(vehiculo.getTipo(), identificador);
            impresora.terminarOperacion();
            return;
        }

        Registro registro = new Registro(identificador, vehiculo.getTipo(), cliente, hora);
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

        double valor = registro.getTipo().calcularValor(horas);

        if (registro.getCliente().isEstudiante()) {
            valor = valor - (valor * 0.10);
        }

        if (registro.getCliente() instanceof ClienteMensualidad) {
            valor = 0;
        }

        Pago pago = medioPago.cobrar(valor);
        caja.registrar(pago);

        if (!(registro.getCliente() instanceof ClienteMensualidad)) {
            registro.getCliente().pagar(pago.getValor());
        }

        registro.registrarSalida(hora, pago);

        impresora.imprimirSalida(registro, horas);
        if (registro.getCliente().getCorreo() != null) {
            notificador.enviar(registro.getCliente().getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.getIdentificador() + " salio a las " + hora.toLocalTime() + ".");
        }
        impresora.terminarOperacion();
    }
}
