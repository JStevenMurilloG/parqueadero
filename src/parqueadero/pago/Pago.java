package parqueadero.pago;

import java.util.Optional;

/** Resultado de cobrar un valor con un medio de pago. */
public class Pago {

    private final MedioPago medio;
    private final double valor;
    private final String referencia;

    public Pago(MedioPago medio, double valor) {
        this(medio, valor, null);
    }

    public Pago(MedioPago medio, double valor, String referencia) {
        this.medio = medio;
        this.valor = valor;
        this.referencia = referencia;
    }

    public MedioPago getMedio() {
        return medio;
    }

    public double getValor() {
        return valor;
    }

    public Optional<String> getReferencia() {
        return Optional.ofNullable(referencia);
    }
}
