package parqueadero.servicio;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import parqueadero.caja.Caja;
import parqueadero.impresion.ImpresoraReportes;
import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.repositorio.RepositorioMemoria;

public class ServicioAdministracion {

    private final RepositorioMemoria repositorio;
    private final Caja caja;
    private final ImpresoraReportes impresora;
    private final NotificadorCorreo notificador;
    private final List<TipoVehiculo> tiposVehiculo;

    public ServicioAdministracion(RepositorioMemoria repositorio, Caja caja, ImpresoraReportes impresora,
            NotificadorCorreo notificador, List<TipoVehiculo> tiposVehiculo) {
        this.repositorio = repositorio;
        this.caja = caja;
        this.impresora = impresora;
        this.notificador = notificador;
        this.tiposVehiculo = tiposVehiculo;
    }

    public void cerrarCaja() {
        impresora.imprimirCierreCaja(caja.getTotalEfectivo(), caja.getTotalTarjeta(), caja.getTotalNequi(),
                caja.getTotal());
        impresora.terminarOperacion();
        caja.reiniciar();
    }

    public void generarReporteMensual() {
        Map<TipoVehiculo, Integer> vehiculosPorTipo = new LinkedHashMap<>();
        for (TipoVehiculo tipo : tiposVehiculo) {
            vehiculosPorTipo.put(tipo, 0);
        }
        double ingresos = 0;
        for (Registro r : repositorio.listar()) {
            vehiculosPorTipo.merge(r.getTipo(), 1, Integer::sum);
            if (!r.isActivo()) {
                ingresos = ingresos + r.getValor();
            }
        }
        impresora.imprimirReporteMensual(vehiculosPorTipo, ingresos);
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
