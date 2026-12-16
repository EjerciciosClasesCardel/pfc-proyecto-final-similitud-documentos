# Informe de Proceso — Proyecto Final: Similitud entre Documentos

## Punto 2.5: Calcular Huella

### Definición del algoritmo - `huella`

```scala
def huella(d: Documento, k: Int): Huella = {
  d match{
    case (id: String, words: Vector[String]) => fragmentos(words,k).toSet
  }
}
```

La función recibe un documento y un tamaño de fragmento `k`. Extrae las palabras del documento, calcula sus fragmentos y los convierte en un conjunto para eliminar los elementos repetidos.

Recibe dos parámetros:
* `d`: documento del que se obtiene la huella.
* `k`: tamaño utilizado para generar los fragmentos.

### Definición del algoritmo - `huellas`

```scala
def huellas(c: Corpus, k: Int): Vector[Huella] = {
  for (doc <- c) yield huella(doc,k)
}
```

La función `huellas` recibe un corpus y un valor `k`. Recorre todos los documentos del corpus y calcula una huella para cada uno mediante la función `huella(doc,k)`.

Los resultados se generan en un nuevo vector, conservando el mismo orden de los documentos originales.

Recibe dos parámetros:

* `c`: Corpus de documentos que se deben procesar.
* `k`: Parámetro utilizado para calcular cada huella.

### Explicación paso a paso

#### `huella( )`

1. Recibe un documento y el tamaño de fragmento `k`.
2. Obtiene el vector de palabras del documento.
3. Llama a `fragmentos(words, k)` para generar los fragmentos.
4. Convierte el resultado en un conjunto mediante `toSet`.
5. Devuelve la huella del documento.

#### `huellas( )`

* Se recibe el corpus `c` y el valor `k`.
* Se recorre cada documento del corpus mediante `for`.
* Para cada documento se llama a `huella(doc,k)`.
* Se utiliza `yield` para guardar cada resultado.
* Se devuelve un vector con las huellas en el mismo orden del corpus.

### Diagrama de Llamados

#### `huella`

```mermaid
sequenceDiagram
    participant U as Usuario
    participant H as huella
    participant F as fragmentos

    U->>H: huella(d, k)
    H->>H: Obtener palabras del documento
    H->>F: fragmentos(words, k)
    F-->>H: Vector de fragmentos
    H->>H: Convertir a Set con toSet
    H-->>U: Huella
```

### `huellas`

```mermaid
sequenceDiagram
    participant U as Usuario
    participant H as huellas
    participant C as Corpus
    participant F as huella

    U->>H: huellas(c, k)
    H->>C: Recorrer documentos
    loop Por cada documento
        C-->>H: doc
        H->>F: huella(doc, k)
        F-->>H: Resultado de la huella
        H->>H: Agregar resultado al Vector
    end
    H-->>U: Vector de huellas
```

## Punto 2.6: Medir similtud entre 2 huellas

### Definición del algoritmo - `jaccard`

```scala
def jaccard(h1: Huella, h2: Huella): Double = {
  (h1,h2) match{
    case (set1, set2) if set1.head.isEmpty && set2.head.isEmpty => 0.0
    case (set1, set2) => (set1 intersect set2).size.toDouble / (set1 union set2).size
  }
}
```

La función `jaccard` recibe dos huellas y calcula su índice de Jaccard, que corresponde al tamaño de la intersección dividido entre el tamaño de la unión.

Primero comprueba si las dos huellas cumplen la condición de vacías. Si se cumple, devuelve `0.0` para evitar una división por cero.

Si no se cumple, calcula la intersección y la unión de ambas huellas. Después divide el tamaño de la intersección entre el tamaño de la unión, convirtiendo el numerador a `Double` para obtener un resultado decimal.

Recibe dos parámetros:

* `h1`: Primera huella que se va a comparar.
* `h2`: Segunda huella que se va a comparar.

### Explicación paso a paso

#### `jaccard( )`

