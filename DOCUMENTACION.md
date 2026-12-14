# Máquina expendedora de tintos: documentación

**Proyecto de Matemáticas Discretas II, punto 2: máquina de estados finita**
Escuela de Ingeniería de Sistemas y Computación, Universidad del Valle

---

## Tabla de contenido

1. [Enunciado](#1-enunciado)
2. [Análisis del problema](#2-análisis-del-problema)
3. [Definición formal de la máquina](#3-definición-formal-de-la-máquina)
4. [Diagrama de estados](#4-diagrama-de-estados)
5. [Tabla de estados](#5-tabla-de-estados)
6. [Diseño del programa sin estructuras decisivas](#6-diseño-del-programa-sin-estructuras-decisivas)
7. [Estructura del proyecto](#7-estructura-del-proyecto)
8. [Documentación de las clases](#8-documentación-de-las-clases)
9. [Cómo ejecutar el programa](#9-cómo-ejecutar-el-programa)
10. [Casos de prueba](#10-casos-de-prueba)
11. [Decisiones de diseño y limitaciones](#11-decisiones-de-diseño-y-limitaciones)

---

## 1. Enunciado

En un supermercado una máquina distribuye tintos a **$3.500**. Acepta monedas de $100, $200, $500 y $1.000, y billetes de $2.000, $5.000 y $10.000. Se pide:

- Identificar los estados de la máquina y su salida, que es la **devuelta**, con todos sus posibles valores.
- Definir todos los elementos de la máquina de estados finita.
- Programar la máquina para que permita **comprar el tinto y recibir la devuelta correcta**.

Los símbolos de entrada son **A = { x, 100, 200, 500, 1000, 2000, 5000, 10000, y }**, donde `x` indica que no se introduce dinero e `y` es el botón de obtener tinto.

**Restricción del profesor:** el programa no puede usar estructuras decisivas (`if`/`else`, `switch`/`case`, operador ternario, etc.). Ver la [sección 6](#6-diseño-del-programa-sin-estructuras-decisivas).

---

## 2. Análisis del problema

### 2.1 ¿Qué recuerda la máquina?

La máquina solo necesita recordar **cuánto dinero ha acumulado el cliente**. Como todas las denominaciones son múltiplos de $100, los saldos posibles avanzan de 100 en 100, y el tinto cuesta $3.500. Por eso:

- Cada **estado** representa un saldo: `sₖ` = saldo de **$100·k**.
- Los saldos útiles van de $0 (`s₀`) a $3.500 (`s₃₅`), es decir, **36 estados**.
- Todo saldo que llegue a $3.500 o lo supere se "satura" en `s₃₅`, y el excedente se entrega como devuelta.

### 2.2 Tipo de máquina: Mealy

La salida (devuelta, tinto o nada) depende del **estado actual y de la entrada**. Por ejemplo, desde el mismo estado `s₃₀`, un billete de $5.000 produce una devuelta distinta a la de una moneda de $500. Una máquina cuya salida depende de estado **y** entrada es una **máquina de Mealy**.

### 2.3 Reglas de comportamiento

| Situación | Comportamiento |
|---|---|
| No se introduce nada (`x`) | No pasa nada: mismo estado, salida `0` |
| Se introduce dinero y el saldo **no** supera $3.500 | Pasa al estado con el nuevo saldo, salida `0` |
| Se introduce dinero y el saldo **supera** $3.500 | Pasa a `s₃₅` y devuelve el excedente |
| Se presiona `y` con saldo **menor** a $3.500 | No pasa nada: mismo estado, salida `0` |
| Se presiona `y` en `s₃₅` | Entrega el tinto y vuelve a `s₀` |
| Se introduce dinero estando en `s₃₅` | Devuelve exactamente lo introducido y sigue en `s₃₅` |

---

## 3. Definición formal de la máquina

**M = (S, I, O, f, g, s₀)**

### 3.1 Conjunto de estados S

S = { s₀, s₁, s₂, …, s₃₅ }, con `sₖ` = saldo de $100·k. **|S| = 36.**

### 3.2 Estado inicial

**s₀** (saldo $0). Opcionalmente, el conjunto de estados finales es F = { s₃₅ } ("saldo completo, listo para entregar el tinto"). En una máquina de Mealy los estados finales no afectan las salidas.

### 3.3 Alfabeto de entrada I

I = { x, 100, 200, 500, 1000, 2000, 5000, 10000, y }. **|I| = 9.**

- `x` (e₀): no se introduce dinero. Equivale a introducir $0.
- `100`, `200`, `500`, `1000`: monedas.
- `2000`, `5000`, `10000`: billetes.
- `y` (e_salida): botón de obtener tinto.

En lo que sigue, **a** denota cualquier símbolo de dinero: a ∈ { 100, 200, 500, 1000, 2000, 5000, 10000 }.

### 3.4 Alfabeto de salida O

O = { 0, Tinto } ∪ { 100, 200, …, 5000 } ∪ { 6500, 6600, …, 10000 }

| Grupo | Cantidad | Origen |
|---|---|---|
| `0` (no se entrega nada) | 1 | Cualquier transición sin devuelta ni tinto |
| `Tinto` | 1 | `y` en `s₃₅` |
| Devueltas de $100 a $5.000 | 50 | Billetes de $2.000 y $5.000 (y monedas) cuando el saldo supera $3.500 |
| Devueltas de $6.500 a $10.000 | 36 | Billete de $10.000 desde `s₀` ($6.500) hasta `s₃₅` ($10.000) |
| **Total** | **88** | |

**¿Por qué no hay devueltas entre $5.100 y $6.400?** La devuelta es `100k + a − 3500`, con `k` entre 0 y 35. Con un billete de $5.000 la devuelta máxima es $5.000 (desde `s₃₅`). Con uno de $10.000 la mínima es $6.500 (desde `s₀`). Ninguna combinación de entradas permitidas produce un valor intermedio.

### 3.5 Función de transición f : S × I → S

| Entrada | Condición | f(sₖ, entrada) |
|---|---|---|
| `x` | cualquier k | sₖ |
| `y` | k < 35 | sₖ |
| `y` | k = 35 | s₀ |
| `a` | 100k + a ≤ 3500 | s₍ₖ₊ₐ/₁₀₀₎ |
| `a` | 100k + a > 3500 | s₃₅ |

### 3.6 Función de salida g : S × I → O

| Entrada | Condición | g(sₖ, entrada) |
|---|---|---|
| `x` | cualquier k | 0 |
| `y` | k < 35 | 0 |
| `y` | k = 35 | Tinto |
| `a` | 100k + a ≤ 3500 | 0 |
| `a` | 100k + a > 3500 | 100k + a − 3500 |

### 3.7 Fórmulas unificadas

Las cinco filas de `a` y `x` se pueden escribir con dos fórmulas, y esto es lo que usa el programa para no necesitar condiciones. Con `v` = valor en pesos de la entrada (`v = 0` para `x`):

```
f(sₖ, v) = s_min( (100k + v) / 100 , 35 )
g(sₖ, v) = max( 100k + v − 3500 , 0 )
```

Comprobación de los casos límite:

- **Saldo no alcanza** (100k + v ≤ 3500): `min` deja el nuevo saldo y `max` da 0.
- **Saldo supera** (100k + v > 3500): `min` limita el estado a 35 y `max` deja el excedente.
- **`x`** (`v = 0`): el estado no cambia y la salida es 0.
- **Estado `s₃₅`** (k = 35): como 100·35 = 3500, la devuelta es `3500 + v − 3500 = v`, o sea, exactamente lo introducido.

---

## 4. Diagrama de estados

Se representa el estado genérico `sₖ` (saldo $100k) y `sⱼ` (con j = k + a/100), como en el diagrama de diseño.

```mermaid
stateDiagram-v2
    direction LR
    [*] --> s0
    s0 --> sk : a / 0 acumula saldo
    sk --> sk : x / 0 y tambien y / 0 si k menor que 35
    sk --> sj : a / 0 si 100k + a no supera 3500
    sk --> s35 : a / 100k + a - 3500 si 100k + a supera 3500
    s35 --> s35 : x / 0 y tambien a / a devuelve lo insertado
    s35 --> s0 : y / Tinto
```

**Notas:**
- `s₀` es el caso `k = 0` de `sₖ`, por lo que tiene los mismos bucles (`x/0` y `y/0`) aunque el diagrama no los dibuje.
- La flecha `s₀ → sₖ` es válida solo para a ≤ 3.500. Con un billete de $5.000 o $10.000 desde `s₀` se aplica la regla general: la máquina va a `s₃₅` con devuelta de $1.500 o $6.500.

---

## 5. Tabla de estados

La tabla completa tiene 36 filas × 9 columnas. Cada celda es **`siguienteEstado/salida`**, es decir, `f(estado, entrada)` y `g(estado, entrada)`. El comando `tabla` del programa la imprime completa, separada por tabulaciones, para pegarla en Excel o Word.

Filas representativas (salida real del programa):

| Estado | x | 100 | 200 | 500 | 1000 | 2000 | 5000 | 10000 | y |
|---|---|---|---|---|---|---|---|---|---|
| **s0** | s0/0 | s1/0 | s2/0 | s5/0 | s10/0 | s20/0 | s35/1500 | s35/6500 | s0/0 |
| **s34** | s34/0 | s35/0 | s35/100 | s35/400 | s35/900 | s35/1900 | s35/4900 | s35/9900 | s34/0 |
| **s35** | s35/0 | s35/100 | s35/200 | s35/500 | s35/1000 | s35/2000 | s35/5000 | s35/10000 | s0/Tinto |

Cómo leerlas: desde `s₃₄` ($3.400), una moneda de $100 deja el saldo exacto ($3.500), así que va a `s₃₅` sin devuelta (`s35/0`). Una de $200 lo supera por $100 (`s35/100`).

---

## 6. Diseño del programa sin estructuras decisivas

### 6.1 La idea central

Una máquina de estados finita **ya es una tabla**: dado un estado y una entrada, f y g dicen a dónde ir y qué sacar. El programa no pregunta "¿qué entrada es?" ni "¿alcanza el saldo?". Hace dos **consultas por índice** en tablas ya construidas:

```java
Salida resultado = salidas.get(indiceSalida[estadoActual][entrada]);  // g
estadoActual = transicion[estadoActual][entrada];                    // f
```

Toda la "inteligencia" está en cómo se **llenan** las tablas, y eso se hace con aritmética y ciclos.

### 6.2 Técnica usada para cada caso

| Necesidad | Solución sin `if` / `switch` |
|---|---|
| Distinguir `x` de las monedas y billetes | `x` se trata como dinero de valor 0 en el arreglo `VALORES`, así que no hay caso aparte |
| Pasar al nuevo saldo, sin pasarse de $3.500 | `Math.min(total / 100, 35)` |
| Calcular la devuelta (o 0 si no alcanza) | `Math.max(total − 3500, 0)` |
| `y` con saldo insuficiente | Un ciclo `for` para k = 0..34 que asigna `f = k` y `g = 0` |
| `y` en `s₃₅` | Dos asignaciones directas: `f = 0` y `g = Tinto` |
| Elegir qué hacer según lo que escribe el usuario | Un `Map<String, Runnable>`: el texto escrito es la **llave** y la acción es el **valor** |
| Texto desconocido (entrada inválida) | `Map.getOrDefault(texto, accionPorDefecto)` |
| Terminar el programa | Un comando `salir` registrado en el mismo mapa, que ejecuta `System.exit(0)` |
| Asignar a cada devuelta su posición en O | Un `HashMap<Integer, Integer>` (valor de la devuelta → posición) |
| Excluir el 0 de la lista de devueltas | `TreeSet.tailSet(1)`, que devuelve solo los elementos ≥ 1 |

### 6.3 Qué estructuras sí aparecen y por qué

- **Ciclos `for` y `while (true)`:** son estructuras **repetitivas**, no decisivas. Son necesarios para recorrer los 36 estados y repetir la lectura de comandos.
- **`Math.min` y `Math.max`:** funciones aritméticas de la biblioteca estándar, que se pueden expresar como `min(a,b) = (a + b − |a − b|) / 2`.
- **`getOrDefault`:** búsqueda en un diccionario, equivalente a consultar una fila de la tabla.

> Si el profesor es muy estricto con `Math.min` / `Math.max`, se pueden sustituir por la identidad anterior; el resto del diseño no cambia.

---

## 7. Estructura del proyecto

```
MaquinaTintos/
└── src/
    ├── Main.java                  Punto de entrada
    ├── modelo/
    │   ├── MaquinaMealy.java      Motor genérico de una máquina de Mealy (tablas f y g)
    │   └── MaquinaTintos.java     Construye S, I, O, f y g de la máquina del tinto
    └── ui/
        ├── Consola.java           Lectura de líneas por consola
        └── MenuTintos.java        Interacción con el usuario
```

**Separación de responsabilidades:**

| Capa | Responsabilidad | ¿Sabe del tinto? |
|---|---|---|
| `MaquinaMealy` | Guardar tablas y ejecutar pasos | No: sirve para cualquier máquina de Mealy |
| `MaquinaTintos` | Llenar las tablas con las reglas del problema | Sí |
| `ui` | Leer y mostrar texto | Solo usa la máquina ya construida |

Si el diagrama cambia (otro precio, otras monedas), solo se modifica `MaquinaTintos`.

---

## 8. Documentación de las clases

### 8.1 `MaquinaMealy`

Máquina de Mealy genérica. No contiene ninguna decisión: solo consulta tablas.

| Miembro | Descripción |
|---|---|
| `record Salida(String simbolo, String descripcion)` | Un elemento del conjunto O: símbolo corto (`"1500"`, `"Tinto"`) y texto para el usuario |
| `transicion[estado][entrada]` | Tabla **f**: siguiente estado |
| `indiceSalida[estado][entrada]` | Tabla **g**: posición de la salida dentro de la lista `salidas` |
| `procesar(int entrada)` | Ejecuta un paso: **primero lee la salida** con el estado actual y **después cambia de estado**. El orden importa porque g depende del estado de partida |
| `estadoActual()` | Índice del estado actual |
| `numEstados()`, `nombreEstado(i)` | Cantidad de estados y su nombre (`s0`, `s1`, …) |
| `simbolosEntrada()`, `salidas()` | Copias de solo lectura de I y O |
| `celda(estado, entrada)` | Texto `siguienteEstado/salida`, para imprimir la tabla |

**Por qué `g` guarda índices y no los textos de las salidas:** las 88 salidas se guardan una sola vez en la lista `salidas`. La tabla g (36 × 9 = 324 celdas) solo guarda números pequeños que apuntan a esa lista, lo que evita repetir y comparar textos.

### 8.2 `MaquinaTintos`

Fábrica de la máquina del tinto. Es una clase de utilidades (constructor privado) con constantes y un método `crear()`.

**Constantes:**

| Constante | Valor | Significado |
|---|---|---|
| `PRECIO` | 3500 | Precio del tinto |
| `PASO` | 100 | Pesos que representa cada estado |
| `NUM_ESTADOS` | 36 | `PRECIO / PASO + 1` |
| `ENTRADAS` | `{"x","100",…,"y"}` | Define el **orden de las columnas** de las tablas |
| `VALORES` | `{0,100,…,10000}` | Valor en pesos de cada columna de dinero (`x` vale 0) |

**Métodos auxiliares (privados):**

- `total(k, c)` devuelve `100·k + VALORES[c]`: el saldo que habría tras insertar la entrada `c` en el estado `k`.
- `devuelta(k, c)` devuelve `max(total − 3500, 0)`.

**`crear()` en cuatro pasos:**

1. **Construye O.** Recorre todos los (estado, entrada de dinero), calcula la devuelta y las guarda en un `TreeSet` (sin repetidos y ordenadas). Luego arma la lista de salidas: primero `0` y `Tinto`, luego cada devuelta positiva.
2. **Indexa las devueltas.** Crea un mapa `valor de la devuelta → posición en O` para llenar g.
3. **Llena f y g para las columnas de dinero** (incluida `x`), con las fórmulas unificadas de la [sección 3.7](#37-fórmulas-unificadas).
4. **Llena la columna `y`:** estados `s₀`–`s₃₄` quedan sin efecto y `s₃₅` entrega el tinto y vuelve a `s₀`.

### 8.3 `MenuTintos`

Interfaz de consola.

- En el constructor registra **un comando por cada símbolo de entrada** (cada uno ligado a su columna) y los comandos `def`, `tabla` y `salir`.
- `iniciar()` repite: leer texto, buscarlo en el mapa y ejecutar la acción. Si no existe usa `entradaInvalida`.
- `introducir(columna)` llama a `maquina.procesar(columna)` e imprime la salida y el estado nuevo.
- `mostrarDefinicion()` imprime M = (S, I, O, f, g, s₀) con los conteos reales (36 estados, 88 salidas).
- `mostrarTabla()` imprime la tabla f/g completa separada por tabulaciones.

**Detalle técnico:** las lambdas de Java solo pueden capturar variables que no cambian, por eso dentro del `for` se copia el índice a `final int columna = c`.

### 8.4 `Consola`

Envoltorio de `Scanner`. Un único `Scanner` para todo el programa (crear varios sobre `System.in` puede perder datos). `leerLinea(mensaje)` imprime el mensaje, lee la línea completa y quita espacios sobrantes.

### 8.5 `Main`

Solo arranca el programa: `new MenuTintos().iniciar();`.

---

## 9. Cómo ejecutar el programa

**Requisitos:** JDK 17 o superior (`java -version` y `javac -version`).

**Desde VS Code:** abrir la carpeta `MaquinaTintos` (no su carpeta padre), abrir `src/Main.java` y pulsar **▶ Run**.

**Desde la terminal**, en la carpeta del proyecto:

```
javac -encoding UTF-8 -sourcepath src -d bin src/Main.java
java -Dstdout.encoding=UTF-8 -cp bin Main
```

### Comandos del programa

| Escribes | Qué hace |
|---|---|
| `x` | No introducir dinero |
| `100`, `200`, `500`, `1000` | Introducir una moneda |
| `2000`, `5000`, `10000` | Introducir un billete |
| `y` | Botón de obtener tinto |
| `def` | Muestra M = (S, I, O, f, g, s₀) |
| `tabla` | Imprime la tabla de estados completa |
| `salir` | Termina el programa |

---

## 10. Casos de prueba

Resultados reales obtenidos al ejecutar el programa:

| # | Secuencia de entradas | Resultado |
|---|---|---|
| 1 | `5000` | s₀ → s₃₅, devuelta **1500** |
| 2 | `5000`, `y` | Devuelta 1500 y luego **Tinto**; vuelve a s₀ |
| 3 | `2000`, `1000`, `500`, `y` | s₂₀ → s₃₀ → s₃₅ (todas con salida 0, pago exacto) y luego **Tinto** |
| 4 | `2000`, `2000`, `2000`, `y` | s₂₀ (0), s₃₅ (devuelta **500**), s₃₅ (devuelta **2000**) y **Tinto** |
| 5 | `y` en s₀ | Salida 0, se queda en s₀ |
| 6 | `x` | Salida 0, mismo estado |
| 7 | `10000` desde s₀ | Devuelta **6500** |
| 8 | `10000` en s₃₅ | Devuelta **10000** (devuelve lo insertado) |
| 9 | `hola` | "Entrada no válida" y continúa |
| 10 | `def` | 36 estados, 9 entradas, **|O| = 88** |

---

## 11. Decisiones de diseño y limitaciones

1. **Saturación en `s₃₅`:** el saldo nunca supera $3.500. El exceso se devuelve inmediatamente, así que no hacen falta estados mayores y la máquina sigue siendo finita.
2. **`x` como moneda de valor 0:** evita un caso especial y mantiene f y g uniformes sobre todas las columnas de dinero.
3. **Tablas en lugar de condiciones:** cumple la restricción del profesor y deja el comportamiento visible y verificable en la tabla de estados.
4. **Salidas indexadas:** el conjunto O se construye automáticamente a partir de las reglas. Así el conteo de 88 símbolos se **calcula** y no se escribe a mano.
5. **Motor separado de las reglas:** `MaquinaMealy` es reutilizable; el problema concreto vive solo en `MaquinaTintos`.
6. **Limitación:** la máquina no tiene botón de cancelar, así que el saldo acumulado no se puede recuperar antes de completar $3.500. Esto corresponde al diagrama dado, que no incluye esa transición.
7. **Limitación:** el programa termina con `System.exit(0)` desde el comando `salir`, porque el ciclo principal es infinito y no usa una condición de parada.
