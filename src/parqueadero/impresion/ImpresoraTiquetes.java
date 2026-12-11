package parqueadero.impresion;

import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;

public class ImpresoraTiquetes {

    private static final String LINEA = "==============================";

    public void imprimirEntrada(Registro registro) {
        imprimirEncabezado("      TIQUETE DE ENTRADA");
        System.out.println("Vehiculo: " + registro.getTipo().getNombre() + " " + registro.getIdentificador());
        System.out.println("Cliente:  " + registro.getCliente().getNombre());
        System.out.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        System.out.println(LINEA);
    }

    public void imprimirSalida(Registro registro, long horas, String referencia) {
        imprimirEncabezado("      TIQUETE DE SALIDA");
        System.out.println("Vehiculo: " + registro.getTipo().getNombre() + " " + registro.getIdentificador());
        System.out.println("Cliente:  " + registro.getCliente().getNombre());
        System.out.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        System.out.println("Salida:   " + registro.getHoraSalida().toLocalTime());
        System.out.println("Tiempo:   " + horas + " h");
        if (registro.getCliente() instanceof ClienteMensualidad) {
            System.out.println("Valor:    Mensualidad");
        } else {
            System.out.println("Valor:    " + FormatoMoneda.formatear(registro.getValor()));
        }
        System.out.println("Pago:     " + registro.getMedioPago());
        if (!referencia.equals("")) {
            System.out.println("Ref.:     " + referencia);
        }
        System.out.println(LINEA);
    }

    public void imprimirSinCupo(TipoVehiculo tipo, String identificador) {
        System.out.println("No hay cupo para " + tipo.getNombre() + " (" + identificador + ")");
    }

    public void imprimirNoEncontrado(String identificador) {
        System.out.println("No se encontro el vehiculo " + identificador);
    }

    public void imprimirMedioPagoInvalido(String medioPago) {
        System.out.println("Medio de pago no valido: " + medioPago);
    }

    public void terminarOperacion() {
        System.out.println();
    }

    private void imprimirEncabezado(String titulo) {
        System.out.println(LINEA);
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println(titulo);
        System.out.println(LINEA);
    }
}
