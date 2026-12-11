package parqueadero.modelo;

import java.time.Duration;
import java.time.LocalDateTime;

import parqueadero.pago.Pago;

public class Registro {

    private final String identificador;
    private final TipoVehiculo tipo;
    private final Cliente cliente;
    private final LocalDateTime horaEntrada;
    private LocalDateTime horaSalida;
    private Pago pago;
    private boolean activo;

    public Registro(String identificador, TipoVehiculo tipo, Cliente cliente, LocalDateTime horaEntrada) {
        this.identificador = identificador;
        this.tipo = tipo;
        this.cliente = cliente;
        this.horaEntrada = horaEntrada;
        this.activo = true;
    }

    /** Horas a cobrar hasta la hora indicada: cada hora o fracción cuenta como una hora completa. */
    public long horasCobradas(LocalDateTime hasta) {
        long minutos = Duration.between(horaEntrada, hasta).toMinutes();
        long horas = minutos / 60;
        if (minutos % 60 != 0) {
            horas = horas + 1;
        }
        return horas;
    }

    public void registrarSalida(LocalDateTime horaSalida, Pago pago) {
        this.horaSalida = horaSalida;
        this.pago = pago;
        this.activo = false;
    }

    public String getIdentificador() {
        return identificador;
    }

    public TipoVehiculo getTipo() {
        return tipo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getHoraEntrada() {
        return horaEntrada;
    }

    public LocalDateTime getHoraSalida() {
        return horaSalida;
    }

    public Pago getPago() {
        return pago;
    }

    public double getValor() {
        return pago.getValor();
    }

    public boolean isActivo() {
        return activo;
    }
}
