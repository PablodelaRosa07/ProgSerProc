package SimulacionExamenUltimo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Semaphore;

/*
 * Mecanismo de sincronización elegido: Semaphore con 'capacidad' permisos y equidad (fair = true).
 * Justificación: a diferencia de EntornoProduccion (exclusión mutua de 1 solo hilo), el entorno
 * de pruebas admite hasta N despliegues/pruebas concurrentes simultáneos ('capacidad' plazas),
 * bloqueando a los hilos adicionales cuando no hay plazas libres y liberando el permiso al salir.
 * Con 'fair = true' se evita la inanición de los equipos que esperan turno.
 */
public class EntornoPruebas {

    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String direccion;
    private final int capacidad;
    private final Semaphore plazas;

    public EntornoPruebas(String direccion, int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad del entorno de pruebas debe ser mayor que 0.");
        }
        this.direccion = direccion;
        this.capacidad = capacidad;
        // Crea el semaforo con la capacidad del entorno de pruebas
        this.plazas = new Semaphore(capacidad, true);
    }

    // Ejecuta las pruebas del equipo
    public long ejecutarPruebas(String equipoId, int duracionMs) {
    	// Mide en milisegundos el inicio de la ejecución
        long inicioEsperaMs = System.currentTimeMillis();
        boolean permisoAdquirido = false;
        try {
        	// Intenta adquirir un espacio del semaforo
            this.plazas.acquire();
            permisoAdquirido = true;

            // Registra la hora a la que empieza
            LocalDateTime horaEntrada = LocalDateTime.now();
            System.out.println("[" + horaEntrada.format(HORA_FMT) + "] El equipo "+ equipoId + " entra en " + this.direccion);

            // Duerme el hilo la cantidad de tiempo que dura en hacer el despliegue
            dormirMs(duracionMs);

            // Cuando termina, registra la hora de salida
            LocalDateTime horaSalida = LocalDateTime.now();
            System.out.println("[" + horaSalida.format(HORA_FMT) + "] El equipo "+ equipoId + " sale de " + this.direccion);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } finally {
        	// Si es true: lo libera
            if (permisoAdquirido) {
                this.plazas.release();
            }
        }
        // Mide en milisegundos el final de la ejecución
        long finMs = System.currentTimeMillis();
        // La diferencia de tiempo entre el inicio y el final
        long tiempoTotalMs = finMs - inicioEsperaMs;
        return tiempoTotalMs;
    }

    // Funcion para dormir el proceso
    private void dormirMs(int ms) {
        if (ms > 0) {
            try {
            	// Hace dormir el proceso
                Thread.sleep(ms);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public String getDireccion() {
        return this.direccion;
    }

    public int getCapacidad() {
        return this.capacidad;
    }
}
