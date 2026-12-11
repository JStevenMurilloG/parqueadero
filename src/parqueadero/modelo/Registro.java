package parqueadero.modelo;

import java.time.Duration;
import java.time.LocalDateTime;

public class Registro {

    private final String identificador;
    private final TipoVehiculo tipo;
    private final Cliente cliente;
    private final LocalDateTime horaEntrada;
    private LocalDateTime horaSalida;
    private double valor;
    private String medioPago;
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

    public void registrarSalida(LocalDateTime horaSalida, double valor, String medioPago) {
        this.horaSalida = horaSalida;
        this.valor = valor;
        this.medioPago = medioPago;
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

    public double getValor() {
        return valor;
    }

    public String getMedioPago() {
        return medioPago;
    }

    public boolean isActivo() {
        return activo;
    }
}
