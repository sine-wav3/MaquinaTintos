package modelo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Construye la máquina del tinto: llena las tablas f y g con aritmética y
 * ciclos, sin if/else ni switch.
 */
public final class MaquinaTintos {

    public static final int PRECIO = 3500;
    public static final int PASO = 100;                       // cada estado = $100
    public static final int NUM_ESTADOS = PRECIO / PASO + 1;  // s0 ... s35 = 36

    // Entradas I. El orden define las columnas de las tablas.
    public static final String[] ENTRADAS =
            {"x", "100", "200", "500", "1000", "2000", "5000", "10000", "y"};

    // Valor en pesos de cada columna de dinero. 'x' (no introducir nada) vale 0,
    // así que se trata como cualquier otra entrada de dinero.
    private static final int[] VALORES = {0, 100, 200, 500, 1000, 2000, 5000, 10000};

    private static final int COL_Y = VALORES.length;  // última columna: botón 'y'
    private static final int SALIDA_NADA = 0;         // posición de "0" en O
    private static final int SALIDA_TINTO = 1;        // posición de "Tinto" en O

    private MaquinaTintos() {
    }

    // Saldo total si desde el estado k se introduce la entrada de la columna c.
    private static int total(int k, int c) {
        return k * PASO + VALORES[c];
    }

    // Devuelta = lo que sobra por encima del precio; max(..., 0) la deja en 0
    // cuando todavía no se alcanza el precio.
    private static int devuelta(int k, int c) {
        return Math.max(total(k, c) - PRECIO, 0);
    }

    public static MaquinaMealy crear() {
        // ---- Conjunto O: se recolectan las devueltas posibles (sin repetir, ordenadas)
        TreeSet<Integer> devueltas = new TreeSet<>();
        for (int k = 0; k < NUM_ESTADOS; k++) {
            for (int c = 0; c < VALORES.length; c++) {
                devueltas.add(devuelta(k, c));
            }
        }

        List<MaquinaMealy.Salida> salidas = new ArrayList<>();
        salidas.add(new MaquinaMealy.Salida("0", "No se entrega nada"));
        salidas.add(new MaquinaMealy.Salida("Tinto", "Se entrega el tinto"));

        // Mapa "valor de devuelta -> posición en O". La devuelta 0 es "no entrega nada".
        Map<Integer, Integer> indiceDevuelta = new HashMap<>();
        indiceDevuelta.put(0, SALIDA_NADA);
        // tailSet(1) = solo los elementos >= 1, o sea las devueltas positivas
        // (así se descarta el 0 sin necesidad de un if).
        for (int d : devueltas.tailSet(1)) {
            indiceDevuelta.put(d, salidas.size());
            salidas.add(new MaquinaMealy.Salida(String.valueOf(d), "Devuelta de $" + d));
        }

        // ---- Tablas f y g
        int[][] f = new int[NUM_ESTADOS][ENTRADAS.length];
        int[][] g = new int[NUM_ESTADOS][ENTRADAS.length];

        // Columnas de dinero (incluye 'x'): si el total supera $3500, el estado se
        // queda en s35 (min) y la salida es la devuelta.
        for (int k = 0; k < NUM_ESTADOS; k++) {
            for (int c = 0; c < VALORES.length; c++) {
                f[k][c] = Math.min(total(k, c) / PASO, NUM_ESTADOS - 1);
                g[k][c] = indiceDevuelta.get(devuelta(k, c));
            }
        }

        // Columna 'y' con saldo insuficiente (s0..s34): no pasa nada.
        for (int k = 0; k < NUM_ESTADOS - 1; k++) {
            f[k][COL_Y] = k;
            g[k][COL_Y] = SALIDA_NADA;
        }
        // Columna 'y' en s35: se entrega el tinto y se vuelve a s0.
        int ultimo = NUM_ESTADOS - 1;
        f[ultimo][COL_Y] = 0;
        g[ultimo][COL_Y] = SALIDA_TINTO;

        // ---- Nombres de estados: s0, s1, ..., s35
        String[] nombres = new String[NUM_ESTADOS];
        for (int k = 0; k < NUM_ESTADOS; k++) {
            nombres[k] = "s" + k;
        }

        return new MaquinaMealy(nombres, ENTRADAS, salidas, f, g, 0);
    }
}