* Se reciben las dos huellas `h1` y `h2`.
* Se utiliza `match` para evaluar ambas huellas.
* Se comprueba la condición `set1.head.isEmpty && set2.head.isEmpty`.
* Si se cumple, se devuelve `0.0`.
* Si no se cumple, se calcula la intersección mediante `intersect`.
* Se calcula la unión mediante `union`.
* Se divide el tamaño de la intersección entre el tamaño de la unión.
* Se devuelve el resultado como `Double`.

### Diagrama de Llamados

```mermaid
sequenceDiagram
    participant U as Usuario
    participant J as jaccard

    U->>J: jaccard(h1, h2)
    J->>J: Comprobar set1.head.isEmpty y set2.head.isEmpty

    alt Ambos primeros elementos están vacíos
        J-->>U: 0.0
    else En otro caso
        J->>J: Calcular intersección
        J->>J: Calcular unión
        J->>J: Dividir tamaños
        J-->>U: Resultado Double
    end
```

## Punto 2.7: Generar parejas

### Definición del algoritmo - `parejas`

```scala
def parejas(n: Int): Vector[Pareja] = {
  val rango = (0 until n).toVector

  for{
    i <- rango
    j <- rango.dropWhile(_ != i).drop(1)
    if i < j
  } yield new Pareja(i,j)
}
```

La función `parejas` recibe un entero `n` y genera todas las parejas posibles de índices `(i,j)` donde `i` es menor que `j`.

Primero construye un rango desde `0` hasta `n-1` y lo convierte en un vector.

Después recorre cada índice `i` y obtiene los índices posteriores mediante `dropWhile` y `drop(1)`. Finalmente, comprueba que `i < j` y construye un objeto `Pareja` por cada combinación válida.

Recibe un parámetro:

* `n`: Número de elementos para los que se deben generar las parejas.

### Explicación paso a paso

#### `parejas( )`

* Se comprueba el valor recibido mediante la construcción del rango `0 until n`.
* Se convierte el rango en un vector.
* Se recorre cada índice `i`.
* Se utiliza `dropWhile(_ != i)` para llegar hasta el índice actual.
* Se utiliza `drop(1)` para obtener solamente los índices posteriores.
* Se comprueba que `i < j`.
* Se crea una nueva pareja mediante `new Pareja(i,j)`.
* Se devuelve un vector con todas las parejas generadas.

### Ejemplo de ejecución

Para `parejas(4)`, el rango generado es:

```scala
Vector(0, 1, 2, 3)
```

Las parejas obtenidas son:

```scala
Vector(
  Pareja(0,1),
  Pareja(0,2),
  Pareja(0,3),
  Pareja(1,2),
  Pareja(1,3),
  Pareja(2,3)
)
```

La cantidad de parejas generadas corresponde a:

$$
\frac{n(n-1)}{2}
$$

### Diagrama de llamados

```mermaid
sequenceDiagram
    participant U as Usuario
    participant P as parejas

    U->>P: parejas(n)
    P->>P: Crear rango (0 until n).toVector

    loop Por cada índice i
        P->>P: Obtener índices posteriores j
        loop Por cada índice j
            P->>P: Comprobar si i < j
            alt i < j
                P->>P: Crear Pareja(i, j)
                P->>P: Agregar pareja al resultado
            end
        end
    end

    P-->>U: Vector de parejas
```

## Punto 2.9: Construyendo el Indice Invertido

### Definición del algoritmo - `indiceInvertido`

```scala
def indiceInvertido(hs: Vector[Huella]): Indice = {
  hs.zipWithIndex.foldLeft(Map.empty[Fragmento,Set[Int]]){
    case (indice, (huella, i)) =>
      huella.foldLeft(indice) {
        case (mapa, fragmento) =>
          mapa.updated(
            fragmento,
            mapa.getOrElse(fragmento, Set.empty[Int]) + i
          )
      }
  }
}
```

La función construye un índice invertido a partir de las huellas de los documentos. Cada fragmento se relaciona con el conjunto de posiciones de los documentos en los que aparece.

Primero se utiliza `zipWithIndex` para asociar cada huella con el índice de su documento. Después, mediante `foldLeft`, se recorren las huellas y sus fragmentos. Para cada fragmento se actualiza el mapa, agregando el índice del documento correspondiente.

