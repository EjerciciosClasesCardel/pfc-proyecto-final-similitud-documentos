# Informe de paralelización

## Qué se paralelizó

Todo el paralelismo usa `parallel` del paquete `common`.

| Función | Tipo de paralelismo | Cómo se reparte |
|---|---|---|
| `huellasPar` | de datos | el corpus se parte en dos mitades y cada una se resume en una tarea |
| `similitudesPar` | de tareas, dividir y vencer | el vector de parejas se parte por la mitad, y otra vez, hasta que quedan menos de `corte` parejas |
| `indiceInvertidoPar` | de datos, con una fusión al final | cada mitad de las huellas se indexa en una tarea; los dos mapas se unen con `fusionar` |

`huellasPar` e `indiceInvertidoPar` crean solo dos mitades, así que no pueden
aprovechar más de dos hilos. `similitudesPar` crea tantas tareas como permita
el corte.

No paralelizamos `fusionar`: recorre las entradas de un mapa y cada paso parte
del mapa que dejó el anterior. En `indiceInvertidoPar` el desplazamiento de las
posiciones sí queda dentro de la tarea de la mitad derecha, para no sumarlo a
la parte secuencial.

## Condiciones de la medición

| Parámetro | Valor |
|---|---|
| Palabras por documento, `t` | 300, 500 y 1000 |
| Vocabulario, `v` | 40 |
| Tamaño de fragmento, `k` | 4 |
| Corte | 128 en las tablas; la curva usa de 2 a 32768 |
| Núcleos de la máquina | AMD Ryzen 5 5500U: 6 núcleos físicos, 12 hilos |
| Versión de la JVM | OpenJDK 17.0.19 |

Medimos con `org.scalameter`. En cada punto se ejecuta la función tres veces sin
medir, para que la JVM la compile, después se mide cinco veces y se reporta la
**mediana**:

```scala
import org.scalameter._

val calentamiento = Vector.fill(3)(cuerpo)
val tiempos = Vector.fill(5)(measure(cuerpo).value)
tiempos.sorted.apply(tiempos.length / 2)
```

Los corpus se generan con `corpusAlAzar(n, t, v)`. La aceleración se calcula
como en las tablas del enunciado, el porcentaje de tiempo que se ahorra:
$`(T_{sec} - T_{par}) / T_{sec} \cdot 100`$.

## Huellas: `huellas` contra `huellasPar`

| Docs `n` | Palabras `t` | Secuencial (ms) | Paralela (ms) | Aceleración (%) |
|---|---|---|---|---|
| 50 | 300 | 6.54 | 3.11 | 52.4 |
| 100 | 300 | 10.67 | 7.02 | 34.2 |
| 200 | 300 | 20.82 | 11.13 | 46.6 |
| 400 | 300 | 44.58 | 22.29 | 50.0 |
| 50 | 500 | 8.97 | 5.57 | 37.9 |
| 100 | 500 | 23.56 | 14.63 | 37.9 |
| 200 | 500 | 39.38 | 19.80 | 49.7 |
| 400 | 500 | 72.11 | 37.85 | 47.5 |
| 50 | 1000 | 19.20 | 10.65 | 44.5 |
| 100 | 1000 | 38.21 | 20.85 | 45.4 |
| 200 | 1000 | 78.51 | 40.79 | 48.0 |
| 400 | 1000 | 160.08 | 79.17 | 50.5 |

La paralela gana en todos los tamaños y se acerca al 50 %, que es el límite con
dos tareas. Los valores que lo pasan por poco (52.4 y 50.5) son variación de la
medición. Cada documento cuesta casi lo mismo, así que las dos mitades quedan
equilibradas.

## Comparación de parejas: `similitudes` contra `similitudesPar`

Con `t = 500` y `corte = 128`.

