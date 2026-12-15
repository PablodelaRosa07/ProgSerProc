package PruebaServer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

	public static void main(String[] args) {
		int puerto = 6000;
		ServerSocket servidor = null;
		Socket clienteConectado = null;

		try {
			// 1. Abre el ServerSocket en el puerto indicado y espera un cliente
			servidor = new ServerSocket(puerto);
			System.out.println("Servidor escuchando en el puerto " + puerto);

			clienteConectado = servidor.accept();
			System.out.println("Cliente conectado desde: " + clienteConectado.getInetAddress());

			// 2. Configura los flujos para leer del cliente y responderle
			BufferedReader entrada = new BufferedReader(new InputStreamReader(clienteConectado.getInputStream()));
			PrintWriter salida = new PrintWriter(clienteConectado.getOutputStream(), true);

			// 3. Lee el mensaje enviado por el cliente y devuelve respuesta
			String mensaje = entrada.readLine();
			System.out.println("Cliente dice: " + mensaje);

			if (mensaje != null) {
				salida.println("Servidor recibió: " + mensaje.toUpperCase());
			}
		} catch (IOException e) {
			System.err.println("Error en el servidor: " + e.getMessage());
			e.printStackTrace();
		} finally {
			// 4. Cierra el socket del cliente y el ServerSocket para liberar el puerto
			try {
				if (clienteConectado != null) {
					clienteConectado.close();
				}
				if (servidor != null) {
					servidor.close();
				}
				System.out.println("Recursos cerrados y servidor finalizado.");
			} catch (IOException e) {
				System.err.println("Error al cerrar sockets: " + e.getMessage());
			}
		}
	}
}