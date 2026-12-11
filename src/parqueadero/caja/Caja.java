package parqueadero.caja;

public class Caja {

    private double totalEfectivo = 0;
    private double totalTarjeta = 0;
    private double totalNequi = 0;

    public void registrarEfectivo(double valor) {
        totalEfectivo = totalEfectivo + valor;
    }

    public void registrarTarjeta(double valor) {
        totalTarjeta = totalTarjeta + valor;
    }

    public void registrarNequi(double valor) {
        totalNequi = totalNequi + valor;
    }

    public double getTotalEfectivo() {
        return totalEfectivo;
    }

    public double getTotalTarjeta() {
        return totalTarjeta;
    }

    public double getTotalNequi() {
        return totalNequi;
    }

    public double getTotal() {
        return totalEfectivo + totalTarjeta + totalNequi;
    }

    public void reiniciar() {
        totalEfectivo = 0;
        totalTarjeta = 0;
        totalNequi = 0;
    }
}
