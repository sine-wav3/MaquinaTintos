package ui;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import modelo.MaquinaMealy;
import modelo.MaquinaTintos;

/**
 * Interfaz de consola. Cada texto que el usuario puede escribir (un símbolo de
 * entrada o un comando) se asocia a una acción en un Map: así NO hace falta un
 * switch ni una cadena de if para saber qué hacer.
 */
public class MenuTintos {

    private final Consola consola = new Consola();
    private final MaquinaMealy maquina = MaquinaTintos.crear();
    private final Map<String, Runnable> comandos = new LinkedHashMap<>();

    public MenuTintos() {
        // Un comando por cada símbolo de entrada (x, 100, ..., y), ligado a su columna.
        for (int c = 0; c < MaquinaTintos.ENTRADAS.length; c++) {
            final int columna = c; // copia final: las lambdas exigen variables que no cambian
            comandos.put(MaquinaTintos.ENTRADAS[c], () -> introducir(columna));
        }
        comandos.put("def", this::mostrarDefinicion);
        comandos.put("tabla", this::mostrarTabla);
        comandos.put("salir", this::salir);
    }

    public void iniciar() {
        mostrarAyuda();
        mostrarEstado();
        while (true) {
            String texto = consola.leerLinea("\nEntrada> ").toLowerCase();
            // Si el texto no es un comando conocido, getOrDefault entrega la acción
            // "entrada inválida": búsqueda en tabla, sin if.
            comandos.getOrDefault(texto, this::entradaInvalida).run();
        }
    }

    private void introducir(int columna) {
        MaquinaMealy.Salida salida = maquina.procesar(columna);
        System.out.println("Salida g = " + salida.simbolo() + "  (" + salida.descripcion() + ")");
        mostrarEstado();
    }

    private void mostrarEstado() {
        int e = maquina.estadoActual();
        System.out.println("Estado actual: " + maquina.nombreEstado(e)
                + "  (saldo acumulado $" + e * MaquinaTintos.PASO + ")");
    }

    private void mostrarAyuda() {
        System.out.println("=== MAQUINA EXPENDEDORA DE TINTOS ($" + MaquinaTintos.PRECIO + ") ===");
        System.out.println("Monedas: 100, 200, 500, 1000 | Billetes: 2000, 5000, 10000");
        System.out.println("x = no introducir nada | y = botón de obtener tinto");
        System.out.println("def = definición de la máquina | tabla = tabla de f y g | salir");
    }

    private void mostrarDefinicion() {
        System.out.println("\nM = (S, I, O, f, g, s0)");
        System.out.println("S  = {s0, ..., s" + (maquina.numEstados() - 1) + "}  ("
                + maquina.numEstados() + " estados; sk = saldo de $100*k)");
        System.out.println("s0 = estado inicial (saldo $0)");
        System.out.println("I  = {" + String.join(", ", maquina.simbolosEntrada()) + "}");
        System.out.println("O  = {" + maquina.salidas().stream()
                .map(MaquinaMealy.Salida::simbolo)
                .collect(Collectors.joining(", ")) + "}");
        System.out.println("|O| = " + maquina.salidas().size() + " símbolos de salida");
    }

    // Se separa con tabulaciones para poder copiar y pegar la tabla en Excel o Word.
    private void mostrarTabla() {
        List<String> entradas = maquina.simbolosEntrada();
        System.out.println("\nCada celda = siguienteEstado/salida (separado por tabulaciones)");
        System.out.println("Estado\t" + String.join("\t", entradas));
        for (int e = 0; e < maquina.numEstados(); e++) {
            StringBuilder fila = new StringBuilder(maquina.nombreEstado(e));
            for (int c = 0; c < entradas.size(); c++) {
                fila.append('\t').append(maquina.celda(e, c));
            }
            System.out.println(fila);
        }
    }

    private void entradaInvalida() {
        System.out.println("Entrada no válida. Use: x, 100, 200, 500, 1000, 2000, 5000, 10000, y, "
                + "def, tabla o salir.");
    }

    private void salir() {
        System.out.println("¡Hasta pronto!");
        System.exit(0);
    }
}