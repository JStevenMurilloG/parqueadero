package parqueadero.impresion;

import java.util.Locale;

public final class FormatoMoneda {

    private FormatoMoneda() {
    }

    /** Formato de pesos colombianos sin decimales y con punto de miles, por ejemplo $12.000. */
    public static String formatear(double valor) {
        return String.format(Locale.ROOT, "$%,.0f", valor).replace(',', '.');
    }
}
