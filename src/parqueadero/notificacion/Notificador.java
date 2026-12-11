package parqueadero.notificacion;

import parqueadero.modelo.Cliente;

/** Avisa algo a un cliente por el canal que corresponda. */
public interface Notificador {

    void notificar(Cliente cliente, String asunto, String mensaje);
}
