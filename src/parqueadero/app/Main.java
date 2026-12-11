package parqueadero.app;

import java.time.LocalDateTime;
import java.util.List;

import parqueadero.caja.Caja;
import parqueadero.cobro.DescuentoEstudiante;
import parqueadero.cobro.Mensualidad;
import parqueadero.cobro.PlanCobro;
import parqueadero.cobro.TarifaPlena;
import parqueadero.impresion.ImpresoraReportesConsola;
import parqueadero.impresion.ImpresoraTiquetesConsola;
import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.modelo.VehiculoConPlaca;
import parqueadero.notificacion.Notificador;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.pago.MedioPago;
import parqueadero.pago.PagoBilleteraDigital;
import parqueadero.pago.PagoEfectivo;
import parqueadero.pago.PagoTarjeta;
import parqueadero.repositorio.RepositorioMemoria;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.roles.Administrador;
import parqueadero.roles.OperacionesAdministracion;
import parqueadero.roles.OperacionesTaquilla;
import parqueadero.roles.Taquillero;
import parqueadero.servicio.ServicioAdministracion;
import parqueadero.servicio.ServicioTaquilla;

/**
 * Punto de ensamblaje: el único lugar que conoce las clases concretas. Aquí se
 * configuran los tipos de vehículo, los medios de pago y los planes de cobro,
 * se conectan los servicios y se ejecuta el escenario del día.
 */
public class Main {

    public static void main(String[] args) {
        // Configuración del parqueadero
        TipoVehiculo carro = new TipoVehiculo("CARRO", "Carros", 4000, 2);
        TipoVehiculo moto = new TipoVehiculo("MOTO", "Motos", 2000, 3);
        TipoVehiculo bicicleta = new TipoVehiculo("BICICLETA", "Bicicletas", 500, 5);
        TipoVehiculo camioneta = new TipoVehiculo("CAMIONETA", "Camionetas", 5000, 1);
        List<TipoVehiculo> tiposVehiculo = List.of(carro, moto, bicicleta, camioneta);

        MedioPago efectivo = new PagoEfectivo();
        MedioPago tarjeta = new PagoTarjeta(0.03);
        MedioPago nequi = new PagoBilleteraDigital("NEQUI", "Nequi", 1001);
        MedioPago daviplata = new PagoBilleteraDigital("DAVIPLATA", "Daviplata", 2001);
        List<MedioPago> mediosPago = List.of(efectivo, tarjeta, nequi, daviplata);

        PlanCobro tarifaPlena = new TarifaPlena();
        PlanCobro estudiante = new DescuentoEstudiante(0.10);
        PlanCobro mensualidad = new Mensualidad();

        // Ensamblaje
        RepositorioRegistros repositorio = new RepositorioMemoria();
        Notificador notificador = new NotificadorCorreo();
        Caja caja = new Caja(mediosPago);

        ServicioTaquilla servicioTaquilla = new ServicioTaquilla(repositorio, caja,
                new ImpresoraTiquetesConsola(), notificador);
        ServicioAdministracion servicioAdministracion = new ServicioAdministracion(repositorio, caja,
                new ImpresoraReportesConsola(), notificador, tiposVehiculo);

        OperacionesTaquilla taquillero = new Taquillero("Pedro", servicioTaquilla);
        OperacionesAdministracion administrador = new Administrador("Laura", servicioAdministracion);

        // Escenario
        Cliente ana = new Cliente("Ana Gomez", "ana@correo.com", tarifaPlena);
        Cliente luis = new Cliente("Luis Rios", null, estudiante);
        Cliente marta = new Cliente("Marta Lopez", "marta@correo.com", mensualidad);
        Cliente jorge = new Cliente("Jorge Perez", null, tarifaPlena);

        taquillero.registrarEntrada(new VehiculoConPlaca(carro, "ABC123"), ana, LocalDateTime.of(2026, 11, 27, 8, 0));
        taquillero.registrarEntrada(new VehiculoConPlaca(moto, "XYZ98F"), luis, LocalDateTime.of(2026, 11, 27, 8, 15));
        taquillero.registrarEntrada(new Bicicleta(bicicleta, "B-07"), luis, LocalDateTime.of(2026, 11, 27, 8, 30));
        taquillero.registrarEntrada(new VehiculoConPlaca(carro, "DEF456"), marta, LocalDateTime.of(2026, 11, 27, 9, 0));
        taquillero.registrarEntrada(new VehiculoConPlaca(carro, "GHI789"), jorge, LocalDateTime.of(2026, 11, 27, 9, 10));

        taquillero.registrarSalida("ABC123", LocalDateTime.of(2026, 11, 27, 10, 20), efectivo);
        taquillero.registrarSalida("XYZ98F", LocalDateTime.of(2026, 11, 27, 9, 0), nequi);
        taquillero.registrarSalida("B-07", LocalDateTime.of(2026, 11, 27, 12, 0), tarjeta);
        taquillero.registrarSalida("DEF456", LocalDateTime.of(2026, 11, 27, 17, 0), efectivo);
        taquillero.registrarSalida("ZZZ000", LocalDateTime.of(2026, 11, 27, 17, 5), efectivo);

        taquillero.registrarEntrada(new VehiculoConPlaca(camioneta, "JKL321"), jorge, LocalDateTime.of(2026, 11, 27, 13, 0));
        taquillero.registrarSalida("JKL321", LocalDateTime.of(2026, 11, 27, 15, 30), daviplata);

        administrador.cerrarCaja();
        administrador.generarReporteMensual();
        administrador.enviarCorreoPromocional("Este fin de semana la primera hora es gratis.");
    }
}
