package SimulacionAmazon;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/*
 * Proceso hijo en cargado de filtrar los pedidos correspondientes a una provincia
 * y guardarlos en un fichero llamado Provincia.txt.
 */
public class Provincias {
	
	public static void main(String[] args) {
		// Instanciamos la clase para llamar a sus métodos
		Provincias provincias = new Provincias();
		// Fichero de entrada con los pedidos (por defecto pedidos.txt, o el pasado en args[0])
		String nombreFichero = "pedidos.txt";
		if (args != null && args.length > 0 && args[0] != null && !args[0].trim().isEmpty()) {
			nombreFichero = args[0].trim();
		}

		// Leemos el nombre de la provincia por consola / entrada estándar
		String provinciaEscrita = provincias.leerProvinciaPorConsola().trim();
		// Nombre del fichero de salida: nombreProvincia.txt (ej. Sevilla.txt)
		String ficheroSalida = provinciaEscrita + ".txt";

		// Comprobamos que se haya introducido una provincia válida
		boolean provinciaValida = !provinciaEscrita.isEmpty();

		if (provinciaValida) {
			try {
				// Genera el fichero de la provincia y devuelve cuántos pedidos hay
				int totalPedidos = provincias.generarFicheroProvincia(nombreFichero, ficheroSalida, provinciaEscrita);
				// Imprime la salida pedida en el apartado 3: Provincia : N
				System.out.println(provinciaEscrita + " : " + totalPedidos);
			} catch (IOException e) {
				System.err.println("Error al procesar el fichero: " + e.getMessage());
			}
		} else {
			System.err.println("No se ha introducido ninguna provincia por consola.");
		}
	}
    

    /*
     * Lee el fichero de pedidos, escribe en {@code ficheroSalida} las líneas
     * que pertenecen a {@code provincia} y devuelve el número de pedidos encontrados.
     *
     * @param ficheroEntrada ruta del fichero general de pedidos
     * @param ficheroSalida  ruta del fichero específico de la provincia
     * @param provincia      nombre de la provincia a filtrar
     * @return número total de líneas/pedidos encontrados para la provincia
     * @throws IOException si ocurre un error de lectura o escritura
     */
    
    // Pides al usuario que introduzca la provincia para hacer el txt
    public String leerProvinciaPorConsola() {
        String provinciaLeida = "";
        Scanner scanner = new Scanner(System.in);

        if (scanner.hasNextLine()) {
            provinciaLeida = scanner.nextLine();
        }

        scanner.close();
        return provinciaLeida;
    }
    
    // Genera el fichero de la provincia pasandole por parametro el fichero txt, donde tiene que crearse y con qué provincia.
    public int generarFicheroProvincia(String ficheroEntrada, String ficheroSalida, String provincia) throws IOException {
        int contadorPedidos = 0;
        String etiquetaProvincia = "#" + provincia.toLowerCase();

        // Lee por linea el txt / Escribe por linea en el txt nuevo
        try (BufferedReader br = new BufferedReader(new FileReader(ficheroEntrada));
             BufferedWriter bw = new BufferedWriter(new FileWriter("src/main/resources/FicherosCreados/" +ficheroSalida))) {

        	// Lee la linea en la que se encuentra
            String lineaActual = br.readLine();
            // Mientras que no sea nula
            while (lineaActual != null) {
                // Se ignora la cabecera si comienza por "Artículo"
                boolean esCabecera = lineaActual.startsWith("Artículo");
                // Si no es cabecera y contiene la etiqueta provincia (#Sevilla por ejemplo) = true
                boolean coincideProvincia = !esCabecera && lineaActual.toLowerCase().contains(etiquetaProvincia);

                // Si es true escribe una nueva linea en el fichero nuevo.
                if (coincideProvincia) {
                    bw.write(lineaActual);
                    // Crea una nueva linea para que no escriba en la misma.
                    bw.newLine();
                    // Sube el contador de pedidos
                    contadorPedidos = contadorPedidos + 1;
                }

                // Avance a la siguiente línea
                lineaActual = br.readLine();
            }
        }

        // Devuelve la cantidad de pedidos
        return contadorPedidos;
    }
}