package ui;

import java.util.Scanner;

// pequeño envoltorio de scanner para leer texto por consola.
// centraliza la lectura para que MenuTinto no tenga detalles de Scanner
// y permite cambiar la fuente de entrada en un solo lugar
public class Consola {

    private final Scanner scanner = new Scanner(System.in);

    // un unico scanner para todo el programa ya que crear varios sobre System.in
    // puede perder datos que ya se hayan leido en el bufer mientras que System.in
    // es el teclado (entrada estandar) final porque el scanner nunca se reasigna
    public String leerLinea(String mensaje) {
        // print (y no println) para que lo que escriba el usuario quede al lado del mensaje
        System.out.print(mensaje);

        // nextLine lee la línea completa hasta el Enter; trim quita espacios al inicio y al
        // final, así "  2000 " se entiende igual que "2000" si la entrada se cierra (por
        // ejemplo con Ctrl+D), nextLine lanza una excepción: es normal en un programa de consola.
        return scanner.nextLine().trim();
    }
}