Recibe un parámetro:
* `hs`: vector de huellas de los documentos.

### Explicación paso a paso

#### `indiceInvertido( )`

1. Recibe el vector de huellas.
2. Utiliza `zipWithIndex` para asociar cada huella con su posición.
3. Inicializa un mapa vacío.
4. Recorre cada huella y sus fragmentos.
5. Para cada fragmento, obtiene el conjunto de documentos donde aparece.
6. Agrega el índice del documento al conjunto correspondiente.
7. Devuelve el índice invertido construido.

### Diagrama de llamados

```mermaid
sequenceDiagram
    participant U as Usuario
    participant I as indiceInvertido
    participant H as Huellas
    participant M as Mapa

    U->>I: indiceInvertido(hs)
    I->>I: Asociar huellas con índices
    I->>M: Crear mapa vacío

    loop Por cada huella con su índice
        I->>H: Recorrer fragmentos de la huella
        loop Por cada fragmento
            I->>M: Obtener conjunto de documentos
            M-->>I: Conjunto actual
            I->>M: Agregar índice y actualizar mapa
        end
    end

    I-->>U: Índice invertido
```

## Punto 2.10: Descarte de parejas sin similitudes

### Definición del algoritmo - `parejasCandidatas`

```scala
def parejasCandidatas(idx: Indice): Vector[Pareja] = {
  idx.values.toVector.flatMap(documentos =>
    documentos.toVector.sorted.combinations(2).map(par =>(par(0),par(1)))).distinct.sorted
}
```

La función obtiene las parejas de documentos que comparten al menos un fragmento. Para ello, recorre los conjuntos de índices almacenados en el índice invertido y genera todas las combinaciones de dos documentos.

Los índices se ordenan antes de generar las combinaciones. Finalmente, se eliminan las parejas repetidas con `distinct` y se ordena el resultado con `sorted`.

Recibe un parámetro:
* `idx`: índice invertido que relaciona cada fragmento con los documentos en los que aparece.

### Explicación paso a paso

#### `parejasCandidatas( )`

1. Recibe el índice invertido.
2. Obtiene los conjuntos de documentos asociados a cada fragmento.
3. Convierte cada conjunto en un vector y ordena sus índices.
4. Genera todas las combinaciones de dos documentos.
5. Convierte cada combinación en una pareja.
6. Elimina las parejas repetidas.
7. Ordena las parejas y devuelve el vector resultante.

### Diagrama de llamados

```mermaid
sequenceDiagram
    participant U as Usuario
    participant P as parejasCandidatas
    participant I as Índice invertido

    U->>P: parejasCandidatas(idx)
    P->>I: Obtener valores del índice
    I-->>P: Conjuntos de documentos

    loop Por cada conjunto de documentos
        P->>P: Convertir a Vector
        P->>P: Ordenar índices
        P->>P: Generar combinaciones de 2
        P->>P: Convertir combinaciones en parejas
    end

    P->>P: Eliminar parejas repetidas
    P->>P: Ordenar parejas
    P-->>U: Vector de parejas candidatas
```

## Punto 2.12: Las dos soluciones completas

### Definición del algoritmo - `detectarConIndice`

```scala
def detectarConIndice(c: Corpus, k: Int, umbral: Double,
                        p: Int): Vector[Medicion] = {
  val hs = huellas(c, k)
  val idx = indiceInvertido(hs)
  val cand = parejasCandidatas(idx)
  val ms = similitudes(hs, cand)
  ranking(ms, umbral, p)
}
```

La función coordina el proceso de detección utilizando el índice invertido. Primero obtiene las huellas de los documentos, después construye el índice y genera las parejas candidatas. A continuación calcula las similitudes de esas parejas y aplica el ranking para obtener las mediciones que cumplen con el umbral indicado.

Recibe cuatro parámetros:
* `c`: corpus de documentos que se va a analizar.
* `k`: tamaño de los fragmentos.
* `umbral`: valor mínimo de similitud requerido.
* `p`: parámetro utilizado por la función `ranking`.


### Explicación paso a paso

#### `detectarConIndice( )`

