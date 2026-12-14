package modelo;

import java.util.List;

/**
 * Máquina de estados finita de tipo Mealy: la salida depende del estado actual
 * Y de la entrada. No contiene ninguna estructura de decisión: todo el
 * comportamiento está en las tablas de transición (f) y de salida (g).
 */
public class MaquinaMealy {

    /** Un elemento del conjunto de salidas O: símbolo corto y texto para el usuario. */
    public record Salida(String simbolo, String descripcion) {
    }

    private final String[] nombresEstados;
    private final String[] simbolosEntrada;
    private final List<Salida> salidas;      // el conjunto O
    private final int[][] transicion;        // f[estado][entrada] = siguiente estado
    private final int[][] indiceSalida;      // g[estado][entrada] = posición en 'salidas'
    private int estadoActual;

    public MaquinaMealy(String[] nombresEstados, String[] simbolosEntrada,
                        List<Salida> salidas, int[][] transicion,
                        int[][] indiceSalida, int estadoInicial) {
        this.nombresEstados = nombresEstados;
        this.simbolosEntrada = simbolosEntrada;
        this.salidas = salidas;
        this.transicion = transicion;
        this.indiceSalida = indiceSalida;
        this.estadoActual = estadoInicial;
    }

    /**
     * Procesa una entrada (índice de columna). Primero se lee la salida con el
     * estado ACTUAL y después se cambia de estado: el orden importa porque g
     * depende del estado de partida.
     */
    public Salida procesar(int entrada) {
        Salida resultado = salidas.get(indiceSalida[estadoActual][entrada]);
        estadoActual = transicion[estadoActual][entrada];
        return resultado;
    }

    public int estadoActual() {
        return estadoActual;
    }

    public int numEstados() {
        return nombresEstados.length;
    }

    public String nombreEstado(int estado) {
        return nombresEstados[estado];
    }

    public List<String> simbolosEntrada() {
        return List.of(simbolosEntrada);
    }

    public List<Salida> salidas() {
        return List.copyOf(salidas);
    }

    /** Celda de la tabla: "siguienteEstado/símboloDeSalida". */
    public String celda(int estado, int entrada) {
        return nombresEstados[transicion[estado][entrada]] + "/"
                + salidas.get(indiceSalida[estado][entrada]).simbolo();
    }
}