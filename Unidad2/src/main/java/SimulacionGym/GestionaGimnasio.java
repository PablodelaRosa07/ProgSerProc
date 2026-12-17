package SimulacionGym;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GestionaGimnasio {

    public static void main(String[] args) {
        GestionaGimnasio gestiona = new GestionaGimnasio();

        // Para probar el Apartado 2 con fecha futura, puedes usar una fecha posterior a la actual
        LocalDateTime fechaCrossfit = gestiona.getFecha("2026-12-20 20:30");
        LocalDateTime fechaTonificacion = gestiona.getFecha("2026-12-20 18:30");

        // Nombre de la actividad, plazas disponibles, fecha a la que se hace
        Curso crossfit = new Curso("crossfit", 12, fechaCrossfit);
        Curso tonificacion = new Curso("tonificacion", 20, fechaTonificacion);

        // Crea una lista de cursos y añades los 2
        List cursos = new ArrayList();
        cursos.add(tonificacion);
        cursos.add(crossfit);

        // Cantidad de clientes que hay en el gimnasio
        int totalClientes = 30;
        boolean usarReservaAFuturo = true;

        // Llama a la funcion que se encarga de ejecutar los procesos
        gestiona.ejecutarReservasParalelas(cursos, totalClientes, usarReservaAFuturo);
        // Muestra las reservas confirmadas
        gestiona.mostrarReservasConfirmadas(cursos);

        Liberador liberadorTonificacion = new Liberador(tonificacion, 30);
        Liberador liberadorCrossfit = new Liberador(crossfit, 30);
        liberadorTonificacion.start();
        liberadorCrossfit.start();
    }

    // Hace las reservas de forma paralela
    private void ejecutarReservasParalelas(List cursos, int totalClientes, boolean usarReservaAFuturo) {
    	// Crea una lista de hilos
        List hilos = new ArrayList();

        int iCurso = 0;
        // Se puede hacer con un for tambien
        while (iCurso < cursos.size()) {
            Curso cursoActual = (Curso) cursos.get(iCurso);
            int iCliente = 0;
            while (iCliente < totalClientes) {
                String idCliente = "cliente" + iCliente;
                // Crea un hilo de reserva y lo añade a la lista
                HiloReserva hilo = new HiloReserva(idCliente, cursoActual, usarReservaAFuturo);
                hilos.add(hilo);
                // Inicia el hilo
                hilo.start();
                iCliente = iCliente + 1;
            }
            iCurso = iCurso + 1;
        }

        int iHilo = 0;
        while (iHilo < hilos.size()) {
        	// Crea el proceso del hilo
            Thread hiloActual = (Thread) hilos.get(iHilo);
            try {
            	// Espera a que termine
                hiloActual.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            iHilo = iHilo + 1;
        }
    }

    // Muestra las reservas confirmadas
    private void mostrarReservasConfirmadas(List<Curso> cursos) {
        // Recorre la lista de cursos (son 2)
        for (int i = 0; i < cursos.size(); i++) {
            Curso cursoActual = cursos.get(i);
            // Crea una lista para obtener las reservas confirmadas del curso actual
            List<Reserva> reservas = cursoActual.getReservasConfirmadas();
            // Recorre la lista de reservas de ese curso
            for (int j = 0; j < reservas.size(); j++) {
            	// La reserva actual es la que está recorriendo
                Reserva reservaActual = reservas.get(j);
                System.out.println("El cliente " + reservaActual.getIdCliente()+ " tiene reserva para el curso: " + reservaActual.getCurso().getNombre());
            }
        }
    }

    // Obtiene la fecha y el formato
    private LocalDateTime getFecha(String cadenaFecha) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime fechaHora = LocalDateTime.parse(cadenaFecha, formato);
        return fechaHora;
    }
}