package parqueadero.servicio;

import parqueadero.caja.Caja;
import parqueadero.impresion.ImpresoraReportes;
import parqueadero.modelo.Registro;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.repositorio.RepositorioMemoria;

public class ServicioAdministracion {

    private final RepositorioMemoria repositorio;
    private final Caja caja;
    private final ImpresoraReportes impresora;
    private final NotificadorCorreo notificador;

    public ServicioAdministracion(RepositorioMemoria repositorio, Caja caja, ImpresoraReportes impresora,
            NotificadorCorreo notificador) {
        this.repositorio = repositorio;
        this.caja = caja;
        this.impresora = impresora;
        this.notificador = notificador;
    }

    public void cerrarCaja() {
        impresora.imprimirCierreCaja(caja.getTotalEfectivo(), caja.getTotalTarjeta(), caja.getTotalNequi(),
                caja.getTotal());
        impresora.terminarOperacion();
        caja.reiniciar();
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
        impresora.imprimirReporteMensual(carros, motos, bicicletas, ingresos);
        impresora.terminarOperacion();
    }

    public void enviarCorreoPromocional(String mensaje) {
        for (Registro r : repositorio.listar()) {
            if (r.getCliente().getCorreo() != null) {
                notificador.enviar(r.getCliente().getCorreo(), "Promocion", mensaje);
            }
        }
        impresora.terminarOperacion();
    }
}
