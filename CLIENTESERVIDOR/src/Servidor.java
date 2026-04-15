import java.io.*;
import java.net.*;

public class Servidor {
    public static void main(String[] args) {
        int puerto = 5001;

        try (ServerSocket serverSocket = new ServerSocket(puerto)) {
            System.out.println("Servidor iniciado. Esperando conexión en el puerto " + puerto + "...");

            // El servidor se queda esperando hasta que un cliente se conecte
            Socket socketCliente = serverSocket.accept();
            System.out.println("¡Cliente conectado! IP: " + socketCliente.getInetAddress());

            BufferedReader entrada = new BufferedReader(new InputStreamReader(socketCliente.getInputStream()));
            PrintWriter salida = new PrintWriter(socketCliente.getOutputStream(), true);

            String mensajeRecibido;
            // Bucle para leer los mensajes del cliente
            while ((mensajeRecibido = entrada.readLine()) != null) {
                // Cumplimos la consigna: loguear todo en consola
                System.out.println("Log Servidor - Recibido: " + mensajeRecibido);

                // Condición de salida
                if (mensajeRecibido.equalsIgnoreCase("SALIR")) {
                    System.out.println("El cliente ha cerrado la conexión.");
                    salida.println("Desconectado. ¡Nos vemos!");
                    break;
                }

                // Condición para resolver ecuaciones
                if (mensajeRecibido.startsWith("*RESOLVE ")) {
                    // Limpiamos el string para dejar solo los números y operadores
                    String operacion = mensajeRecibido.replace("*RESOLVE ", "").replace("\"", "").trim();
                    try {
                        double resultado = evaluarMatematica(operacion);
                        salida.println("El resultado es: " + resultado);
                    } catch (Exception e) {
                        salida.println("Error al resolver la ecuación. Verifica el formato.");
                    }
                } else {
                    // Respuesta por defecto tipo chat
                    salida.println("Recibido el mensaje: " + mensajeRecibido);
                }
            }
            socketCliente.close();
            System.out.println("Servidor apagado.");

        } catch (IOException e) {
            System.out.println("Error en el servidor: " + e.getMessage());
        }
    }

    // Evaluador matemático simple sin librerías externas (soporta +, -, *, /)
    public static double evaluarMatematica(final String str) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Inesperado: " + (char)ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm(); // suma
                    else if (eat('-')) x -= parseTerm(); // resta
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if      (eat('*')) x *= parseFactor(); // multiplicacion
                    else if (eat('/')) x /= parseFactor(); // division
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor(); // mas unario
                if (eat('-')) return -parseFactor(); // menos unario
                double x;
                int startPos = this.pos;
                if (eat('(')) { // parentesis
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') { // numeros
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Inesperado: " + (char)ch);
                }
                return x;
            }
        }.parse();
    }
}