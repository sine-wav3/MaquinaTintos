package ui;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import modelo.MaquinaMealy;
import modelo.MaquinaTintos;

/**
 * Interfaz de consola. Cada texto que el usuario puede escribir (un símbolo de
 * entrada o un comando) se asocia a una acción en un map: así no hace falta un
 * switch ni una cadena de if para saber qué hacer
 */
public class MenuTintos {

    private final Consola consola = new Consola();

    // la maquina ya construida con sus tablas llenas vive durante toda la ejecucion
    // quien recuerda en que estado esta el cliente
    private final MaquinaMealy maquina = MaquinaTintos.crear();

    // diccionario que almacena texto escrito por el usuario -> accion a ejecutar
    // runnable es el bloque de codigo sin parametros ni resultado que se ejecuta con
    // run()
    // linkedhashmap conserva el orden en el que se agregaron la llaves (hashmal no lo hace)
    private final Map<String, Runnable> comandos = new LinkedHashMap<>();

    public MenuTintos() {
        // Un comando por cada símbolo de entrada (x, 100, ..., y), ligado a su columna.
        for (int c = 0; c < MaquinaTintos.ENTRADAS.length; c++) {
            // Copia final de c: una lambda (el "() -> ...") solo puede usar variables que no
            // cambien, y 'c' cambia en cada vuelta del ciclo. 
            // Con esta copia, cada acción recuerda SU propia columna
            final int columna = c; 
            comandos.put(MaquinaTintos.ENTRADAS[c], () -> introducir(columna));
        }
        // "this::mostrarDefinicion" es una referencia a un metodo 
        // equivale a la lambda "() -> mostrarDefinicion()" pero es mas corta
        comandos.put("def", this::mostrarDefinicion);
        comandos.put("tabla", this::mostrarTabla);
        comandos.put("salir", this::salir);
    }

    public void iniciar() {
        // esta estructura es repetitiva, mostrando solo un ciclo infinito 
        // hasta que el usuario escribe salir
        mostrarAyuda();
        mostrarEstado();
        while (true) {
            String texto = consola.leerLinea("\nEntrada> ").toLowerCase();
            // Si el texto no es un comando conocido, getOrDefault entrega la acción
            // "entrada inválida": búsqueda en tabla, sin if.
            comandos.getOrDefault(texto, this::entradaInvalida).run();
        }
    }

    // se ejecuta cuando el usuario escribe un simnbolo de entrada (dinero, "x" o "y")
    private void introducir(int columna) {
        // la mquina hace todo el trabajo
        // lee g con el estado acutal y pasa al nuevo estado
        MaquinaMealy.Salida salida = maquina.procesar(columna);
        System.out.println("Salida g = " + salida.simbolo() + "  (" + salida.descripcion() + ")");
        mostrarEstado();
    }

    private void mostrarEstado() {
        int e = maquina.estadoActual();
        // el estado sk representa un saldo de $100*k,
        // por eso e*paso da el saldo en pesos
        System.out.println("Estado actual: " + maquina.nombreEstado(e)
                + "  (saldo acumulado $" + e * MaquinaTintos.PASO + ")");
    }

    private void mostrarAyuda() {
        System.out.println("=== MAQUINA EXPENDEDORA DE TINTOS ($" + MaquinaTintos.PRECIO + ") ===");
        System.out.println("Monedas: 100, 200, 500, 1000 | Billetes: 2000, 5000, 10000");
        System.out.println("x = no introducir nada | y = botón de obtener tinto");
        System.out.println("def = definición de la máquina | tabla = tabla de f y g | salir");
    }

    // imprime la definicion forma M = (S, I, O, f, g, s0) con los datos
    // reales de la maquina construida
    // asi los conteos se calculan y no se escriben a mano
    private void mostrarDefinicion() {
        System.out.println("\nM = (S, I, O, f, g, s0)");
        // indice del ultimo estado
        System.out.println("S  = {s0, ..., s" + (maquina.numEstados() - 1) + "}  ("
                + maquina.numEstados() + " estados; sk = saldo de $100*k)");
        System.out.println("s0 = estado inicial (saldo $0)");
        //string.join une los elementos de una lista con un separado ","
        System.out.println("I  = {" + String.join(", ", maquina.simbolosEntrada()) + "}");
        
        // stream: recorre la lista de salidas, se queda solo con el simbolo de cada una
        // map y los une separados por coma (collectors.joining) 
        // reemplaza un ciclo con una variable acumuladora y evita la coma sobrante al final
        System.out.println("O  = {" + maquina.salidas().stream()
                .map(MaquinaMealy.Salida::simbolo)
                .collect(Collectors.joining(", ")) + "}");
        System.out.println("|O| = " + maquina.salidas().size() + " símbolos de salida");
    }

    // Se separa con tabulaciones para poder copiar y pegar la tabla en Excel o Word.
    private void mostrarTabla() {
        List<String> entradas = maquina.simbolosEntrada();
        System.out.println("\nCada celda = siguienteEstado/salida (separado por tabulaciones)");
        // fila de encabezado: "estado" y luego los simbolos de entrada
        System.out.println("Estado\t" + String.join("\t", entradas));
        for (int e = 0; e < maquina.numEstados(); e++) {
            // stringbuilder arma el texto de la fila pieza por pieza
            // que es mas eficiente que sumar strings dentro de un ciclo 
            // empieza con el nombre del estado
            StringBuilder fila = new StringBuilder(maquina.nombreEstado(e));
            for (int c = 0; c < entradas.size(); c++) {
                // agrega un caracter de tabulador (comillas simples = char)
                fila.append('\t').append(maquina.celda(e, c));
            }
            System.out.println(fila);
        }
    }

    // accion por defecto de getOrDefault se ejecuta con cualquier texto desconocido
    private void entradaInvalida() {
        System.out.println("Entrada no válida. Use: x, 100, 200, 500, 1000, 2000, 5000, 10000, y, "
                + "def, tabla o salir.");
    }

    private void salir() {
        System.out.println("¡Hasta pronto!");
        // termina el programa de inmediato. el 0 es el codigo de salida estandar
        // para decir "termino sin errores" Es necesario porque el ciclo de inciar 
        // es infinito y no tiene una condicion de parada propia
        System.exit(0);
    }
}