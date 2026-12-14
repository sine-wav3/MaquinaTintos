package modelo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Construye la máquina del tinto: llena las tablas f y g con aritmética y
 * ciclos, sin if/else ni switch.
 * Aquin viven las reglas del problema (precio, monedas y billetas)
 * llena las tablas f y g usando solo aritmetica y ciclos
 * idea de diseño: cada estado representa un saldo
 * sk = saldo de $100*k, con k entre 0 y 35 -> s0 = $0, ... , s35 = $3.500
 */
public final class MaquinaTintos {

    public static final int PRECIO = 3500;

    // cada estado representa $100 mas que el anterior. todas las denomaciones
    // son multiplos de 100, por eso los saldos avanzan siempre de 100 en 100
    public static final int PASO = 100;                       // cada estado = $100
    
    // 3500/100 = 35 es el indice del ultimo estado (s35). como tambien existe s0
    // hay 35 + 1 = 36 estados. ese "+1" cuenta el estado s0
    public static final int NUM_ESTADOS = PRECIO / PASO + 1;  // s0 ... s35 = 36

    // Entradas I. El orden define las columnas de las tablas.
    // la posicion en este arreglo es el numero de columna "x" = no introducir dinero
    // "y" = boton de obtener tinto
    // se guardan como texto porque es exactamente lo que el usuario escribe
    public static final String[] ENTRADAS =
            {"x", "100", "200", "500", "1000", "2000", "5000", "10000", "y"};

    // Valor en pesos de cada columna de dinero. 'x' (no introducir nada) vale 0,
    // así que se trata como cualquier otra entrada de dinero.
    // es el mismo orden que entradas:
    // VALORES[c] es lo que vale la columna c. "x" vale 0 (no introduce nada)
    // asi se trata como una moneda mas y no necesita un caso especial
    // "y" no esta aqui porque no es dinero: por eso VALORES tiene 8 posiciones
    // y entradas tiene 9
    private static final int[] VALORES = {0, 100, 200, 500, 1000, 2000, 5000, 10000};

    // numero de columna del boton "y": es la columna que viene justo despues de las
    // de dinero, osea la posicion 8 (=VALORES.length)
    private static final int COL_Y = VALORES.length;  // última columna: botón 'y'
    
    //posiciones fijas dentro de la lista 0. se agregan en ese orden en crear()
    // primero "0" (posicion 0) y luego "Tinto" (posicion 1) 
    // si se cambia el orden alla, estas constantes deben cambiar tambien
    private static final int SALIDA_NADA = 0;         // posición de "0" en O
    private static final int SALIDA_TINTO = 1;        // posición de "Tinto" en O

    // este constructor es privado y usa la estructura de una clase de utilidades 
    // con metodos estaticos. Por lo tanto, no tiene objetos dentro de ella
    private MaquinaTintos() {
    }

    // Saldo total si desde el estado k se introduce la entrada de la columna c.
    // se introduce lo que vale la columna c. no cambia nada: es solo una cuenta
    private static int total(int k, int c) {
        return k * PASO + VALORES[c];
    }

    // Devuelta = lo que sobra por encima del precio; max(..., 0) la deja en 0
    // cuando todavía no se alcanza el precio.
    // total - 3500.
    // Math.max(..., 0) reemplaza al "if": si el total no alcanza el precio, la resta
    // da negativo y max lo convierte en 0 (sin devuelta). si lo supera deja el excedente
    private static int devuelta(int k, int c) {
        return Math.max(total(k, c) - PRECIO, 0);
    }