1. Recibe el corpus, el tamaño de fragmento, el umbral y el parámetro `p`.
2. Calcula las huellas de todos los documentos.
3. Construye el índice invertido.
4. Obtiene las parejas candidatas.
5. Calcula las similitudes de las parejas candidatas.
6. Aplica el ranking con el umbral y el parámetro `p`.
7. Devuelve las mediciones obtenidas.


### Diagrama de llamados

```mermaid
sequenceDiagram
    participant U as Usuario
    participant D as detectarConIndice
    participant H as huellas
    participant I as indiceInvertido
    participant P as parejasCandidatas
    participant S as similitudes
    participant R as ranking

    U->>D: detectarConIndice(c, k, umbral, p)
    D->>H: huellas(c, k)
    H-->>D: Vector de huellas
    D->>I: indiceInvertido(hs)
    I-->>D: Índice invertido
    D->>P: parejasCandidatas(idx)
    P-->>D: Parejas candidatas
    D->>S: similitudes(hs, cand)
    S-->>D: Vector de similitudes
    D->>R: ranking(ms, umbral, p)
    R-->>D: Vector de mediciones
    D-->>U: Resultado final
```
# Informe de procesos

Fundamentos de Programación Funcional y Concurrente — Proyecto final: detección
de similitud entre documentos.

Este informe muestra cómo se ejecutan, paso a paso, las funciones del proyecto.
Cada sección dice quién la escribió. Las secciones de las funciones que no están
aquí las completa el integrante que las implementó.

## 1. `normalizar`

```scala
def normalizar(texto: String): Vector[String] = {
  texto.toLowerCase.map(c => if (c.isLetterOrDigit) c else ' ')
    .split(' ')
    .filter(_.nonEmpty)
    .toVector
}
```

`normalizar` no es recursiva: es una tubería de cuatro transformaciones, y cada
una recibe el resultado de la anterior. La traza con `"El gato, duerme!"` es:

| Paso | Operación | Resultado |
|---|---|---|
| 0 | entrada | `"El gato, duerme!"` |
| 1 | `toLowerCase` | `"el gato, duerme!"` |
| 2 | `map(c => if (c.isLetterOrDigit) c else ' ')` | `"el gato  duerme "` (la coma y el signo `!` pasan a ser espacios) |
| 3 | `split(' ')` | `Array("el", "gato", "", "duerme")` (el espacio doble deja una cadena vacía en el medio; la vacía del final la descarta `split`) |
| 4 | `filter(_.nonEmpty)` | `Array("el", "gato", "duerme")` |
| 5 | `toVector` | `Vector("el", "gato", "duerme")` |

Dos casos que conviene seguir porque cambian lo que hace `split`:

- `""` produce `Array()` en el paso 3, porque `split` de Scala descarta las
  cadenas vacías del final y aquí todo lo es. El resultado es `Vector()`.
- `"...,;!"` produce solo espacios en el paso 2, `split` tampoco devuelve nada y
  el resultado es `Vector()`.

## 2. `fragmentos` 

```scala
def fragmentos(ts: Vector[String], k: Int): Vector[Fragmento] = {
  @scala.annotation.tailrec
  def aux(resto: Vector[String], acc: Vector[Fragmento]): Vector[Fragmento] = {
    if (resto.isEmpty || resto.length < k) acc
    else aux(resto.tail, acc :+ resto.take(k))
  }
  aux(ts, Vector())
}
```

`aux` lleva dos argumentos:

- `resto`: las palabras que todavía no se han dejado atrás. Se parte de `ts`, y
  en cada llamada se le quita la primera palabra con `tail`.
- `acc`: los fragmentos ya recogidos, en el orden en que se recogieron.

**Caso base:** si `resto` tiene menos de `k` palabras, ya no cabe otra ventana
completa y se devuelve `acc`.

**Caso recursivo:** la ventana que empieza en la primera palabra de `resto` es
`resto.take(k)`. Se agrega al final de `acc` y se sigue con `resto.tail`.

### Pila de llamados sobre un documento corto

Se usa el documento `d0` del ejemplo 1 del enunciado con `k = 3`:
`ts = Vector("el", "gato", "duerme", "en", "el", "sofa")`, de 6 palabras. Se
esperan $6 - 3 + 1 = 4$ fragmentos.

