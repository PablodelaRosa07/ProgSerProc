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

        Curso crossfit = new Curso("crossfit", 12, fechaCrossfit);
        Curso tonificacion = new Curso("tonificacion", 20, fechaTonificacion);

        List cursos = new ArrayList();
        cursos.add(tonificacion);
        cursos.add(crossfit);

        int totalClientes = 30;
        boolean usarReservaAFuturo = true;

        gestiona.ejecutarReservasParalelas(cursos, totalClientes, usarReservaAFuturo);
        gestiona.mostrarReservasConfirmadas(cursos);

        Liberador liberadorTonificacion = new Liberador(tonificacion, 30);
        Liberador liberadorCrossfit = new Liberador(crossfit, 30);
        liberadorTonificacion.start();
        liberadorCrossfit.start();
    }

    private void ejecutarReservasParalelas(List cursos, int totalClientes, boolean usarReservaAFuturo) {
        List hilos = new ArrayList();

        int iCurso = 0;
        while (iCurso < cursos.size()) {
            Curso cursoActual = (Curso) cursos.get(iCurso);
            int iCliente = 0;
            while (iCliente < totalClientes) {
                String idCliente = "cliente" + iCliente;
                HiloReserva hilo = new HiloReserva(idCliente, cursoActual, usarReservaAFuturo);
                hilos.add(hilo);
                hilo.start();
                iCliente = iCliente + 1;
            }
            iCurso = iCurso + 1;
        }

        int iHilo = 0;
        while (iHilo < hilos.size()) {
            Thread hiloActual = (Thread) hilos.get(iHilo);
            try {
                hiloActual.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            iHilo = iHilo + 1;
        }
    }

    private void mostrarReservasConfirmadas(List cursos) {
        int iCurso = 0;
        while (iCurso < cursos.size()) {
            Curso cursoActual = (Curso) cursos.get(iCurso);
            List reservas = cursoActual.getReservasConfirmadas();
            int iReserva = 0;
            while (iReserva < reservas.size()) {
                Reserva reservaActual = (Reserva) reservas.get(iReserva);
                System.out.println(
                    "El cliente " + reservaActual.getIdCliente()
                    + " tiene reserva para el curso: " + reservaActual.getCurso().getNombre()
                );
                iReserva = iReserva + 1;
            }
            iCurso = iCurso + 1;
        }
    }

    private LocalDateTime getFecha(String cadenaFecha) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime fechaHora = LocalDateTime.parse(cadenaFecha, formato);
        return fechaHora;
    }
}