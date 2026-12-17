# Informe de Paralelización — Proyecto Final: Similitud entre Documentos

## Integrantes

| Nombre completo | Código |
|---|---|
| Georsuans Sebastian Giraldo Patiño | 2611027 |
| Dilan Yassefh Garcia Lopez | 2669302 |
| Juan José García Lopez | 2669427 |
| Cristian Daniel Martinez Patiño | 2669052 |

---

## 1. Qué se paralelizó

### `huellasPar`: paralelismo de datos

Cada documento se resume por separado, sin depender de los demás. El corpus se
parte en dos mitades con `splitAt(c.size / 2)`, y cada mitad se resume con
`huellas` en una tarea propia mediante `parallel`. Los resultados se concatenan
con la mitad izquierda primero (`h1 ++ h2`), así que el orden es el del corpus.

Se hace una sola partición, sin recursión. Por eso `huellasPar` crea solo dos
tareas, y la aceleración teórica de esta etapa queda limitada a $2\times$,
aunque la máquina tenga más núcleos. El trabajo total es proporcional a
$n \cdot t$ y la sobrecarga es la de una sola tarea, por lo que con un corpus
grande esa sobrecarga pesa poco frente al trabajo repartido.

### `similitudesPar`: paralelismo de tareas, dividir y vencer

Aquí está el grueso del trabajo: hay $n(n-1)/2$ parejas por comparar en la
solución directa (o las parejas candidatas en la solución con índice), y cada
comparación evalúa un índice de Jaccard sobre dos conjuntos. El vector de
parejas se parte en dos mitades que se calculan en paralelo, y cada mitad se
vuelve a partir recursivamente hasta que el segmento tiene `corte` parejas o
menos (o a lo sumo 1 elemento para garantizar terminación ante cortes $\leq 0$),
momento en que se resuelve con `similitudes` en secuencial. Las mitades se
concatenan en orden (`mi ++ md`), conservando el orden exacto de `ps`.

El parámetro `corte` controla el compromiso entre paralelismo y sobrecarga:

- Con un `corte` muy pequeño (por ejemplo 1 u 8) se crean miles de tareas y
  concatenaciones intermedias cuyo costo supera el trabajo de comparar dos
  conjuntos pequeños.
- Con un `corte` mayor o igual que el número de parejas no se reparte nada y
  corre en secuencial.

Las hojas del árbol de llamadas solo leen `hs`, que es un `Vector` inmutable, y
`jaccard` es una función pura, por lo que las tareas no necesitan sincronización
ni bloqueos.

### `fusionar` e `indiceInvertidoPar`: paralelismo de datos con fusión asociativa

Para `s <= 1`, `indiceInvertidoPar` delega directamente en `indiceInvertido(hs)`.
Para `s > 1`, parte el vector de huellas en `s / 2` con `splitAt` y construye en
paralelo con `parallel` el índice de la mitad izquierda (`i1`) y el de la mitad
derecha (`i2`). Como `indiceInvertido(der)` indexa su subvector empezando en
cero, se corrige el desplazamiento aplicando `doc.map(_ + s / 2)` sobre cada
conjunto de `i2` (`fixi2`), y finalmente se combinan ambos mapas con
`fusionar(i1, fixi2)`, que pliega `i2` sobre `i1` con `foldLeft` uniendo los
conjuntos de documentos (`++`) en los fragmentos repetidos.

### `detectarDirectoPar` y `detectarConIndicePar`: soluciones completas en paralelo

- `detectarDirectoPar` paraleliza el resumen del corpus (`huellasPar`) y la
  comparación cuadrática de las $n(n-1)/2$ parejas (`similitudesPar`).
- `detectarConIndicePar` paraleliza las tres etapas principales: `huellasPar`,
  `indiceInvertidoPar` y `similitudesPar` sobre las parejas candidatas.

### Qué se decidió no paralelizar y por qué

- `parejas(n)`: generar los índices de $79\,800$ parejas en $n = 400$ toma
  apenas **2,06 ms** en secuencial; repartirlo costaría más en creación de
  tareas y concatenación de vectores.
- `parejasCandidatas(idx)`: requiere deduplicar y ordenar globalmente con
  `.distinct.sorted` (**39,97 ms** en $n = 400$).
- `ranking(ms, umbral, p)`: filtrar por umbral, ordenar las parejas que
  sobreviven y truncar a `p = 20` tarda **0,42 ms** en el caso directo y
  **0,03 ms** con índice.