| Llamada | `resto` | Palabras en `resto` | Fragmento que se agrega | Fragmentos en `acc` |
|---|---|---|---|---|
| `aux(r0, acc0)` | `el gato duerme en el sofa` | 6 | `[el, gato, duerme]` | 0 → 1 |
| `aux(r1, acc1)` | `gato duerme en el sofa` | 5 | `[gato, duerme, en]` | 1 → 2 |
| `aux(r2, acc2)` | `duerme en el sofa` | 4 | `[duerme, en, el]` | 2 → 3 |
| `aux(r3, acc3)` | `en el sofa` | 3 | `[en, el, sofa]` | 3 → 4 |
| `aux(r4, acc4)` | `el sofa` | 2 (< 3) | ninguno: caso base | devuelve `acc4`, de 4 |

El resultado tiene los 4 fragmentos esperados, y el primero es
`Vector("el", "gato", "duerme")`.

```mermaid
sequenceDiagram
    participant F as fragmentos(ts, 3)
    participant A0 as aux(r0, acc0)
    participant A1 as aux(r1, acc1)
    participant A2 as aux(r2, acc2)
    participant A3 as aux(r3, acc3)
    participant A4 as aux(r4, acc4)

    F->>A0: llamada inicial, resto de 6 palabras
    A0->>A1: tail call, agrega el gato duerme
    A1->>A2: tail call, agrega gato duerme en
    A2->>A3: tail call, agrega duerme en el
    A3->>A4: tail call, agrega en el sofa
    A4-->>F: caso base, devuelve acc4 con 4 fragmentos
```

`aux` está anotada con `@scala.annotation.tailrec`: la llamada recursiva es lo
último que hace, así que el compilador la convierte en un ciclo y la pila no
crece. En el diagrama los cuatro `tail call` reutilizan el mismo marco de pila,
y no quedan cuatro marcos esperando el resultado de la llamada siguiente. Si
`aux` fuera recursiva normal, quedarían apilados 5 marcos para este documento
de 6 palabras, y en general uno por cada fragmento más uno.

Otros dos casos para seguir:

- `fragmentos(Vector("a", "b"), 3)`: la primera llamada ya cumple
  `resto.length < k`, devuelve `Vector()` sin ninguna llamada recursiva.
- `fragmentos(Vector("a", "b", "c"), 3)`: una llamada agrega `[a, b, c]`, la
  siguiente tiene `resto = Vector("b", "c")` y termina. Queda
  `Vector(Vector("a", "b", "c"))`.

## 3. Las expresiones `for` del proyecto

Las funciones de DilanG26 (`normalizar` y `fragmentos`) no usan `for`. Se
documentan aquí las dos expresiones `for` que hay hoy en `Similitud.scala`, para
que el informe quede completo. Quien las escribió debe revisar esta sección.

**`huellas`** (un generador y `yield`):

```scala
for (doc <- c) yield huella(doc, k)
```

El compilador la traduce a un `map`:

```scala
c.map(doc => huella(doc, k))
```

**`parejas`** (dos generadores y un filtro):

```scala
for {
  i <- rango
  j <- rango.dropWhile(_ != i).drop(1)
  if i < j
} yield new Pareja(i, j)
```

Un `for` con dos generadores se traduce a un `flatMap` para el primero y un
`map` para el último. El filtro `if` se traduce a `withFilter`:

```scala
rango.flatMap(i =>
  rango.dropWhile(_ != i).drop(1)
    .withFilter(j => i < j)
    .map(j => new Pareja(i, j)))
```

Con `n = 3`, `rango = Vector(0, 1, 2)`:

| `i` | `rango.dropWhile(_ != i).drop(1)` | Parejas que salen |
|---|---|---|
| 0 | `Vector(1, 2)` | `(0,1)`, `(0,2)` |
| 1 | `Vector(2)` | `(1,2)` |
| 2 | `Vector()` | ninguna |

El `flatMap` junta las listas en orden y queda
`Vector((0,1), (0,2), (1,2))`. La condición `i < j` siempre se cumple, porque
`dropWhile(...).drop(1)` solo deja valores posteriores a `i`.


