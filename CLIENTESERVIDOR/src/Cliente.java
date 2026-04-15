import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Cliente {
    public static void main(String[] args) {
        String host = "localhost";
        int puerto = 5001;

        try (Socket socket = new Socket(host, puerto);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado al servidor.");
            System.out.println("Escribe tus mensajes. (Escribe 'SALIR' para cortar la comunicación).");
            System.out.println("Para probar cálculos envía algo como: *RESOLVE \"45*23/54+234\"");

            while (true) {
                System.out.print("Tú: ");
                String mensaje = scanner.nextLine();

                // Enviamos el mensaje al servidor
                salida.println(mensaje);

                // Leemos y mostramos la respuesta del servidor
                String respuesta = entrada.readLine();
                if (respuesta != null) {
                    System.out.println("Servidor responde: " + respuesta);
                }

                // Si mandamos SALIR, cortamos el bucle del lado del cliente
                if (mensaje.equalsIgnoreCase("SALIR")) {
                    break;
                }
            }
            System.out.println("Comunicación finalizada.");

        } catch (IOException e) {
            System.out.println("No se pudo conectar al servidor. Asegúrate de iniciar primero la clase Servidor.");
        }
    }
}
