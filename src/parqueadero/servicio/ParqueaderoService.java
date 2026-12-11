package parqueadero.servicio;

import java.time.LocalDateTime;

import parqueadero.impresion.ImpresoraReportes;
import parqueadero.impresion.ImpresoraTiquetes;
import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.repositorio.RepositorioMemoria;

public class ParqueaderoService {

    private RepositorioMemoria repositorio = new RepositorioMemoria();
    private NotificadorCorreo notificador = new NotificadorCorreo();
    private ImpresoraTiquetes impresoraTiquetes = new ImpresoraTiquetes();
    private ImpresoraReportes impresoraReportes = new ImpresoraReportes();

    private double totalEfectivo = 0;
    private double totalTarjeta = 0;
    private double totalNequi = 0;
    private int consecutivoNequi = 1000;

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
                impresoraTiquetes.imprimirTipoNoSoportado(vehiculo.getTipo());
                return;
        }

        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= cupos) {
            impresoraTiquetes.imprimirSinCupo(vehiculo.getTipo(), identificador);
            impresoraTiquetes.terminarOperacion();
            return;
        }

        Registro registro = new Registro(identificador, vehiculo.getTipo(), cliente, hora);
        repositorio.guardar(registro);

        impresoraTiquetes.imprimirEntrada(registro);
        impresoraTiquetes.terminarOperacion();
    }

    public void registrarSalida(String identificador, LocalDateTime hora, String medioPago) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            impresoraTiquetes.imprimirNoEncontrado(identificador);
            impresoraTiquetes.terminarOperacion();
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
                totalEfectivo = totalEfectivo + valor;
                break;
            case "TARJETA":
                valor = valor + (valor * 0.03);
                totalTarjeta = totalTarjeta + valor;
                break;
            case "NEQUI":
                consecutivoNequi++;
                referencia = "NEQUI-" + consecutivoNequi;
                totalNequi = totalNequi + valor;
                break;
            default:
                impresoraTiquetes.imprimirMedioPagoInvalido(medioPago);
                impresoraTiquetes.terminarOperacion();
                return;
        }

        if (!(registro.getCliente() instanceof ClienteMensualidad)) {
            registro.getCliente().pagar(valor);
        }

        registro.registrarSalida(hora, valor, medioPago);

        impresoraTiquetes.imprimirSalida(registro, horas, referencia);
        if (registro.getCliente().getCorreo() != null) {
            notificador.enviar(registro.getCliente().getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.getIdentificador() + " salio a las " + hora.toLocalTime() + ".");
        }
        impresoraTiquetes.terminarOperacion();
    }

    public void cerrarCaja() {
        double total = totalEfectivo + totalTarjeta + totalNequi;
        impresoraReportes.imprimirCierreCaja(totalEfectivo, totalTarjeta, totalNequi, total);
        impresoraReportes.terminarOperacion();
        totalEfectivo = 0;
        totalTarjeta = 0;
        totalNequi = 0;
    }

    public void generarReporteMensual() {
        int carros = 0;
        int motos = 0;
        int bicicletas = 0;
        double ingresos = 0;
        for (Registro r : repositorio.listar()) {
            if (r.getTipo().equals("CARRO")) {
                carros++;
            } else if (r.getTipo().equals("MOTO")) {
                motos++;
            } else if (r.getTipo().equals("BICICLETA")) {
                bicicletas++;
            }
            if (!r.isActivo()) {
                ingresos = ingresos + r.getValor();
            }
        }
        impresoraReportes.imprimirReporteMensual(carros, motos, bicicletas, ingresos);
        impresoraReportes.terminarOperacion();
    }

    public void enviarCorreoPromocional(String mensaje) {
        for (Registro r : repositorio.listar()) {
            if (r.getCliente().getCorreo() != null) {
                notificador.enviar(r.getCliente().getCorreo(), "Promocion", mensaje);
            }
        }
        impresoraReportes.terminarOperacion();
    }
}
