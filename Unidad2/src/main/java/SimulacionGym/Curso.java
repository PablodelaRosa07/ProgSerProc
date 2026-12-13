package SimulacionGym;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class Curso {

    private String nombre;
    private int plazasTotales;
    private LocalDateTime fechaHora;
    private Semaphore semaforoPlazas;
    private Semaphore semaforoLista;
    private List reservasConfirmadas;
    private int plazasReservadas;

    public Curso(String nombre, int plazasTotales, LocalDateTime fechaHora) {
        this.nombre = nombre;
        this.plazasTotales = plazasTotales;
        this.fechaHora = fechaHora;
        this.semaforoPlazas = new Semaphore(plazasTotales, true);
        this.semaforoLista = new Semaphore(1, true);
        this.reservasConfirmadas = new ArrayList();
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

    public boolean intentarReservar(String idCliente) {
        boolean confirmada = false;
        boolean tienePermiso = semaforoPlazas.tryAcquire();

        if (tienePermiso) {
            try {
                semaforoLista.acquire();
                Reserva nuevaReserva = new Reserva(idCliente, this);  // This hace referencia al objeto actual Curso
                nuevaReserva.confirmarFechaReserva(LocalDateTime.now());
                reservasConfirmadas.add(nuevaReserva);
                plazasReservadas = plazasReservadas + 1;
                confirmada = true;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                semaforoLista.release();
            }
        }

        return confirmada;
    }

    public boolean intentarReservarAFuturo(String idCliente) {
        boolean confirmada = false;
        LocalDateTime ahora = LocalDateTime.now();

        if (ahora.isBefore(this.fechaHora)) {
            confirmada = intentarReservar(idCliente);
        }

        return confirmada;
    }

    public void liberarPlazasTrasActividad() {
        try {
            semaforoLista.acquire();
            int cantidadALiberar = plazasReservadas;
            if (cantidadALiberar > 0) {
                semaforoPlazas.release(cantidadALiberar);
                reservasConfirmadas.clear();
                plazasReservadas = 0;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            semaforoLista.release();
        }
    }

    public List getReservasConfirmadas() {
        List copia = new ArrayList();

        try {
            semaforoLista.acquire();
            int indice = 0;
            while (indice < reservasConfirmadas.size()) {
                copia.add(reservasConfirmadas.get(indice));
                indice = indice + 1;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            semaforoLista.release();
        }

        return copia;
    }
}