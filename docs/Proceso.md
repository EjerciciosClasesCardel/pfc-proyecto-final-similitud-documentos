# Informe de Proceso — Proyecto Final: Similitud entre Documentos

## Punto 2.5: Calcular Huella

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

#### `huellas( )`

* Se recibe el corpus `c` y el valor `k`.
* Se recorre cada documento del corpus mediante `for`.
* Para cada documento se llama a `huella(doc,k)`.
* Se utiliza `yield` para guardar cada resultado.
* Se devuelve un vector con las huellas en el mismo orden del corpus.

### Diagrama de Llamados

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