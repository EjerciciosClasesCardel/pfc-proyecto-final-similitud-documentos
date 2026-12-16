# Informe de paralelización

Reemplace el contenido de este archivo por el informe de su equipo. La forma de
las tablas y las preguntas que hay que responder son las del enunciado.

## Qué se paralelizó

Explique, función por función, qué se reparte y cómo. Diga dónde hay
paralelismo de datos, donde cada documento se resume por separado, y dónde hay
paralelismo de tareas, donde se parte en dos el trabajo y se vuelve a partir
hasta el corte.

Diga también qué decidió no paralelizar y por qué.

## Condiciones de la medición

| Parámetro | Valor |
|---|---|
| Palabras por documento, `t` | |
| Vocabulario, `v` | |
| Tamaño de fragmento, `k` | |
| Corte | |
| Núcleos de la máquina | |
| Versión de la JVM | |

Diga cuántas veces midió cada punto y si reporta la mediana o el promedio. Una
sola corrida no sirve: la primera paga la compilación de la JVM.

## Tabla 1: la solución directa contra su versión paralela

| Docs `n` | Secuencial (ms) | Paralela (ms) | Aceleración (%) |
|---|---|---|---|
| 50 | | | |
| 100 | | | |
| 200 | | | |
| 400 | | | |

## Tabla 2: los dos algoritmos secuenciales, y cuántas parejas sobreviven

| Docs `n` | Parejas totales | Candidatas | Directo (ms) | Con índice (ms) |
|---|---|---|---|---|
| 50 | | | | |
| 100 | | | | |
| 200 | | | | |
| 400 | | | | |

## Tabla 3: la solución con índice, secuencial contra paralela

Esta es la que falta en el enunciado y la que suele dar la sorpresa. Mídala.

| Docs `n` | Con índice (ms) | Con índice paralela (ms) | Aceleración (%) |
|---|---|---|---|
| 50 | | | |
| 100 | | | |
| 200 | | | |
| 400 | | | |

## Análisis

Responda cada punto con los números de sus tablas a la vista:

1. En qué tamaños de `(n, t)` el paralelismo gana, y en qué tamaños la
   sobrecarga de crear tareas pesa más que el trabajo repartido.
2. Qué valor de corte funciona mejor en su máquina, y por qué ese.
3. Qué efecto tienen el vocabulario `v` y el tamaño de fragmento `k` sobre el
   número de parejas candidatas, con la fracción de supervivencia medida.
4. Cuál de los dos cambios rinde más, el índice invertido o el paralelismo.
5. Si las dos ganancias se acumulan. Aplique el índice y el paralelismo a la vez
   y compare contra aplicar solo el índice. Si la aceleración que traía el
   paralelismo se desvanece, explique a dónde se fue el trabajo: qué parte del
   cálculo domina el tiempo cuando el índice ya descartó la mayoría de las
   parejas, y por qué esa parte no se está repartiendo.
6. Cuál es el techo de aceleración de su implementación según la ley de Amdahl,
   y cómo se compara con lo que midió.

La fracción secuencial que entra en la ley de Amdahl no se supone: se mide.
Diga de dónde sacó la suya.

# Informe de paralelización

Este informe sigue la forma del enunciado. La sección "Qué se paralelizó" tiene
la parte de `huellasPar` y `similitudesPar`, escrita por DilanG26. Las demás
funciones paralelas las completa quien las implementó, y las tablas se llenan
con las mediciones del equipo.

## Qué se paralelizó

### `huellasPar`: paralelismo de datos 

Cada documento se resume por separado, sin depender de los demás. El corpus se
parte en dos mitades con `splitAt(c.length / 2)`, y cada mitad se resume con
`huellas` en una tarea propia, con `parallel`. Los resultados se concatenan con
la mitad izquierda primero, así que el orden es el del corpus.

Se hace una sola partición, sin recursión. Por eso `huellasPar` crea solo dos
tareas, y la aceleración que puede dar queda limitada a 2, aunque la máquina
tenga más núcleos. El trabajo total es proporcional a $n \cdot t$ y la
sobrecarga es la de una sola tarea, así que con un corpus grande esa sobrecarga
pesa poco frente al trabajo repartido.

### `similitudesPar`: paralelismo de tareas, dividir y vencer 

Aquí está el grueso del trabajo: hay $n(n-1)/2$ parejas por comparar y cada
comparación es un índice de Jaccard sobre dos conjuntos. El vector de parejas se
parte en dos mitades que se calculan en paralelo, y cada mitad se vuelve a
partir, hasta que el vector tiene `corte` parejas o menos. Entonces se resuelve
con `similitudes` en secuencial. Las mitades se concatenan en orden, y así el
resultado es el de `ps`.

El parámetro `corte` controla el compromiso entre paralelismo y sobrecarga:

- Con un `corte` muy pequeño (por ejemplo 1) se crea una tarea por pareja. Hay
  mucho paralelismo pero el costo de crear y esperar tareas puede superar el
  trabajo de comparar dos conjuntos pequeños.
- Con un `corte` mayor o igual que el número de parejas no se reparte nada: la
  función es `similitudes` con una condición de más.

Las hojas del árbol de llamadas leen `hs` pero no lo modifican. Como `hs` es un
`Vector` inmutable y `jaccard` es pura, las tareas no necesitan coordinación.

### Lo que no se paralelizó en estas dos funciones

- Dentro de cada hoja de `similitudesPar` no se paraleliza: es el caso base que
  el `corte` decide que es demasiado pequeño para repartir.
- En `huellasPar` no se parte cada mitad otra vez. Con el corpus del enunciado
  ($n$ en el orden de las decenas o centenas) el trabajo por documento es
  pequeño, y partir más solo añadiría sobrecarga. Si la medición muestra que
  con $n$ grande una sola partición se queda corta, el siguiente paso sería
  partir recursivamente hasta un tamaño de corte, como en `similitudesPar`.

### Funciones pendientes de documentar

`fusionar`, `indiceInvertidoPar`, `detectarDirectoPar` y `detectarConIndicePar`:
las completa quien las implementó.
