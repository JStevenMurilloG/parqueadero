package parqueadero.servicio;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import parqueadero.caja.Caja;
import parqueadero.impresion.ImpresoraReportes;
import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.roles.OperacionesAdministracion;

/** Reglas de la administración: cierre de caja, reporte mensual y promociones. */
public class ServicioAdministracion implements OperacionesAdministracion {

    private final RepositorioRegistros repositorio;
    private final Caja caja;
    private final ImpresoraReportes impresora;
    private final Notificador notificador;
    private final List<TipoVehiculo> tiposVehiculo;

    public ServicioAdministracion(RepositorioRegistros repositorio, Caja caja, ImpresoraReportes impresora,
            Notificador notificador, List<TipoVehiculo> tiposVehiculo) {
        this.repositorio = repositorio;
        this.caja = caja;
        this.impresora = impresora;
        this.notificador = notificador;
        this.tiposVehiculo = tiposVehiculo;
    }

    @Override
    public void cerrarCaja() {
        impresora.imprimirCierreCaja(caja.getTotalesPorMedio(), caja.getTotal());
        impresora.terminarOperacion();
        caja.reiniciar();
    }

    @Override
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

    @Override
    public void enviarCorreoPromocional(String mensaje) {
        for (Registro r : repositorio.listar()) {
            notificador.notificar(r.getCliente(), "Promocion", mensaje);
        }
        impresora.terminarOperacion();
    }
}