| Docs `n` | Parejas | Secuencial (ms) | Paralela (ms) | Aceleración (%) |
|---|---|---|---|---|
| 50 | 1225 | 79.05 | 13.98 | 82.3 |
| 100 | 4950 | 306.86 | 48.34 | 84.2 |
| 200 | 19900 | 1290.74 | 193.04 | 85.0 |
| 400 | 79800 | 5321.60 | 764.79 | 85.6 |

Es la etapa que más gana: con 400 documentos es 6.96 veces más rápida. El tiempo
secuencial crece con el número de parejas (entre 62 y 67 µs por pareja), y todas
se pueden comparar por separado.

## Curva del corte

Todas con `t = 500`. La columna indica la aceleración (%) para cada número de
documentos.

| Corte | `n = 50` (ms) | Aceleración (%) | `n = 200` (ms) | Aceleración (%) | `n = 400` (ms) | Aceleración (%) |
|---|---|---|---|---|---|---|
| secuencial | 78.18 | | 1291.04 | | 5304.74 | |
| 2 | 11.47 | 85.3 | 188.35 | 85.4 | 801.26 | 84.9 |
| 8 | 11.17 | 85.7 | 188.55 | 85.4 | 812.57 | 84.7 |
| 32 | 11.84 | 84.8 | 191.98 | 85.1 | 872.13 | 83.6 |
| 128 | 15.19 | 80.6 | 195.25 | 84.9 | 876.42 | 83.5 |
| 512 | 20.46 | 73.8 | 205.16 | 84.1 | 836.29 | 84.2 |
| 2048 | 74.71 | 4.4 | 240.39 | 81.4 | 873.64 | 83.5 |
| 8192 | 74.70 | 4.5 | 358.76 | 72.2 | 1015.53 | 80.9 |
| 32768 | 73.81 | 5.6 | 1299.55 | -0.7 | 1526.42 | 71.2 |

```mermaid
xychart-beta
    title "Aceleración según el corte, n = 200"
    x-axis "corte" ["2", "8", "32", "128", "512", "2048", "8192", "32768"]
    y-axis "aceleración (%)" -5 --> 100
    line [85.4, 85.4, 85.1, 84.9, 84.1, 81.4, 72.2, -0.7]
```

- **Corte mayor que el número de parejas:** no se crea ninguna tarea y se mide
  la versión secuencial. Pasa con 2048 en `n = 50` y con 32768 en `n = 200`. La
  diferencia de pocos puntos con la secuencial es variación de la medición.
- **Corte grande:** quedan menos tareas que hilos. Con 512 en `n = 50`, 8192 en
  `n = 200` y 32768 en `n = 400` salen 4 tareas, y la aceleración baja a cerca
  del 72 %.
- **Corte pequeño:** en esta máquina no se nota la sobrecarga, ni siquiera con
  2. Comparar dos huellas de unos 500 fragmentos cuesta mucho más que crear una
  tarea.

**El mejor valor en nuestra máquina es `corte = 8`.** Queda a menos de 0.3
puntos del mejor resultado en los tres tamaños. Con 128 se pierden 5 puntos en
`n = 50`, donde solo salen 16 tareas para 12 hilos; creemos que por eso quedan
hilos esperando, aunque no lo medimos aparte. Entre 2 y 32 las
diferencias son de poco más de un punto, parecidas a la variación entre
mediciones.

## Índice: `indiceInvertido` contra `indiceInvertidoPar`

| Docs `n` | Palabras `t` | Secuencial (ms) | Paralela (ms) | Aceleración (%) |
|---|---|---|---|---|
| 50 | 300 | 26.35 | 27.98 | -6.2 |
| 100 | 300 | 51.59 | 43.91 | 14.9 |
| 200 | 300 | 114.88 | 92.60 | 19.4 |
| 400 | 300 | 267.55 | 199.30 | 25.5 |
| 50 | 500 | 42.74 | 34.43 | 19.4 |
| 100 | 500 | 94.93 | 72.18 | 24.0 |
| 200 | 500 | 183.54 | 156.86 | 14.5 |
| 400 | 500 | 444.30 | 363.64 | 18.2 |
| 50 | 1000 | 97.38 | 72.44 | 25.6 |
| 100 | 1000 | 179.60 | 158.00 | 12.0 |
| 200 | 1000 | 443.34 | 373.35 | 15.8 |
| 400 | 1000 | 915.99 | 808.30 | 11.8 |

