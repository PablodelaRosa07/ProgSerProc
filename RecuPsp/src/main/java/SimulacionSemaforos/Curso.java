package SimulacionSemaforos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class Curso {

    private String nombre;
    // Cantidad de plazas totales por curso, que despues se le pasa al semaforo
    private int plazasTotales;
    private LocalDateTime fechaHora;
    // Decide cuántos clientes pueden tener plaza a la vez y hace que los demás esperen si no hay huecos
    private Semaphore semaforoPlazas;
    // Protege las variables internas del curso que modifican o leen varios hilos a la vez, solo puede entrar uno a la vez.
    private Semaphore semaforoLista;
    private List reservasConfirmadas;
    private int plazasReservadas;

    public Curso(String nombre, int plazasTotales, LocalDateTime fechaHora) {
        this.nombre = nombre;
        this.plazasTotales = plazasTotales;
        this.fechaHora = fechaHora;
        // Pasas la cantidad de plazas que hay por curso
        this.semaforoPlazas = new Semaphore(plazasTotales, true);
        // Solo permite un hilo a la vez
        this.semaforoLista = new Semaphore(1, true);
        this.reservasConfirmadas = new ArrayList();
        // Se inicia las plazas reservadas en 0.
        this.plazasReservadas = 0;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPlazasTotales() {
        return plazasTotales;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    // Intentas reservar pasando el id del cliente
    public boolean intentarReservar(String idCliente) {
        boolean confirmada = false;
        // Comprueba si es true or false para ver si puede reservar (pregunta si hay hueco ahora mismo, el semaforo comprueba que no ha llegado a su tope, si es asi, hace un acquire)
        // semaforoPlazas.acquire() (bloqueante): si no hay hueco, detiene el hilo hasta que algún otro hilo haga release() y le ceda un permiso
        boolean tienePermiso = semaforoPlazas.tryAcquire();

        // Si es true
        if (tienePermiso) {
            try {
            	// El hilo pide el permiso único del semaforo que solo deja 1
                semaforoLista.acquire();
                // Crea la nueva reserva
                Reserva nuevaReserva = new Reserva(idCliente, this);  // This hace referencia al objeto actual Curso
                // La reserva se reserva con la hora actual
                nuevaReserva.confirmarFechaReserva(LocalDateTime.now());
                // Añades a la lista de reservas confirmadas una vez creada la reserva
                reservasConfirmadas.add(nuevaReserva);
                // Sumas 1 a las plazas reservadas
                plazasReservadas = plazasReservadas + 1;
                confirmada = true;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
            	// Libera el permiso para que otro pueda usarlo (ya que solo es 1)
                semaforoLista.release();
            }
        }

        return confirmada;
    }

    // Intenta reservar una plaza del futuro
    public boolean intentarReservarAFuturo(String idCliente) {
        boolean confirmada = false;
        // Obtiene la fecha de ahora
        LocalDateTime ahora = LocalDateTime.now();

        // Si la fecha de ahora es antes que la fecha a la que quiere hacer la reserva
        if (ahora.isBefore(this.fechaHora)) {
        	// Llama a la funcion para reservar
            confirmada = intentarReservar(idCliente);
        }

        return confirmada;
    }

    // Una vez terminada la actividad, libera las plazas.
    public void liberarPlazasTrasActividad() {
        try {
        	// Pide el permiso exclusivo de semaforoLista para que ningún otro hilo lea o modifique
            semaforoLista.acquire();
            // Obtiene cuantas plazas hay que liberar
            int cantidadALiberar = plazasReservadas;
            if (cantidadALiberar > 0) {
            	// Libera todas las plazas
                semaforoPlazas.release(cantidadALiberar);
                // Limpia la lista de reservas confirmadas
                reservasConfirmadas.clear();
                // Las pone otra vez a 0
                plazasReservadas = 0;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
        	// Libera el proceso unico
            semaforoLista.release();
        }
    }

    // Obtiene la lista de reservas confirmadas
    public List getReservasConfirmadas() {
    	// Hace una copia
        List copia = new ArrayList();

        try {
        	// Obtiene el unico proceso
            semaforoLista.acquire();
            int indice = 0;
            // Bucle para copiar la lista, podria hacerse con un for
            while (indice < reservasConfirmadas.size()) {
                copia.add(reservasConfirmadas.get(indice));
                indice = indice + 1;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
        	// Libera el proceso
            semaforoLista.release();
        }

        // Returnea la copia de la lista
        return copia;
    }
}