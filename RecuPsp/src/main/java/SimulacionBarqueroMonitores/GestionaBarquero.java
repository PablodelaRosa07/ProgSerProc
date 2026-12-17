package SimulacionBarqueroMonitores;

import java.util.ArrayList;
import java.util.List;

public class GestionaBarquero {

    public static void main(String[] args) {
    	// Crea un objeto de la clase que ejecuta todo
        BarcaMonitor barca = new BarcaMonitor();
        // Crea un objeto de la barca y le pasa como parametros la otra
        Barquero barquero = new Barquero(barca);
        // Crea una lista de procesos para los hilos de los turistas
        List<Thread> hilosTuristas = new ArrayList<Thread>();

        // Inicia el barquero
        barquero.start();

        // Crea los 12 turistas
        for (int i = 1; i <= 12; i++) {
        	// Crea un turista + el numero del for, la barca a la que tiene que montarse
            Turista turista = new Turista("turista-" + i, barca);
            // Añade cada turista a una lista de hilos
            hilosTuristas.add(turista);
            // Inicia el hilo del turista
            turista.start();
        }

        // Recorre la lista de los hilos de los turistas
        for (int i = 0; i < hilosTuristas.size(); i++) {
            try {
            	// Espera a que terminen todos
                hilosTuristas.get(i).join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // Espera a que terminen todos los procesos
        try {
            barquero.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Excursiones terminadas");
    }
}
