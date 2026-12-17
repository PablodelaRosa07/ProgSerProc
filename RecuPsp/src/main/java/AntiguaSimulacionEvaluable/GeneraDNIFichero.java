package AntiguaSimulacionEvaluable;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class GeneraDNIFichero {

    public static void main(String[] args) {
        GeneraDNIFichero generaDNIFichero = new GeneraDNIFichero();
        if (args == null || args.length == 0 || args[0].trim().isEmpty()) {
            System.err.println("Debe proporcionar el nombre del fichero como argumento.");
        } else {
            String nombreFichero = args[0].trim();

            try {
                int[] resultados = generaDNIFichero.crearFichero(nombreFichero);
                int contadorDNI = resultados[0];
                int contadorTotal = resultados[1];

                // Imprime únicamente los dos números separados por espacio para que el padre los lea
                System.out.println(contadorDNI + " " + contadorTotal);
            } catch (IOException e) {
                System.err.println("Error al procesar el fichero: " + e.getMessage());
            }
        }
    }

    // Crea un fichero con las lineas del txt filtradas
    public int[] crearFichero(String nombreFichero) throws IOException {
        int contadorDNI = 0;
        int contadorTotal = 0;

        try (
            // Lee y escribe por linea
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(nombreFichero)));
            BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("src/main/resources/Psp/DNIs.txt")))
        ) {
            // la linea es leida
            String linea = br.readLine();
            while (linea != null) {
                // Suma 1 al contador total
                contadorTotal++;
                // Si la linea no empieza por AN (para filtrar por dni/nie y no numero de ss)
                if (!linea.trim().startsWith("AN")) {
                    // Contador personal para dni
                    contadorDNI++;
                    // Escribe la linea en el fichero nuevo
                    bw.write(linea);
                    // Crea una nueva linea para que no escriba en la misma
                    bw.newLine();
                }
                // Lee la siguiente linea
                linea = br.readLine();
            }
        }

        // Crea una tabla de 2 espacios para guardar los contadores
        int[] resultados = new int[2];
        resultados[0] = contadorDNI;
        resultados[1] = contadorTotal;
        // Returneas la tabla
        return resultados;
    }
}