package parqueadero.impresion;

import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.Pago;

public class ImpresoraTiquetesConsola implements ImpresoraTiquetes {

    private static final String LINEA = "==============================";

    @Override
    public void imprimirEntrada(Registro registro) {
        imprimirEncabezado("      TIQUETE DE ENTRADA");
        System.out.println("Vehiculo: " + registro.getTipo().getNombre() + " " + registro.getIdentificador());
        System.out.println("Cliente:  " + registro.getCliente().getNombre());
        System.out.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        System.out.println(LINEA);
    }

    @Override
    public void imprimirSalida(Registro registro, long horas) {
        Pago pago = registro.getPago();
        imprimirEncabezado("      TIQUETE DE SALIDA");
        System.out.println("Vehiculo: " + registro.getTipo().getNombre() + " " + registro.getIdentificador());
        System.out.println("Cliente:  " + registro.getCliente().getNombre());
        System.out.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        System.out.println("Salida:   " + registro.getHoraSalida().toLocalTime());
        System.out.println("Tiempo:   " + horas + " h");
        System.out.println("Valor:    " + registro.getCliente().describirValor(pago.getValor()));
        System.out.println("Pago:     " + pago.getMedio().getNombre());
        pago.getReferencia().ifPresent(referencia -> System.out.println("Ref.:     " + referencia));
        System.out.println(LINEA);
    }

    @Override
    public void imprimirSinCupo(Vehiculo vehiculo) {
        System.out.println("No hay cupo para " + vehiculo.getTipo().getNombre() + " (" + vehiculo.getIdentificador() + ")");
    }

    @Override
    public void imprimirNoEncontrado(String identificador) {
        System.out.println("No se encontro el vehiculo " + identificador);
    }

    @Override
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