---

## 2. Condiciones de la medición

Todas las mediciones se realizaron con **ScalaMeter** (`org.scalameter`),
ejecutando corridas previas de calentamiento de la JVM (compilación JIT) y
**reportando la mediana de 5 corridas independientes** por cada punto, en
milisegundos:

| Parámetro | Valor |
|---|---|
| Palabras por documento, `t` | `500` |
| Vocabulario, `v` | `40` |
| Tamaño de fragmento, `k` | `4` |
| Umbral $\tau$ y tope `p` | `0.05` y `20` |
| Corte base | `128` |
| Núcleos de la máquina (`availableProcessors`) | `16` |
| Versión de la JVM | `OpenJDK 17.0.20` |

Nota: siguiendo el formato de la sección 3.5.2 del enunciado, **Aceleración (%)**
indica el porcentaje de reducción de tiempo $\frac{T_{\text{seq}} - T_{\text{par}}}{T_{\text{seq}}} \times 100$,
y se acompaña del factor de **Speedup** $S = \frac{T_{\text{seq}}}{T_{\text{par}}}$
empleado en la Ley de Amdahl.

---

## 3. Tablas de Benchmarking

### Régimen experimental: supervivencia al índice según `(v, k)` ($n = 200, t = 500$)

| Vocabulario `v` | Fragmento `k` | Parejas totales | Parejas candidatas | Supervivencia (%) |
|---:|---:|---:|---:|---:|
| 20 | 3 | 19 900 | 19 900 | 100,00 % |
| 40 | 3 | 19 900 | 19 456 | 97,77 % |
| 30 | 4 | 19 900 | 5 120 | 25,73 % |
| **40** | **4** | **19 900** | **1 795** | **9,02 %** |
| 60 | 4 | 19 900 | 361 | 1,81 % |
| 400 | 4 | 19 900 | 0 | 0,00 % |

### Tabla 1: la solución directa contra su versión paralela (`corte = 128`)

| Docs `n` | Secuencial (ms) | Paralela (ms) | Aceleración (%) | Speedup ($S$) |
|---:|---:|---:|---:|---:|
| 50 | 40,92 | 9,78 | 76,1 % | 4,19x |
| 100 | 139,86 | 26,93 | 80,7 % | 5,19x |
| 200 | 664,51 | 95,03 | 85,7 % | 6,99x |
| 400 | 2 462,33 | 346,60 | 85,9 % | 7,10x |

### Tabla 2: los dos algoritmos secuenciales, y cuántas parejas sobreviven

| Docs `n` | Parejas totales | Candidatas (~8,9 %) | Directo (ms) | Con índice (ms) | Ganancia del índice ($S$) |
|---:|---:|---:|---:|---:|---:|
| 50 | 1 225 | 112 | 40,92 | 47,47 | 0,86x |
| 100 | 4 950 | 430 | 139,86 | 75,79 | 1,85x |
| 200 | 19 900 | 1 744 | 664,51 | 177,11 | 3,75x |
| 400 | 79 800 | 7 086 | 2 462,33 | 484,50 | 5,08x |

### Tabla 3: la solución con índice, secuencial contra paralela (`corte = 128`)

| Docs `n` | Con índice (ms) | Con índice paralela (ms) | Aceleración (%) | Speedup ($S$) |
|---:|---:|---:|---:|---:|
| 50 | 47,47 | 41,34 | 12,9 % | 1,15x |
| 100 | 75,79 | 83,25 | -9,8 % | 0,91x |
| 200 | 177,11 | 164,35 | 7,2 % | 1,08x |
| 400 | 484,50 | 365,38 | 24,6 % | 1,33x |

### Curva del parámetro `corte` en `similitudesPar` ($n = 200, t = 500$, $19\,900$ parejas)

Referencia secuencial `similitudes`: **540,90 ms**.

| Valor de `corte` | Hojas aprox. | `similitudesPar` (ms) | Aceleración (%) | Speedup ($S$) |
|---:|---:|---:|---:|---:|
| 8 | ~2 048 | 92,14 | 83,0 % | 5,87x |
| 32 | ~1 024 | 73,92 | 86,3 % | 7,32x |
| 128 | ~256 | 75,01 | 86,1 % | 7,21x |
| 512 | ~64 | 80,26 | 85,2 % | 6,74x |
| **2 048** | **16** | **68,40** | **87,4 %** | **7,91x** |
| 8 192 | 4 | 171,36 | 68,3 % | 3,16x |
| 32 768 | 1 (control) | 438,71 | 18,9 % | 1,23x |