    // este metodo se construye sobre 4 pasos:
    public static MaquinaMealy crear() {

        // PASO 1: CONSTRUIR EL CONJUNTO DE SALIDAS 0

        // TreeSet = conjunto sin repetidos (la msima devuelta sale de muchas combinacion)
        // y ademas ordenado de menor a mayor
        TreeSet<Integer> devueltas = new TreeSet<>();
        // Se prueban TODAS las combinaciones (estado, entrada de dinero) y se anota la devuelta
        // de cada una. Aqui tambien se agrega el 0 (cuando no hay devuelta).
        for (int k = 0; k < NUM_ESTADOS; k++) {
            for (int c = 0; c < VALORES.length; c++) {
                devueltas.add(devuelta(k, c));
            }
        }

        // la lista 0, primero van las dos salidas "especiales", en las posiciones 0 y 1
        // deben coincidir con SALIDA_NADA y SALIDA_TINTO
        List<MaquinaMealy.Salida> salidas = new ArrayList<>();
        salidas.add(new MaquinaMealy.Salida("0", "No se entrega nada"));
        salidas.add(new MaquinaMealy.Salida("Tinto", "Se entrega el tinto"));

        // Mapa "valor de devuelta -> posición en O". La devuelta 0 es "no entrega nada".
        // permite pasar de "devolver 1500" a "la salida numero 17" para llenar la tabla g
        Map<Integer, Integer> indiceDevuelta = new HashMap<>();
        
        //una devuelta de 0 significa "no entrega nada" que ya está en la posicion 0
        indiceDevuelta.put(0, SALIDA_NADA);
        
        // tailSet(1) = solo los elementos >= 1, o sea las devueltas positivas
        // es la forma de descartar el 0 sin escribir un if: ademas las recorre en orden creciente 
        for (int d : devueltas.tailSet(1)) {

            // salidas.size() es la posicion donde va a quedar el elemento que se agrega
            // en la linea siguiente (antes de agregar, el tamaño = el siguiente indice libre)
            indiceDevuelta.put(d, salidas.size());
            salidas.add(new MaquinaMealy.Salida(String.valueOf(d), "Devuelta de $" + d));
        }

        // PASO 2: CREAR LAS TABLAS f Y g
        // son matrices de 36 filas (estados) x 9 columnas (entradas)
        // Java las inicializa en 0
        // pero mas abajo todas las celdas se sobreescriben con su valor real
        // columnas de dinero (0 a 7): el doble ciclo del paso 3
        // columna "y" (8): el ciclo y las dos asignaciones del paso 4
        int[][] f = new int[NUM_ESTADOS][ENTRADAS.length];
        int[][] g = new int[NUM_ESTADOS][ENTRADAS.length];

        // PASO 3: COLUMNAS DE DINERO INCLUYENDO "X"

        // se aplican las dos formulas unificadas de la definicion normal
        // f = min ((100k + v) / 100, 35) -> el sigueinte estado
        // g = max(100k + v - 3500, 0) -> devuelta
        for (int k = 0; k < NUM_ESTADOS; k++) {
            for (int c = 0; c < VALORES.length; c++) {
                
                // total(k, c) siempre es multiplo de 100 asi que la division entera
                // es exacta y da el indice del nuevo estado (ej: 3500/100 = 35)
                // math.min limita el resultado a 36, si el saldo pasa de 3500
                // la maquina se queda en s35 y el exceso sale como devuelta
                f[k][c] = Math.min(total(k, c) / PASO, NUM_ESTADOS - 1);

                // indiceDevuelta.get(...) traduce el valor de la devuelta a su posicion
                // en 0, nunca devuelve null porque en el paso 1 se registraron todas las
                // devueltas posibles con estas mismas formulas
                g[k][c] = indiceDevuelta.get(devuelta(k, c));
            }
        }

        // PASO 4: COLUMNA DEL BOTON "y"
        // Estados s0 a s34 (el saldo no alcanza): presionar "y" no hace nada
        // el cicño llega hasta NUM_ESTADOS - 1 (35) sin incluirlo osea hasta s34
        for (int k = 0; k < NUM_ESTADOS - 1; k++) {
            f[k][COL_Y] = k;    // se queda en el mismo estado
            g[k][COL_Y] = SALIDA_NADA; // salida 0
        }

        // estado s35 que es el saldo completo:
        // "y" entrega el tinto y la maquina vuelve a s0
        int ultimo = NUM_ESTADOS - 1; // = 35 
        f[ultimo][COL_Y] = 0;
        g[ultimo][COL_Y] = SALIDA_TINTO;

        // PASO 5: NOMBRES DE LOS ESTADOS
        // ---- Nombres de estados: s0, s1, ..., s35 solo se usan para mostrar al usuario
        String[] nombres = new String[NUM_ESTADOS];
        for (int k = 0; k < NUM_ESTADOS; k++) {
            nombres[k] = "s" + k;
        }

        // el ultimo argumento es el estado inicial: 0, o sea, s0 (saldo 0)
        return new MaquinaMealy(nombres, ENTRADAS, salidas, f, g, 0);
    }
}