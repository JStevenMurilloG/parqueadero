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
import parqueadero.repositorio.RepositorioMemoria;

public class ServicioTaquilla {

    private final RepositorioMemoria repositorio;
    private final Caja caja;
    private final ImpresoraTiquetes impresora;
    private final NotificadorCorreo notificador;

    private int consecutivoNequi = 1000;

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

        int cupos;
        switch (vehiculo.getTipo()) {
            case "CARRO":
                cupos = 2;
                break;
            case "MOTO":
                cupos = 3;
                break;
            case "BICICLETA":
                cupos = 5;
                break;
            default:
                impresora.imprimirTipoNoSoportado(vehiculo.getTipo());
                return;
        }

        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= cupos) {
            impresora.imprimirSinCupo(vehiculo.getTipo(), identificador);
            impresora.terminarOperacion();
            return;
        }

        Registro registro = new Registro(identificador, vehiculo.getTipo(), cliente, hora);
        repositorio.guardar(registro);

        impresora.imprimirEntrada(registro);
        impresora.terminarOperacion();
    }

    public void registrarSalida(String identificador, LocalDateTime hora, String medioPago) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            impresora.imprimirNoEncontrado(identificador);
            impresora.terminarOperacion();
            return;
        }

        long horas = registro.horasCobradas(hora);

        double valor;
        if (registro.getTipo().equals("CARRO")) {
            valor = horas * 4000;
        } else if (registro.getTipo().equals("MOTO")) {
            valor = horas * 2000;
        } else if (registro.getTipo().equals("BICICLETA")) {
            valor = horas * 500;
        } else {
            valor = 0;
        }

        if (registro.getCliente().isEstudiante()) {
            valor = valor - (valor * 0.10);
        }

        if (registro.getCliente() instanceof ClienteMensualidad) {
            valor = 0;
        }

        String referencia = "";
        switch (medioPago) {
            case "EFECTIVO":
                caja.registrarEfectivo(valor);
                break;
            case "TARJETA":
                valor = valor + (valor * 0.03);
                caja.registrarTarjeta(valor);
                break;
            case "NEQUI":
                consecutivoNequi++;
                referencia = "NEQUI-" + consecutivoNequi;
                caja.registrarNequi(valor);
                break;
            default:
                impresora.imprimirMedioPagoInvalido(medioPago);
                impresora.terminarOperacion();
                return;
        }

        if (!(registro.getCliente() instanceof ClienteMensualidad)) {
            registro.getCliente().pagar(valor);
        }

        registro.registrarSalida(hora, valor, medioPago);

        impresora.imprimirSalida(registro, horas, referencia);
        if (registro.getCliente().getCorreo() != null) {
            notificador.enviar(registro.getCliente().getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.getIdentificador() + " salio a las " + hora.toLocalTime() + ".");
        }
        impresora.terminarOperacion();
    }
}
