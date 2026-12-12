### Punto 2.5: `huella()` y `huellas( )`

La función genera un vector de huellas a partir de un corpus de documentos, manteniendo el orden original.

#### Especificación:

Sea un corpus:

$$
C=\langle d_0,d_1,\ldots,d_{n-1}\rangle
$$

La función debe devolver:

$$
H(C,k)=\langle huella(d_0,k),\ldots,huella(d_{n-1},k)\rangle
$$

#### Demostración.

La función recorre todos los documentos del corpus mediante una comprensión `for`.

En cada iteración ejecuta `huella(doc,k)` y utiliza `yield` para agregar el resultado al vector.

* Cada documento se procesa exactamente una vez.
* No se omite ningún documento.
* El orden de los resultados es el mismo que el orden del corpus.

Por lo tanto, si `huella` calcula correctamente la huella de cada documento, `huellas` devuelve el vector definido en la especificación.

### Punto 2.6: `jaccard( )`

La función calcula el índice de Jaccard de dos huellas mediante el tamaño de su intersección dividido entre el tamaño de su unión.

#### Especificación:

Sean dos huellas `A` y `B`:

$$
J(A,B)=
\begin{cases}
0.0 & \text{si } A=\emptyset \text{ y } B=\emptyset\\
\frac{|A\cap B|}{|A\cup B|} & \text{en otro caso}
\end{cases}
$$

#### Demostración.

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

### Punto 2.7: `parejas( )`

La función genera todas las parejas de índices `(i,j)` donde `i` es menor que `j`.

#### Especificación:

Para un entero `n` no negativo, se define el conjunto de parejas:

$$
P(n)=\{(i,j)\mid 0\leq i<j<n\}
$$

La cantidad de parejas debe ser:

$$
|P(n)|=\frac{n(n-1)}{2}
$$

#### Demostración.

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