## 5. `similitudesPar`

```scala
def similitudesPar(hs: Vector[Huella], ps: Vector[Pareja],
                   corte: Int): Vector[Medicion] = {
  if (ps.length <= corte || ps.length <= 1) similitudes(hs, ps)
  else {
    val (izquierda, derecha) = ps.splitAt(ps.length / 2)
    val (mi, md) = parallel(
      similitudesPar(hs, izquierda, corte),
      similitudesPar(hs, derecha, corte))
    mi ++ md
  }
}
```

Hay paralelismo de tareas con dividir y vencer: se parte el vector de parejas
en dos mitades, cada una se calcula en paralelo, y se repite hasta que el
vector tiene `corte` parejas o menos, momento en el que se resuelve con
`similitudes` en secuencial.

La condición `ps.length <= 1` evita que la recursión se cuelgue con un `corte`
cero o negativo: un vector de 0 o 1 parejas no se puede partir en dos mitades
más pequeñas.

Traza con las 6 parejas del ejemplo 2, `ps = parejas(4)`, y `corte = 2`:

| Llamada | Parejas | ¿`<= corte`? | Qué hace |
|---|---|---|---|
| raíz | `(0,1) (0,2) (0,3) (1,2) (1,3) (2,3)` | no (6 > 2) | parte en 3 y 3 |
| izquierda | `(0,1) (0,2) (0,3)` | no (3 > 2) | parte en 1 y 2 |
| izquierda-izquierda | `(0,1)` | sí | `similitudes` en secuencial |
| izquierda-derecha | `(0,2) (0,3)` | sí | `similitudes` en secuencial |
| derecha | `(1,2) (1,3) (2,3)` | no (3 > 2) | parte en 1 y 2 |
| derecha-izquierda | `(1,2)` | sí | `similitudes` en secuencial |
| derecha-derecha | `(1,3) (2,3)` | sí | `similitudes` en secuencial |

```mermaid
graph TD
    R["similitudesPar, 6 parejas"] --> L["3 parejas: (0,1) (0,2) (0,3)"]
    R --> D["3 parejas: (1,2) (1,3) (2,3)"]
    L --> LL["1 pareja: (0,1)"]
    L --> LD["2 parejas: (0,2) (0,3)"]
    D --> DL["1 pareja: (1,2)"]
    D --> DD["2 parejas: (1,3) (2,3)"]
```

Las cuatro hojas se calculan con `similitudes` y los resultados se concatenan al
subir, siempre izquierda antes que derecha. Así el orden final es el de `ps`.
Un `corte` mayor que 6 haría que la raíz fuera una hoja y no habría
paralelismo; un `corte` de 1 llevaría el reparto hasta una pareja por tarea.

---

## 6. `similitudes` *(Georsuans Sebastián Giraldo)*

```scala
def similitudes(hs: Vector[Huella], ps: Vector[Pareja]): Vector[Medicion] = {
  ps.map { case (i, j) => (i, j, jaccard(hs(i), hs(j))) }
}
```

`similitudes` emplea la función de alto orden `map` sobre el vector de parejas `ps` junto con reconocimiento de patrones `(i, j)`. Transforma declarativamente cada pareja $(i, j)$ en una medición $(i, j, J(hs(i), hs(j)))$, preservando el tamaño y el orden exacto de `ps`.

Traza sobre el Ejemplo 1 del enunciado con $k = 3$ (`ps = Vector((0, 1), (0, 2), (1, 2))`):

| Paso en `map` | Pareja `(i, j)` | Llamado interno | Medición producida |
|---|---|---|---|
| Elemento 0 | `(0, 1)` | `jaccard(hs(0), hs(1))` $= 2 / 6$ | `(0, 1, 0.3333333333333333)` |
| Elemento 1 | `(0, 2)` | `jaccard(hs(0), hs(2))` $= 0 / 7$ | `(0, 2, 0.0)` |
| Elemento 2 | `(1, 2)` | `jaccard(hs(1), hs(2))` $= 0 / 7$ | `(1, 2, 0.0)` |