### Desglose medido por etapas individuales ($n = 400, t = 500, v = 40, k = 4$)

| Etapa | Secuencial (ms) | Paralela (ms) | Speedup de la etapa |
|---|---:|---:|---:|
| `huellas` / `huellasPar` (2 tareas) | 41,03 | 34,17 | 1,20x |
| `parejas(400)` (secuencial) | 2,06 | — | 1,00x |
| `similitudes` / `similitudesPar` (79 800 parejas) | 1 840,54 | 300,45 | **6,13x** |
| `ranking` directo (secuencial) | 0,42 | — | 1,00x |
| `indiceInvertido` / `indiceInvertidoPar` | 113,44 | 185,42 | **0,61x** |
| `parejasCandidatas` (secuencial) | 39,97 | — | 1,00x |
| `similitudes` / `similitudesPar` (7 086 candidatas) | 181,20 | 28,73 | **6,31x** |
| `ranking` con índice (secuencial) | 0,03 | — | 1,00x |

---

## 4. Análisis

### 1. En qué tamaños `(n, t)` el paralelismo gana y dónde pesa la sobrecarga
- En la **solución directa**, el paralelismo genera ganancias significativas en todos los tamaños evaluados: desde $4,19\times$ (76,1 %) en $n = 50$ hasta **$7,10\times$ (85,9 %)** en $n = 400$, e incluso en un corpus pequeño ($n = 30, t = 100$, 435 parejas) baja de `4,02 ms` a `1,49 ms`.
- En la **solución con índice**, la sobrecarga de crear tareas y fusionar mapas supera al trabajo repartido en tamaños pequeños y medianos: en $n = 30, t = 100$ empeora de `1,88 ms` a `2,83 ms`, y en la Tabla 3 para $n = 100, t = 500$ retrocede de `75,79 ms` a `83,25 ms` (**$0,91\times$, -9,8 %**). Recién con $n = 400$ logra una ganancia moderada de **$1,33\times$ (24,6 %)**.

### 2. Valor de `corte` que funciona mejor en esta máquina y por qué
En la curva medida con factores de cuatro (`8` hasta `32 768`), los cortes grandes (`8 192` y `32 768`) crean apenas 4 o 1 hojas para 16 núcleos lógicos, desaprovechando el procesador ($3,16\times$ y $1,23\times$). Al extremo opuesto, `corte = 8` (~2 048 hojas) sube a `92,14 ms` ($5,87\times$) por la sobrecarga de planificar miles de microtareas en el `ForkJoinPool` y copiar vectores en cada `mi ++ md`. El mejor desempeño se alcanza entre **`32` y `2 048`** (`68,40 ms` a `75,01 ms`), con óptimo puntual en **`corte = 2 048` ($7,91\times$)** para $19\,900$ parejas (16 hojas para 16 núcleos) y excelente comportamiento general en **`corte = 128` ($7,21\times$)** cuando el volumen de parejas varía.

### 3. Efecto del vocabulario `v` y del tamaño de fragmento `k`
La probabilidad de que dos documentos al azar compartan un fragmento sigue el orden $t^2 / v^k$, lo cual explica la transición abrupta medida:
- Con $v = 20, k = 3$, sobrevive el **100 %** de las parejas (`19 900 / 19 900`), haciendo inútil el índice invertido.
- Con $v = 40$, pasar de $k = 3$ a $k = 4$ reduce las candidatas del **97,77 %** (`19 456`) al **9,02 %** (`1 795`).
- Con $v = 400, k = 4$, sobreviven **0 parejas (0,00 %)**.

### 4. ¿Cuál cambio rinde más: el índice invertido o el paralelismo?
En un solo hilo ($n = 400$), pasar del algoritmo directo al índice invertido acelera **$5,08\times$** (`2 462,33 ms` $\rightarrow$ `484,50 ms`) eliminando el 91,1 % de las comparaciones sin requerir hardware extra. Paralelizar el algoritmo directo sobre los 16 núcleos alcanza **$7,10\times$** (`346,60 ms`), superando por poco en tiempo de reloj al índice secuencial gracias a emplear 16 hilos simultáneos; sin embargo, a medida que $n$ crece, el ahorro cuadrático del índice escala mejor que cualquier número fijo de núcleos.