La ganancia es mucho menor que en las otras dos etapas, entre 12 % y 26 %, y no
crece de forma estable con el tamaño. En el corpus más pequeño (`n = 50`,
`t = 300`) la paralela es más lenta: el desplazamiento y la fusión cuestan más
de lo que ahorra repartir.

## Ley de Amdahl en los puntos 3.1 a 3.3

La ley de Amdahl dice que, si una fracción $s$ del trabajo es secuencial y el
resto se reparte en $N$ partes, la aceleración máxima es:

```math
S(N) = \frac{1}{s + \dfrac{1 - s}{N}}
```

**Índice.** La fracción secuencial se midió: es el tiempo de `fusionar` sobre
los índices de las dos mitades, dividido por el tiempo de `indiceInvertido`
completo. Aquí $N = 2$, porque solo hay dos tareas. Con `t = 500`:

| Docs `n` | Una mitad (ms) | `fusionar` (ms) | $s$ | Techo $S(2)$ | Medida $`T_{sec}/T_{par}`$ |
|---|---|---|---|---|---|
| 50 | 18.65 | 10.32 | 0.24 | 1.61 | 1.24 |
| 100 | 44.06 | 19.43 | 0.20 | 1.66 | 1.32 |
| 200 | 92.21 | 38.06 | 0.21 | 1.66 | 1.17 |
| 400 | 175.49 | 75.74 | 0.17 | 1.71 | 1.22 |

Lo medido queda por debajo del techo. La fórmula supone que el resto se reparte
sin costo, pero la tarea derecha además reconstruye su mapa para sumar `mitad`
a cada posición, un trabajo que la versión secuencial no hace. Ese costo no lo
medimos por separado.

**Huellas.** Lo único secuencial es partir el corpus y concatenar dos vectores.
El techo con dos tareas es cercano a 2, y con `n = 400` y `t = 1000` se midió
$160.08 / 79.17 = 2.02$, dentro de la variación de la medición.

**Comparación de parejas.** Con `n = 400` se midió
$S = 5321.60 / 764.79 = 6.96$. No medimos aparte la parte secuencial de esta
función. Si se toma $N = 12$ y se despeja $s$ de la fórmula, sale $s = 0.066$;
es un valor deducido, que también carga con el hecho de que la máquina tiene 6
núcleos físicos y los otros 6 hilos comparten sus recursos.

## En qué tamaños gana el paralelismo

- En `similitudesPar` gana en todos los tamaños medidos, desde 1225 parejas,
  siempre que el corte permita crear suficientes tareas.
- En `huellasPar` gana en todos los tamaños, con el límite de dos tareas.
- En `indiceInvertidoPar` la ganancia es pequeña y desaparece en el corpus de
  50 documentos de 300 palabras.

## Soluciones completas

### Tabla 1: la solución directa contra su versión paralela

| Docs `n` | Secuencial (ms) | Paralela (ms) | Aceleración (%) |
|---|---|---|---|
| 50 | | | |
| 100 | | | |
| 200 | | | |
| 400 | | | |

### Tabla 2: los dos algoritmos secuenciales, y cuántas parejas sobreviven

| Docs `n` | Parejas totales | Candidatas | Directo (ms) | Con índice (ms) |
|---|---|---|---|---|
| 50 | | | | |
| 100 | | | | |
| 200 | | | | |
| 400 | | | | |

### Tabla 3: la solución con índice, secuencial contra paralela

| Docs `n` | Con índice (ms) | Con índice paralela (ms) | Aceleración (%) |
|---|---|---|---|
| 50 | | | |
| 100 | | | |
| 200 | | | |
| 400 | | | |
