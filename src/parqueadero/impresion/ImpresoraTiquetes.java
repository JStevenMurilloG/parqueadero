package parqueadero.impresion;

import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;

/** Lo que la taquilla necesita mostrarle al cliente. */
public interface ImpresoraTiquetes {

    void imprimirEntrada(Registro registro);

    void imprimirSalida(Registro registro, long horas);

    void imprimirSinCupo(Vehiculo vehiculo);

    void imprimirNoEncontrado(String identificador);

    /** Marca el final de una operación de taquilla. */
    void terminarOperacion();
}
