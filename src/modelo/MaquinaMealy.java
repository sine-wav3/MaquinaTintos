package modelo;

import java.util.List;

/**
 * Máquina de estados finita de tipo Mealy: la salida depende del estado actual
 * Y de la entrada. No contiene ninguna estructura de decisión: todo el
 * comportamiento está en las tablas de transición (f) y de salida (g).
 * Este archivo corresponde a la definicion formal M = (S, I, O, f, g, s0)
 * S -> estados (arreglo nombreEstados)
 * I -> entradas (arreglo simbolosEntrada)
 * 0 -> salidas (lista salidas)
 * f -> transicion (tabla transicion)
 * g -> salida (tabla indiceSalida)
 * s0 -> estado inicial (parametro estadoInical del constructor)
 */

// IDEA CLAVE: dentro de la clase todo se maneja con numeros (que son indices)
// 1. un estado es un numero de fila (0 = s0, 1 = s1, ...)
// 2. una entrada es un numero de columna (0 = "x", 1 = "100")
// 3. una salida es una posicion dentro de la lista "salidas"
// asi, "que hacer" no se decide con if/switch, sino consultando
// posiciones en tablas
// esta clase no sabe nada de tintos ni de precios: sirve para cualquier maquina
// de Mealy. Las reglas del problema las pone la clase MaquinaTintos
public class MaquinaMealy {

    /** Un elemento del conjunto de salidas O: símbolo corto y texto para el usuario. */
    // un "record" es una clase inmutable compacta: Java genera solo el constructor
    // los metodos simbolo() y descripcion() y tambien equals, hashCode y toString
    // se usa un record porque una salida son solo dos datos que nunca cambio
    // simbolo -> texto corto que aparece en las tablas
    // descripcion -> frase para mostrarle al usuario
    public record Salida(String simbolo, String descripcion) {
    }

    // nombre de cada estado indexado por su numero
    // nombresEstado[3] = "s3"
    private final String[] nombresEstados;

    // texto de cada entrada, indexada por su columna
    // simbolosEntrada[5] = "2000"
    private final String[] simbolosEntrada;

    //El conjunto 0 completo. Cada salida se guarda una sola vez aqui 
    // la tabla g solo apunta a ellas por su posicion
    private final List<Salida> salidas;      

    // tabla f: transicion[estado][entrada] = numero del estado siguiente
    private final int[][] transicion; 
    
     // tabla f: indiceSalida[estado][entrada] = posicion de la salida en la lista "salidas"
    // guarda la posicion y no el objeto Salida para que la tabla sea solo de numeros 
    //pequeños y no repita las 88 salidas en cada una de sus 324 celdas
    private final int[][] indiceSalida; 
    
    //unico dato que cambia con el tiempo (por eso no es final): en que estado esta la
    // maquina ahora. todo lo demas se define una vez y no se modifica
    private int estadoActual;

    // constructo de la clase: solo guarda lo recibido, no valida nada por que las
    // tablas las construye MaquinaTintos que garantiza que esten completas y coherentes
    public MaquinaMealy(String[] nombresEstados, String[] simbolosEntrada,
                        List<Salida> salidas, int[][] transicion,
                        int[][] indiceSalida, int estadoInicial) {
        this.nombresEstados = nombresEstados;
        this.simbolosEntrada = simbolosEntrada;
        this.salidas = salidas;
        this.transicion = transicion;
        this.indiceSalida = indiceSalida;
        // la maquina arranca en el estado inicial s0 de la definicion formal
        this.estadoActual = estadoInicial;
    }

    /**
     * Procesa una entrada (índice de columna). Primero se lee la salida con el
     * estado ACTUAL y después se cambia de estado: el orden importa porque g
     * depende del estado de partida.
     * el orden de las dos lineas importa porque primero lee la salida g y despues
     * cambia de estado ya que depende del estado de partida. si se actualizara
     * estadoActual primero, la salida se calcularia con el estado equivocado
     * ejemplo: en s0 con la entrada 500, g da "1500" (se lee con s0) y recien 
     * despues el estado pasa a s35
     */
    public Salida procesar(int entrada) {
        // g(estadoActual, entrada): se busca la posicion 
        // en la tabla y luego el objeto
        Salida resultado = salidas.get(indiceSalida[estadoActual][entrada]);

        // f(estadoActual, entrada): se pasa al siguiente estado
        estadoActual = transicion[estadoActual][entrada];
        return resultado;
    }

    public int estadoActual() {
        return estadoActual;
    }

    // la cantidad de estados es simplemente el largo del arreglo de nombres
    public int numEstados() {
        return nombresEstados.length;
    }

    public String nombreEstado(int estado) {
        return nombresEstados[estado];
    }

    // List.of(arreglo) crea una lista inmodificable a partir del arreglo.
    // se devuelve una lista y no el arreglo para quien la use no pueda alterar
    // las entradas 
    public List<String> simbolosEntrada() {
        return List.of(simbolosEntrada);
    }

    // list.copyOf devuelve una copia inmodificable:
    // protege el conjunto O de cambios externos (por el mismo moyivo que la 
    // lista anterior)
    public List<Salida> salidas() {
        return List.copyOf(salidas);
    }

    /** Celda de la tabla: "siguienteEstado/símboloDeSalida". 
     * celda(0, 6) = "s35,1500" solo sirve para imprimer la tabla completa
     * no cambia el estado de la maquina
    */
    public String celda(int estado, int entrada) {
        return nombresEstados[transicion[estado][entrada]] + "/"
                + salidas.get(indiceSalida[estado][entrada]).simbolo();
    }
}