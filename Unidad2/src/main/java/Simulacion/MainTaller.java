package Simulacion;

public class MainTaller {  // 

    public static void main(String[] args) {
        int totalCoches = 20;

        ColaTaller colaA = new ColaTaller(totalCoches);
        Mecanico mecanicoA = new Mecanico("Mecánico 1", colaA, 5);
        Thread hiloA = new Thread(mecanicoA);  // crea el proceso para que haga el runnable

        hiloA.start();  // inicia el proceso

        try {
            hiloA.join();
        } catch (InterruptedException e) {
            System.out.println("Hilo principal interrumpido en el Apartado A.");
        }

        System.out.println("Resumen Apartado A: " + mecanicoA.getNombre() + ": "
                + mecanicoA.getCochesReparados() + " coches, "
                + mecanicoA.getSegundosInvertidos() + " s");

        ColaTaller colaB = new ColaTaller(totalCoches);
        Mecanico mecanicoVeterano = new Mecanico("Mecánico Veterano", colaB, 5);
        Mecanico mecanicoNuevo = new Mecanico("Mecánico Nuevo", colaB, 8);

        Thread hiloVeterano = new Thread(mecanicoVeterano);
        Thread hiloNuevo = new Thread(mecanicoNuevo);

        hiloVeterano.start();
        hiloNuevo.start();

        try {
            hiloVeterano.join();
            hiloNuevo.join();
        } catch (InterruptedException e) {
            System.out.println("Hilo principal interrumpido en el Apartado B.");
        }

        int totalReparadosB = mecanicoVeterano.getCochesReparados() + mecanicoNuevo.getCochesReparados();
        int totalSegundosB = mecanicoVeterano.getSegundosInvertidos() + mecanicoNuevo.getSegundosInvertidos();

        System.out.println("Resumen Apartado B: " + mecanicoVeterano.getNombre() + ": "
                + mecanicoVeterano.getCochesReparados() + " coches (" + mecanicoVeterano.getSegundosInvertidos() + " s) | "
                + mecanicoNuevo.getNombre() + ": " + mecanicoNuevo.getCochesReparados() + " coches ("
                + mecanicoNuevo.getSegundosInvertidos() + " s)");
        System.out.println("Total coches reparados: " + totalReparadosB);
        System.out.println("Suma de segundos de trabajo: " + totalSegundosB + " s");
    }
}
