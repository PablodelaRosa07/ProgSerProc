package AntiguaSimulacionEvaluable;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class GeneraNSSFichero {

    public static void main(String[] args) {
        GeneraNSSFichero generaNSSFichero = new GeneraNSSFichero();
        if (args == null || args.length == 0 || args[0].trim().isEmpty()) {
            System.err.println("Debe proporcionar el nombre del fichero como argumento.");
        } else {
            String nombreFichero = args[0].trim();

            try {
                int[] resultados = generaNSSFichero.crearFichero(nombreFichero);
                int contadorNSS = resultados[0];
                int contadorTotal = resultados[1];

                // Imprime únicamente los dos números separados por espacio para que el padre los lea
                System.out.println(contadorNSS + " " + contadorTotal);
            } catch (IOException e) {
                System.err.println("Error al procesar el fichero: " + e.getMessage());
            }
        }
    }

    // Crea un fichero con las lineas del txt filtradas
    public int[] crearFichero(String nombreFichero) throws IOException {
        int contadorNSS = 0;
        int contadorTotal = 0;

        try (
        		// Lee y escribe por linea
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(nombreFichero)));
            BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("src/main/resources/Psp/NSSs.txt")))
        ) {
        	// la linea es leida 
            String linea = br.readLine();
            while (linea != null) {
            	// Suma 1 al contador total
                contadorTotal++;
                // Si la linea empieza por AN (para filtrar por numero de ss y no dni)
                if (linea.trim().startsWith("AN")) {
                	// Contador personal para nss
                    contadorNSS++;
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
        resultados[0] = contadorNSS;
        resultados[1] = contadorTotal;
        // Returneas la tabla
        return resultados;
    }
}