```mermaid
flowchart LR
    PS["ps: Vector((0,1), (0,2), (1,2))"] --> M["ps.map: desestructura (i, j)"]
    HS["hs: Vector(h0, h1, h2)"] --> J["jaccard(hs(i), hs(j))"]
    M --> J
    J --> OUT["Vector((0,1, 0.333), (0,2, 0.0), (1,2, 0.0))"]
```

---

## 7. `ranking` *(Georsuans Sebastián Giraldo)*

```scala
def ranking(ss: Vector[Medicion], umbral: Double, p: Int): Vector[Medicion] = {
  ss.filter { case (_, _, sim) => sim >= umbral }
    .sortBy { case (i, j, sim) => (-sim, i, j) }
    .take(p)
}
```

Encadena tres funciones de alto orden sin estado mutable:
1. `filter`: conserva únicamente las mediciones cuya similitud alcanza `umbral`.
2. `sortBy`: proyecta cada medición a `(-sim, i, j)`. El signo negativo ordena de mayor a menor similitud, y `(i, j)` desempata lexicográficamente para que el resultado no dependa del orden de llegada.
3. `take(p)`: trunca el resultado a los primeros `p` elementos.

Traza con `ss = Vector((0, 2, 0.20), (1, 3, 0.75), (0, 1, 0.75), (2, 3, 0.50))`, `umbral = 0.30` y `p = 2`:

| Etapa | Operación | Resultado |
|---|---|---|
| 0 | Entrada `ss` | `Vector((0,2, 0.20), (1,3, 0.75), (0,1, 0.75), (2,3, 0.50))` |
| 1 | `filter(sim >= 0.30)` | `Vector((1,3, 0.75), (0,1, 0.75), (2,3, 0.50))` |
| 2 | `sortBy((-sim, i, j))` | `Vector((0,1, 0.75), (1,3, 0.75), (2,3, 0.50))` |
| 3 | `take(2)` | `Vector((0,1, 0.75), (1,3, 0.75))` |

---

## 8. `detectarDirecto` y `detectarDirectoPar` *(Georsuans Sebastián Giraldo)*

```scala
def detectarDirecto(c: Corpus, k: Int, umbral: Double,
                    p: Int): Vector[Medicion] = {
  val hs = huellas(c, k)
  val ps = parejas(c.length)
  val ms = similitudes(hs, ps)
  ranking(ms, umbral, p)
}

def detectarDirectoPar(c: Corpus, k: Int, umbral: Double, p: Int,
                       corte: Int): Vector[Medicion] = {
  val hs = huellasPar(c, k)
  val ps = parejas(c.length)
  val ms = similitudesPar(hs, ps, corte)
  ranking(ms, umbral, p)
}
```

- `detectarDirecto` compone secuencialmente las cuatro etapas de la solución exhaustiva (`huellas` $\rightarrow$ `parejas` $\rightarrow$ `similitudes` $\rightarrow$ `ranking`).
- `detectarDirectoPar` sustituye las dos etapas costosas por sus equivalentes paralelas: `huellasPar` (paralelismo de datos sobre el corpus) y `similitudesPar` (paralelismo de tareas con dividir y vencer hasta `corte` sobre las $n(n-1)/2$ parejas), manteniendo `parejas` y `ranking` en secuencial por su costo despreciable frente a las intersecciones de conjuntos.

```mermaid
sequenceDiagram
    participant U as Usuario
    participant DP as detectarDirectoPar
    participant HP as huellasPar
    participant P as parejas
    participant SP as similitudesPar
    participant R as ranking

    U->>DP: detectarDirectoPar(c, k, umbral, p, corte)
    DP->>HP: huellasPar(c, k) [parallel 2 mitades]
    HP-->>DP: hs (Vector de Huellas)
    DP->>P: parejas(c.length)
    P-->>DP: ps (n(n-1)/2 parejas)
    DP->>SP: similitudesPar(hs, ps, corte) [divide y vencerás]
    SP-->>DP: ms (mediciones completas)
    DP->>R: ranking(ms, umbral, p)
    R-->>DP: Top p mediciones >= umbral
    DP-->>U: Resultado final
```