package SimulacionExamenUltimo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * Mecanismo de sincronización elegido: monitor intrínseco ('synchronized') sobre la instancia
 * de EntornoProduccion.
 * Justificación: el entorno de producción es un recurso de acceso exclusivo (solo 1 despliegue
 * a la vez). Al sincronizar desplegar(Despliegue d), se garantiza que ningún otro hilo entre
 * mientras se asigna el número de versión correlativo (v1, v2, ...), se marca 'inicio', se
 * ejecuta el despliegue y se marca 'fin', evitando versiones duplicadas, huecos o despliegues
 * solapados que corromperían la versión publicada.
 */
public class EntornoProduccion {

	// Formato de la hora
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String direccion;
    private int ultimaVersion;
    // Lista de despliegue historial
    private final List<Despliegue> historial;

    public EntornoProduccion(String direccion) {
        this.direccion = direccion;
        // La version empieza con 0
        this.ultimaVersion = 0;
        this.historial = new ArrayList<>();
    }

    // Sincroniza para que solo haya 1 a la vez
    public synchronized void desplegar(Despliegue d) {
    	// Si el despliegue no es nulo
        if (d != null) {
        	// La hora de inicio es ahora
            LocalDateTime horaInicio = LocalDateTime.now();
            // La version incrementa
            int nuevaVersion = this.ultimaVersion + 1;
            this.ultimaVersion = nuevaVersion;

            System.out.println("[" + horaInicio.format(HORA_FMT) + "] El equipo "+ d.getEquipoId() + " empieza a desplegar en " + this.direccion);

            // Duerme la cantidad de tiempo que tarda en desplegarse
            dormirMs(d.getDuracionMs());

            // Hora de cuando termina
            LocalDateTime horaFin = LocalDateTime.now();
            // Registra la ejecucion
            d.registrarEjecucion(nuevaVersion, horaInicio, horaFin);
            // Lo añade al historial
            this.historial.add(d);

            System.out.println("[" + horaFin.format(HORA_FMT) + "] El equipo "+ d.getEquipoId() + " termina. Versión desplegada: v" + nuevaVersion);
        }
    }

    // El proceso duerme los ms que se les pase por parametro
    private void dormirMs(int ms) {
        if (ms > 0) {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public String getDireccion() {
        return this.direccion;
    }

    public int getUltimaVersion() {
        return this.ultimaVersion;
    }

    // Obtiene la lista del historial
    public synchronized List<Despliegue> getHistorial() {
        List<Despliegue> copia = new ArrayList<>();
        for (Despliegue despliegue : this.historial) {
            copia.add(despliegue);
        }
        return copia;
    }
}
