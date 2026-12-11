package parqueadero.modelo;

import parqueadero.cobro.PlanCobro;

public class Cliente {

    private final String nombre;
    private final String correo;
    private final PlanCobro plan;
    private double totalPagado;

    public Cliente(String nombre, String correo, PlanCobro plan) {
        this.nombre = nombre;
        this.correo = correo;
        this.plan = plan;
    }

    public double calcularValor(double valorTarifa) {
        return plan.calcularValor(valorTarifa);
    }

    public String describirValor(double valorCobrado) {
        return plan.describirValor(valorCobrado);
    }

    public void pagar(double valor) {
        totalPagado = totalPagado + valor;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public double getTotalPagado() {
        return totalPagado;
    }
}