### 5. ¿Se acumulan las dos ganancias al combinar índice y paralelismo?
**No se acumulan.** Aplicar el índice y el paralelismo a la vez (`detectarConIndicePar`, `365,38 ms` en $n = 400$) apenas mejora **$1,33\times$** respecto a aplicar solo el índice (`484,50 ms`), perdiendo casi toda la aceleración de $7,10\times$ que mostraba la Tabla 1.

El desglose por etapas explica exactamente **a dónde se fue el trabajo**:
- En `detectarDirecto`, evaluar las $79\,800$ parejas representaba el **97,7 %** del tiempo (`1 840,54 ms`).
- Una vez que el índice descarta el 91 % de las parejas, evaluar las `7 086` candidatas ya solo cuesta `181,20 ms` (y `similitudesPar` sí lo reduce a **`28,73 ms`**, acelerando **$6,31\times$**).
- Con las comparaciones reducidas a `28,73 ms`, el tiempo total queda dominado por **etapas que no se reparten entre los 16 núcleos**: `parejasCandidatas` (`39,97 ms`, 100 % secuencial por `.distinct.sorted`), `huellasPar` (`34,17 ms`, limitada a solo 2 tareas) y, sobre todo, **`indiceInvertidoPar` (`185,42 ms` frente a `113,44 ms` en secuencial, $0,61\times$)**, donde reindexar con `.map(_ + s / 2)` todo el mapa derecho y plegar secuencialmente decenas de miles de entradas inmutables en `fusionar` cuesta más en memoria y recolección de basura que lo ahorrado al partir en dos la construcción.

### 6. Techo de aceleración según la Ley de Amdahl vs. medición real
La fracción secuencial efectiva $f$ **se midió directamente** sumando los tiempos por etapa en $n = 400$ con $p = 16$ núcleos:

1. **En `detectarDirectoPar`:**
   Sobre $T_1 = 41,03 + 2,06 + 1\,840,54 + 0,42 = 1\,884,05\text{ ms}$, las etapas en serie (`parejas` + `ranking` = $2,48\text{ ms}$) más la mitad no escalable de `huellasPar` ($\frac{1}{2} \cdot 41,03 = 20,52\text{ ms}$, pues solo crea 2 tareas) arrojan una fracción secuencial medida de:
   $$f_{\text{directo}} = \frac{2,48 + 20,52}{1\,884,05} \approx 0,0122 \quad (1,22\,\%)$$
   Con $p = 16$, la Ley de Amdahl da:
   $$S_{\max}(16) = \frac{1}{0,0122 + \frac{1 - 0,0122}{16}} \approx \mathbf{13,53\times} \quad \left(\text{techo asintótico } \frac{1}{f} \approx 81,9\times\right)$$
   El valor medido de **$7,10\times$** queda por debajo de $13,53\times$ debido al ancho de banda de memoria compartido, *hyperthreading* (16 hilos lógicos sobre núcleos físicos compartidos) y copias de vectores en `mi ++ md`.

2. **En `detectarConIndicePar`:**
   Sobre $T_1 = 41,03 + 113,44 + 39,97 + 181,20 + 0,03 = 375,67\text{ ms}$, sumando `parejasCandidatas` (`39,97 ms`), `ranking` (`0,03 ms`), la mitad no escalable de `huellasPar` (`20,52 ms`) y `indiceInvertido` (`113,44 ms`, cuya fusión final es secuencial y no gana paralelismo neto), la fracción secuencial medida sube a:
   $$f_{\text{índice}} = \frac{113,44 + 39,97 + 0,03 + 20,52}{375,67} = \frac{173,96}{375,67} \approx \mathbf{0,4631} \quad (46,31\,\%)$$
   Aplicando la Ley de Amdahl con $p = 16$:
   $$S_{\max}(16) = \frac{1}{0,4631 + \frac{1 - 0,4631}{16}} \approx \mathbf{2,01\times} \quad \left(\text{techo absoluto } \frac{1}{f} \approx \mathbf{2,16\times}\right)$$
   Esto demuestra matemáticamente por qué la versión con índice jamás puede alcanzar aceleraciones altas con esta arquitectura, y al descontar la sobrecarga de memoria de `fusionar`, explica el **$1,33\times$** medido en la Tabla 3.
