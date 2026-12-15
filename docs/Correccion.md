## Punto 2.5: `huella( )` y `huellas( )`

### Corrección de `huella( )`

La función `huella` obtiene los fragmentos de un documento y los convierte en un conjunto. De esta manera, cada fragmento aparece una sola vez en la huella.

### Especificación:

Sea un documento `d` con vector de palabras `words` y sea `k` el tamaño de los fragmentos.

La huella debe contener exactamente los fragmentos generados a partir de las palabras del documento:

$$
huella(d,k)=fragmentos(words,k).toSet
$$

### Demostración.

La función realiza una coincidencia de patrones sobre el documento para obtener su identificador y su vector de palabras.

Después llama a `fragmentos(words,k)`, que genera los fragmentos correspondientes. Finalmente, aplica `toSet`, que convierte el resultado en un conjunto y elimina los elementos repetidos.

Por tanto, si `fragmentos` genera correctamente los fragmentos según su especificación, la función devuelve la huella esperada del documento.

La corrección de esta función depende de la implementación de `fragmentos`.

### Corrección de `huellas( )`

La función genera un vector de huellas a partir de un corpus de documentos, manteniendo el orden original.

### Especificación:

Sea un corpus:

$$
C=\langle d_0,d_1,\ldots,d_{n-1}\rangle
$$

La función debe devolver:

$$
H(C,k)=\langle huella(d_0,k),\ldots,huella(d_{n-1},k)\rangle
$$

### Demostración.

La función recorre todos los documentos del corpus mediante una comprensión `for`.

En cada iteración ejecuta `huella(doc,k)` y utiliza `yield` para agregar el resultado al vector.

* Cada documento se procesa exactamente una vez.
* No se omite ningún documento.
* El orden de los resultados es el mismo que el orden del corpus.

Por lo tanto, si `huella` calcula correctamente la huella de cada documento, `huellas` devuelve el vector definido en la especificación.

## Punto 2.6: `jaccard( )`

La función calcula el índice de Jaccard de dos huellas mediante el tamaño de su intersección dividido entre el tamaño de su unión.

### Especificación:

Sean dos huellas `A` y `B`:

$$
J(A,B)=
\begin{cases}
0.0 & \text{si } A=\emptyset \text{ y } B=\emptyset\\
\frac{|A\cap B|}{|A\cup B|} & \text{en otro caso}
\end{cases}
$$

### Demostración.

La función utiliza una expresión `match` para evaluar las dos huellas.

Caso 1: ambas huellas están vacías.

La especificación establece que el resultado debe ser `0.0`, evitando una división por cero.

Sin embargo, la implementación utiliza `set1.head.isEmpty` y `set2.head.isEmpty`.

Esta comprobación presenta un problema porque `head` intenta obtener el primer elemento de la colección. Si una huella está vacía, se produce una excepción.

Además, comprobar si el primer elemento está vacío no equivale a comprobar si toda la huella está vacía.

Por lo tanto, este caso no está correctamente implementado.

Caso 2: las huellas no están vacías.

La función realiza las siguientes operaciones:

* Calcula `set1 intersect set2`, obteniendo los elementos que aparecen en ambas huellas.
* Calcula `set1 union set2`, obteniendo los elementos de ambas huellas sin repetirlos.
* Obtiene el tamaño de la intersección y lo convierte a `Double`.
* Divide ese resultado entre el tamaño de la unión.

Cuando la unión no está vacía, el resultado coincide con la definición del índice de Jaccard.

Para cumplir completamente la especificación, la comprobación del primer caso debe realizarse con `set1.isEmpty && set2.isEmpty`.

## Punto 2.7: `parejas( )`

La función genera todas las parejas de índices `(i,j)` donde `i` es menor que `j`.

### Especificación:

Para un entero `n` no negativo, se define el conjunto de parejas:

$$
P(n)=\{(i,j)\mid 0\leq i<j<n\}
$$

La cantidad de parejas debe ser:

$$
|P(n)|=\frac{n(n-1)}{2}
$$

### Demostración.

La función construye primero un vector con los índices desde `0` hasta `n-1`.

Después recorre cada índice `i` del vector.

Para cada índice `i`, utiliza `dropWhile(_ != i)` para eliminar los elementos anteriores y llegar hasta el índice actual. Luego utiliza `drop(1)` para eliminar el propio índice y obtener solamente los índices posteriores.

La condición `if i < j` garantiza que todas las parejas cumplan la condición establecida en la especificación.

* Cada pareja generada contiene dos índices válidos.
* El primer índice siempre es menor que el segundo.
* Ninguna pareja se repite.
* Todas las combinaciones posibles se generan.

La cantidad de parejas corresponde a:

$$
(n-1)+(n-2)+\cdots+1
$$

Por lo tanto:

$$
|P(n)|=\frac{n(n-1)}{2}
$$

Para `n = 0` o `n = 1`, no existen parejas posibles y la función devuelve un vector vacío.

En consecuencia, `parejas` genera correctamente todas las parejas de índices que cumplen la especificación.

## Punto 2.9: `indiceInvertido( )`

La función `indiceInvertido` construye un mapa que relaciona cada fragmento con los índices de los documentos en los que aparece.

### Especificación:

