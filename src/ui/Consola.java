package ui;

import java.util.Scanner;

public class Consola {

    private final Scanner scanner = new Scanner(System.in);

    public String leerLinea(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }
}