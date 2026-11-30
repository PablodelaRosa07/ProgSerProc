package Boletin5.Ejercicio1;

public class Cuenta {

    private double saldo;

    public Cuenta(double saldoInicial) {
        this.saldo = saldoInicial;
    }

    public void consultaDatos(String nombreCajero) {
        System.out.println("Iniciando consulta de datos de la cuenta: "+ nombreCajero);
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Consulta interrumpida: " +nombreCajero);
        }
        System.out.println("Saldo actual: " + this.saldo + " EUR. Consulta finalizada: " +nombreCajero);
    }
}