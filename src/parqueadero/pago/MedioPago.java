package parqueadero.pago;

/** Una forma de pagar en la taquilla. Cada medio decide su recargo y su referencia. */
public interface MedioPago {

    /** Nombre que aparece en el tiquete, por ejemplo EFECTIVO. */
    String getNombre();

    /** Nombre que aparece en el cierre de caja, por ejemplo Efectivo. */
    String getNombreCierre();

    Pago cobrar(double valor);
}
