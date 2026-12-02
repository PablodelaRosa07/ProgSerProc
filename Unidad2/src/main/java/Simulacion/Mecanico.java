package Simulacion;

public class Mecanico implements Runnable {

    private String nombre;
    private ColaTaller cola;
    private int segundosPorCoche;
    private int cochesReparados;
    private int segundosInvertidos;

    public Mecanico(String nombre, ColaTaller cola, int segundosPorCoche) {
        this.nombre = nombre;
        this.cola = cola;
        this.segundosPorCoche = segundosPorCoche;
        this.cochesReparados = 0;
        this.segundosInvertidos = 0;
    }

    @Override
    public void run() {
        boolean continuar = true;

        while (continuar) {
            int cocheActual = this.cola.tomarSiguienteCoche();

            if (cocheActual > 0) {
                System.out.println(this.nombre+this.segundosPorCoche + ": Reparando coche " + cocheActual);
                try {
                    Thread.sleep(this.segundosPorCoche * 1000);
                } catch (InterruptedException e) {
                    System.out.println(this.nombre + ": Interrumpido durante la reparación.");
                }
                this.cochesReparados = this.cochesReparados + 1;
                this.segundosInvertidos = this.segundosInvertidos + this.segundosPorCoche;
                System.out.println(this.nombre + ": Coche " + cocheActual + " reparado y fuera del taller.");
            } else {
                continuar = false;
            }
        }
    }

    public String getNombre() {
        return this.nombre;
    }

    public int getCochesReparados() {
        return this.cochesReparados;
    }

    public int getSegundosInvertidos() {
        return this.segundosInvertidos;
    }
}