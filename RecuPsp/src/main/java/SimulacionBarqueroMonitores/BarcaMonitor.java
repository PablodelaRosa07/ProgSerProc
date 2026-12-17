package SimulacionBarqueroMonitores;

import java.util.ArrayList;
import java.util.List;

public class BarcaMonitor {

	// Capacidad de cada barca
    private final int capacidad = 4;
    // Numero de vueltas maximas
    private final int viajesTotales = 3;

    // Lista de pasajeros
    private List<String> pasajeros = new ArrayList<String>();
    private int plazasOcupadas = 0;
    private int pasajerosBajados = 0;
    private int viajesRealizados = 0;
    private boolean navegando = false;
    private boolean desembarcando = false;

    // synchronized evita que dos hilos Turista lean plazasOcupadas a la vez, pasa el nombre del turista
    public synchronized boolean subirALaBarca(String nombreTurista) {
        boolean haSubido = false;

        try {
        	// Mientras no esté navegando, no esté desembarcando, las plazas ocupadas sean igual o mayor que la capacidad y los viajes realizados sea menor que los totales
            while (!navegando && !desembarcando && plazasOcupadas >= capacidad && viajesRealizados < viajesTotales) {
            	// Espera porque no puede monstarse
                System.out.println(nombreTurista + " espera en el muelle (barca llena).");
                wait();
            }

            // Mientras esté navegando o desembarcando y los viajes realizados sean menor que los viajes totales
            while ((navegando || desembarcando) && viajesRealizados < viajesTotales) {
            	// Espera porque la barca no está
                System.out.println(nombreTurista + " espera en el muelle (barca navegando o desembarcando).");
                wait();
            }

            // Si los viajes realizados son menor que los viajes totales y las plazas ocupadas menor que la capacidad de la barca.
            if (viajesRealizados < viajesTotales && plazasOcupadas < capacidad) {
            	// El turista se monta (se añade a la lista de pasajeros de la barca)
                pasajeros.add(nombreTurista);
                // Suma una plaza
                plazasOcupadas = plazasOcupadas + 1;
                // true porque ya ha subido
                haSubido = true;
                System.out.println(nombreTurista + " sube a la barca (" + plazasOcupadas + "/" + capacidad + ").");
                // Notifica de que ya ha subido (para que lo sepan los demás)
                notifyAll();
            } else {
            	// No puede montarse porque ya no hay mas viajes disponibles
                System.out.println(nombreTurista + " ve que ya no hay mas viajes y se marcha.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return haSubido;
    }

    // Funcion para cuando el turista esté en la barca
    public synchronized void esperarYAbandonarBarca(String nombreTurista) {
        try {
        	// Mientras la barca esté navegando o no esté desembarcando: espera
            while (navegando || !desembarcando) {
                wait();
            }

            // Suma uno a pasajeros bajados cuando sale del while porque ya ha bajado y notifica a todos para que lo sepan
            pasajerosBajados = pasajerosBajados + 1;
            System.out.println(nombreTurista + " baja de la barca (" + pasajerosBajados + "/" + capacidad + ") y se marcha.");
            notifyAll();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // La barca espera a que esté lleno para zarpar
    public synchronized boolean esperarLlenoYZarpar() {
        boolean puedeZarpar = false;

        try {
        	// Mientras las plazas ocupadas sean menor que la capacidad de la barca y los viajes realizados tambien: espera
            while (plazasOcupadas < capacidad && viajesRealizados < viajesTotales) {
                System.out.println("Barquero espera a completar 4 pasajeros (actuales: " + plazasOcupadas + ").");
                wait();
            }

            // Una vez que se llena la barca
            if (viajesRealizados < viajesTotales && plazasOcupadas == capacidad) {
            	// Está navegando
                navegando = true;
                // Ya no está desembarcando
                desembarcando = false;
                // Ya puede zarpar
                puedeZarpar = true;
                System.out.println("Barquero zarpa en el viaje " + (viajesRealizados + 1) + " con pasajeros: " + pasajeros);
                // Notifica a todos de que ha zarpado
                notifyAll();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return puedeZarpar;
    }

    // Inicia desembarque
    public synchronized void iniciarDesembarque() {
    	// Ya no está navegando
        navegando = false;
        // Está desembarcando
        desembarcando = true;
        pasajerosBajados = 0;
        System.out.println("Barquero vuelve al muelle y avisa de que pueden bajar.");
        notifyAll();
    }

    // Espera a que bajen todos y prepara el siguiente viaje
    public synchronized void esperarDesembarqueYPrepararSiguiente() {
        try {
        	// Espera si los pasajeros najados con menor que la capacidad
            while (pasajerosBajados < capacidad) {
                System.out.println("Barquero espera a que bajen los 4 pasajeros (bajados: " + pasajerosBajados + ").");
                wait();
            }

            // Cuando se bajan todos, limpia la lista
            pasajeros.clear();
            plazasOcupadas = 0;
            pasajerosBajados = 0;
            // Ya ha terminado de desembarcar
            desembarcando = false;
            viajesRealizados = viajesRealizados + 1;
            System.out.println("Barquero borra la lista y deja las 4 plazas libres para el siguiente grupo.");
            notifyAll();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
