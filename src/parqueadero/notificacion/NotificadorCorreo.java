package parqueadero.notificacion;

import parqueadero.modelo.Cliente;

/** Envía las notificaciones por correo. Los clientes sin correo registrado no reciben nada. */
public class NotificadorCorreo implements Notificador {

    @Override
    public void notificar(Cliente cliente, String asunto, String mensaje) {
        if (cliente.getCorreo() == null) {
            return;
        }
        System.out.println("[CORREO] Para: " + cliente.getCorreo() + " | Asunto: " + asunto);
        System.out.println("         " + mensaje);
    }
}
