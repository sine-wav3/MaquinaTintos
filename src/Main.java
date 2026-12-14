import ui.MenuTintos;

// Punto de entrada del programa: Java busca un método con exactamente esta forma
// Se mantiene mínimo a propósito: toda la lógica vive en otras clases y Main solo
// arranca el menú. Este archivo está en la raíz de src (sin package), por eso necesita
// importar la clase MenuTintos, que está en el paquete ui.
// El parámetro args no se usa
public class Main {
    public static void main(String[] args) {
        new MenuTintos().iniciar();
    }
}
