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