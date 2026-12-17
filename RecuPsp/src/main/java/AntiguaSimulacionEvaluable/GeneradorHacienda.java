package AntiguaSimulacionEvaluable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GeneradorHacienda {

    public static void main(String[] args) {
        String ficheroEntrada = "";
        boolean ficheroValido = false;

        if (args != null && args.length > 0 && args[0] != null && !args[0].trim().isEmpty()) {
            ficheroEntrada = args[0].trim();
            ficheroValido = true;
        } else {
            Scanner teclado = new Scanner(System.in);
            System.out.print("Introduce la ruta del fichero de entrada (por ejemplo, datos.txt): ");
            if (teclado.hasNextLine()) {
                ficheroEntrada = teclado.nextLine().trim();
                if (!ficheroEntrada.isEmpty()) {
                    ficheroValido = true;
                }
            }
        }

        if (ficheroValido) {
            GeneradorHacienda generador = new GeneradorHacienda();
            boolean compilado = generador.compila();
            if (compilado) {
                generador.ejecuta(ficheroEntrada);
            }
        } else {
            System.out.println("Por favor, introduce una ruta de fichero válida.");
        }
    }

    public boolean compila() {
        boolean compilacionCorrecta = false;

        try {
            // Compila el subproceso de NSS guardando los .class respetando el paquete en "."
            ProcessBuilder pbNSS = new ProcessBuilder(
                "javac",
                "-d", ".",
                "src/main/java/AntiguaSimulacionEvaluable/GeneraNSSFichero.java"
            );
         // Inicia el proceso
            Process procesoNSS = pbNSS.start();
            // Pausa o bloquea al hilo actual del padre hasta que el subproceso procesoNSS termine su ejecución
            int codigoNSS = procesoNSS.waitFor();

            // Compila el subproceso de DNI guardando los .class respetando el paquete en "."
            ProcessBuilder pbDNI = new ProcessBuilder(
                "javac",
                "-d", ".",
                "src/main/java/AntiguaSimulacionEvaluable/GeneraDNIFichero.java"
            );
            // Inicia el proceso
            Process procesoDNI = pbDNI.start();
            // Pausa o bloquea al hilo actual del padre hasta que el subproceso procesoDNI termine su ejecución
            int codigoDNI = procesoDNI.waitFor();

            if (codigoNSS == 0 && codigoDNI == 0) {
                System.out.println("Clases compiladas con éxito.");
                compilacionCorrecta = true;
            } else {
                System.out.println("Error durante la compilación. Revisa el código de las clases hijas.");
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Error al intentar compilar: " + e.getMessage());
        }

        return compilacionCorrecta;
    }

    public void ejecuta(String ficheroEntrada) {
    	// Hace una tabla con el nombre de todas las clases hijas
        String[] clasesHijas = {
            "AntiguaSimulacionEvaluable.GeneraNSSFichero",
            "AntiguaSimulacionEvaluable.GeneraDNIFichero"
        };
        // Crea la tabla de etiquetas
        String[] etiquetas = {"NSS", "DNI"};
        // Crea una lista de procesos
        List<Process> procesos = new ArrayList<>();

        try {
            // 1. Lanza ambos subprocesos en paralelo antes de esperar o leer sus salidas
        	// Recorre la tabla
            for (int i = 0; i < clasesHijas.length; i++) {
            	// Hace un process builder por cada una
                ProcessBuilder pb = new ProcessBuilder(
                    "java",
                    "-cp", ".",
                    clasesHijas[i],
                    ficheroEntrada
                );
                // Inicia el proceso
                Process proceso = pb.start();
                // Lo añade a la lista de procesos
                procesos.add(proceso);
                System.out.println("Subproceso lanzado para: " + etiquetas[i]);
            }

            System.out.println("Esperando a que todos los subprocesos finalicen.");

            // 2. Lee la salida de cada subproceso y espera a que termine
            // Recorre la lista de procesos
            for (int i = 0; i < procesos.size(); i++) {
                Process proceso = procesos.get(i);
                String ultimaLinea = null;

                // Lee la linea entera del proceso
                try (BufferedReader br = new BufferedReader(new InputStreamReader(proceso.getInputStream()))) {
                	// Lee la linea
                    String linea = br.readLine();
                    while (linea != null) {
                        String lineaLimpia = linea.trim();
                        if (!lineaLimpia.isEmpty()) {
                            ultimaLinea = lineaLimpia;
                        }
                        linea = br.readLine();
                    }
                }
                // Devuelve 0 si ha terminado el proceso
                int codigoSalida = proceso.waitFor();

                if (codigoSalida == 0 && ultimaLinea != null) {
                    mostrarResultado(etiquetas[i], ultimaLinea);
                } else {
                    System.out.println("El subproceso de " + etiquetas[i] + " no finalizó correctamente.");
                }
            }

            System.out.println("Todos los subprocesos han terminado correctamente.");

        } catch (IOException | InterruptedException e) {
            System.out.println("Ocurrió un error durante la ejecución de los subprocesos: " + e.getMessage());
        }
    }

    // Este método private void mostrarResultado(String etiqueta, String lineaDatos), 
    // toma la línea de texto que envía un subproceso hijo (por ejemplo "10 18"), 
    // comprueba que tenga el formato esperado, convierte los números a enteros, 
    // calcula el porcentaje y muestra el resumen por pantalla.
    private void mostrarResultado(String etiqueta, String lineaDatos) {
    	// Usar "\\s+" en vez de " " evita que se generen elementos vacíos "" si entre ambos números hay más de un espacio o un tabulador
        String[] partes = lineaDatos.split("\\s+");
        if (partes.length >= 2) {
            try {
            	// Parsea 
                int coincidencia = Integer.parseInt(partes[0]);
                int lineasTotales = Integer.parseInt(partes[1]);
                double porcentaje = 0.0;

                if (lineasTotales > 0) {
                    porcentaje = ((double) coincidencia / lineasTotales) * 100.0;
                }

                System.out.println("Resultados (" + etiqueta + ")");
                System.out.println("Líneas con " + etiqueta + ": " + coincidencia);
                System.out.println("Líneas totales procesadas: " + lineasTotales);
                
                // Hace el porcentaje y redondea
                double porcentajeRedondeado = Math.round(porcentaje * 100.0) / 100.0;
                System.out.println("Porcentaje de personas con " + etiqueta + ": " + porcentajeRedondeado + "%");
            } catch (NumberFormatException e) {
                System.out.println("No se pudieron interpretar los números recibidos para " + etiqueta + ": " + lineaDatos);
            }
        } else {
            System.out.println("Salida inesperada del subproceso " + etiqueta + ": " + lineaDatos);
        }
    }
}