Sea `hs` un vector de huellas. El índice invertido debe cumplir que, para cada fragmento `f`:

$$
I(f)=\{i \mid 0 \leq i < hs.size
\land f \in hs(i)\}
$$

Es decir, el conjunto asociado a un fragmento contiene exactamente los índices de las huellas que incluyen ese fragmento.

### Demostración.

La función comienza utilizando `zipWithIndex`, que asocia cada huella con su posición original en el vector.

Después utiliza `foldLeft` para recorrer todas las parejas formadas por una huella y su índice. Para cada una, realiza otro `foldLeft` que recorre los fragmentos de esa huella.

Para cada fragmento se ejecuta:

```scala
mapa.updated(
  fragmento,
  mapa.getOrElse(fragmento, Set.empty[Int]) + i
)
```

Esta operación obtiene el conjunto de índices asociado al fragmento. Si todavía no existe, utiliza un conjunto vacío. Después agrega el índice actual y actualiza el mapa.

**Caso inicial:**

El mapa comienza vacío. Por tanto, no contiene índices incorrectos y satisface la especificación para los fragmentos que todavía no han sido procesados.

**Paso inductivo:**

Suponiendo que el mapa contiene correctamente los índices de todos los fragmentos procesados, al procesar una nueva huella se agrega su índice a cada uno de sus fragmentos.

Como las huellas son conjuntos, cada fragmento se procesa una sola vez dentro de cada documento. Además, los índices se obtienen de `zipWithIndex`, por lo que corresponden a las posiciones originales.

Por tanto, el mapa mantiene la propiedad durante todo el recorrido.

Al finalizar, contiene para cada fragmento exactamente los documentos en los que aparece.

## Punto 2.10: `parejasCandidatas( )`

La función `parejasCandidatas` obtiene todas las parejas de documentos que comparten al menos un fragmento.

### Especificación:

Sea `idx` el índice invertido. El resultado debe contener exactamente las parejas de índices distintos que aparecen juntos en alguno de los conjuntos del índice.

$$
P=\bigcup_{f \in idx.keys}
\{(i,j)\mid i<j,\ i\in idx(f),\ j\in idx(f)\}
$$

Además, cada pareja debe aparecer una sola vez y el vector debe estar ordenado.

### Demostración.

La función recorre los valores del índice invertido mediante `idx.values`.

Cada valor es un conjunto de índices de documentos que comparten un fragmento.

Primero convierte el conjunto en un vector y lo ordena. Después utiliza `combinations(2)` para generar todas las combinaciones posibles de dos índices diferentes.

Como los índices están ordenados, cada combinación se obtiene en el orden correspondiente y se transforma en una pareja `(par(0), par(1))`.

**Cobertura de las parejas:**

Si dos documentos comparten un fragmento, sus índices pertenecen al mismo conjunto del índice invertido. Por tanto, `combinations(2)` genera la pareja correspondiente.

**Ausencia de parejas inválidas:**

Cada pareja generada proviene de un mismo conjunto del índice invertido. Por tanto, sus dos documentos comparten al menos un fragmento.

**Ausencia de duplicados:**

Una misma pareja puede generarse al recorrer distintos fragmentos compartidos. La operación `distinct` elimina esas repeticiones.

Finalmente, `sorted` ordena las parejas del resultado.

Por tanto, la función devuelve todas las parejas candidatas, sin duplicados y ordenadas.

## Punto 2.12: `detectarDirecto( )` y `detectarConIndice( )`

## Corrección de `detectarConIndice( )`

La función `detectarConIndice` coordina las funciones anteriores para obtener las mediciones de similitud entre documentos candidatos.

### Especificación:

Sea `c` un corpus, `k` el tamaño de los fragmentos, `umbral` el valor mínimo de similitud y `p` el parámetro utilizado por el ranking.

La función debe realizar la siguiente composición:

$$
hs=huellas(c,k)
$$

$$
idx=indiceInvertido(hs)
$$

$$
cand=parejasCandidatas(idx)
$$

$$
ms=similitudes(hs,cand)
$$

$$
resultado=ranking(ms,umbral,p)
$$

### Demostración.

La función ejecuta las operaciones en un orden secuencial.

**Primer paso:**

Calcula las huellas del corpus mediante `huellas(c,k)`. Cada posición del vector resultante corresponde al documento que ocupa esa misma posición en el corpus.

**Segundo paso:**

Construye el índice invertido con `indiceInvertido(hs)`. Este índice permite localizar los documentos que comparten fragmentos.

**Tercer paso:**

Obtiene las parejas candidatas mediante `parejasCandidatas(idx)`. Estas parejas corresponden a documentos que comparten al menos un fragmento.

**Cuarto paso:**

Calcula las similitudes de las parejas candidatas mediante `similitudes(hs,cand)`.

**Quinto paso:**

Aplica `ranking(ms,umbral,p)` para obtener el resultado final.

Como cada variable recibe el resultado de la operación anterior, la función mantiene la relación entre las huellas, los índices de los documentos, las parejas candidatas y sus mediciones.

Por tanto, la función realiza correctamente la composición del proceso, siempre que `huellas`, `similitudes` y `ranking` cumplan sus respectivas especificaciones.

La corrección de esta última función depende también de la implementación de `similitudes` y `ranking`, que no forman parte del código presentado.