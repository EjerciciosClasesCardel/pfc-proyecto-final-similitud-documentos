# Informe de corrección

El resultado es un vector de ternas $(i,j,s)$ con $i<j$. Los identificadores de texto pueden repetirse porque el algoritmo distingue documentos por **posición**. Suponemos $k\ge1$, $0\le\tau\le1$ y $p\ge1$. El desempate usa primero $i$ y luego $j$, ambos en orden creciente.

## De texto a huellas

**Normalización.** Después de pasar el texto a minúsculas con una configuración regional fija, el patrón reconoce cada bloque maximal y no vacío de letras o dígitos decimales Unicode. Dos bloques consecutivos están separados por al menos un carácter que queda fuera del patrón. Recorrer las coincidencias de izquierda a derecha conserva el orden e incluye exactamente las palabras solicitadas. Por ejemplo, «ÁRBOL_7» produce $\langle árbol,7\rangle$.

**Fragmentos.** Sea $t$ la longitud de la entrada y $m=\max(0,t-k+1)$. Para $0\le j<m$, sea $g_j=ts[j:j+k]$, con extremo derecho excluido. Probamos por inducción sobre las llamadas que el estado de `avanzar` satisface

$$
0\le i\le m,\qquad A=\langle g_0,\ldots,g_{i-1}\rangle.
$$

En la llamada inicial $i=0$ y $A$ está vacío. Si $i<m$, todavía caben $k$ palabras. Sustituir el cuerpo de la función en ese estado da $\operatorname{avanzar}(i+1,A\,\Vert\,\langle g_i\rangle)$, que conserva el invariante. La cantidad $m-i$ decrece en uno hasta cero. Al terminar, $A$ contiene todas las ventanas completas en orden. Esto también cubre $t<k$, donde la primera llamada entrega el vector vacío.

**Huella y huellas.** Convertir las $m$ ventanas a conjunto elimina todas las apariciones posteriores de cada fragmento. Por tanto $|H_k(d)|\le m$, con igualdad exactamente cuando las ventanas son distintas dos a dos. Para $t\ge k$ obtenemos la cota del enunciado, $t-k+1$. Para $t<k$ la huella tiene tamaño cero. Es importante usar el máximo con cero porque, por ejemplo, un documento de una palabra con $k=4$ tendría una cota negativa. Finalmente, `map` aplica este resultado a cada documento una vez, de modo que la entrada $i$ de `huellas` es $H_k(d_i)$.

## Medición, índice y ranking

**Jaccard.** Contar los elementos de la huella más pequeña presentes en la otra da $a=|A\cap B|$. La unión tiene $u=|A|+|B|-a$ elementos. Si $u>0$, la división en punto flotante calcula $a/u$. Si $u=0$, ambas huellas están vacías y el programa aplica el valor convencional $0$.

**Parejas y similitudes.** Para cada $i$ entre 0 y $n-1$, el generador interior recorre $j=i+1,\ldots,n-1$. Cada pareja válida tiene un único origen y el número total es $\sum_{i=0}^{n-1}(n-1-i)=n(n-1)/2$. `similitudes` transforma la pareja en $(i,j,J(H_i,H_j))$. Al aplicar `map` al vector recibido preserva incluso un orden distinto del natural o una pareja repetida.

**Índice invertido.** Tras procesar las primeras $r$ huellas, la entrada de $g$ contiene exactamente $\{i\mid 0\le i<r,\ g\in H_i\}$, entendiendo una clave ausente como el conjunto vacío. Esto vale al comenzar con el mapa vacío. En el paso $r$, cada $g\in H_r$ recibe el índice $r$ por unión y las otras claves conservan su contenido. Con $r=n$ obtenemos el índice completo. Procesar los documentos en otro orden conservando su posición original produce el mismo mapa por asociatividad, conmutatividad e idempotencia de la unión.

**Candidatas.** Para un fragmento $g$, las combinaciones de dos posiciones de su lista ordenada son precisamente las parejas $i<j$ que contienen $g$ en ambas huellas. Unir esas combinaciones mediante un conjunto elimina repeticiones. Así,

$$
(i,j)\in Q \iff \exists g:\ i,j\in I(g)
\iff H_i\cap H_j\ne\varnothing.
$$

Por contraposición, toda pareja fuera de $Q$ tiene intersección vacía y Jaccard cero, incluso si ambas huellas están vacías. El orden final de $Q$ es lexicográfico e independiente del recorrido del mapa.

**Ranking y detectores.** Filtrar por $s\ge\tau$ incluye la frontera. Ordenar por $(-s,i,j)$ coloca primero los puntajes altos y resuelve empates de forma determinista. Tomar los primeros $p$ implementa el tope. Con $\tau>0$ las parejas fuera de $Q$ desaparecen al filtrar, de modo que el detector con índice y el directo ordenan y truncan las mismas ternas.

Con $\tau=0$ hace falta un paso adicional. Dos documentos sin palabras comunes son un contraejemplo a descartar todos los ceros. Las candidatas tienen similitud estrictamente positiva y ocupan los primeros puestos. Si quedan cupos, el detector recorre las parejas ausentes en orden $(i,j)$ y les asigna el valor conocido cero. Este es exactamente el sufijo que conservaría el detector directo, incluso cuando el tope corta un empate.

## Equivalencia paralela

En `huellasPar`, cada mitad conserva su orden local. Concatenar izquierda y derecha reconstruye el orden del corpus. Para `similitudesPar` usamos inducción fuerte sobre el número $m$ de parejas. El caso base invoca la función secuencial. Al dividir, ambas ramas son menores que $m$ y la hipótesis garantiza sus resultados locales. Como `map` distribuye sobre concatenación, unir ambos resultados en el orden original equivale a medir el vector completo.

`fusionar` realiza, clave por clave, $I(g)=I_L(g)\cup I_R(g)$. En `indiceInvertidoPar` la posición local $j$ de la mitad derecha pasa a $j+\lfloor n/2\rfloor$. Esta suma debe hacerse **antes** de fusionar: si cada mitad tiene un documento que contiene $g$, con $n=2$ sus posiciones globales son 0 y 1. La unión sin desplazamiento escondería la segunda aparición. Una vez corregidas las posiciones, el argumento de unión del índice secuencial demuestra la igualdad. Por composición, `detectarDirectoPar` y `detectarConIndicePar` conservan el resultado de sus respectivas versiones para cualquier corte positivo.

## Evidencia ejecutable

[SimilitudTest.scala](../app/src/test/scala/proyecto/SimilitudTest.scala) y [SimilitudParTest.scala](../app/src/test/scala/proyecto/SimilitudParTest.scala) registran cinco casos por cada una de las 18 funciones. Cada escenario especifica palabras, ventanas, conjuntos, índice, pares, mediciones y ranking esperados. Las pruebas paralelas también comparan contra estos valores explícitos. Los cinco escenarios aportan $18 \times 5 = 90$ pruebas. A ellas se suman 40 casos específicos de las funciones secuenciales, siete casos de borde e integración y las 17 pruebas de contrato. En total, Gradle ejecuta 115 pruebas en la clase secuencial y 39 en la paralela. La medición de ScalaMeter se activa por separado.

| Escenario propio | Valor que permite detectar un error |
|---|---|
| «SOL,sol;SOL» y «Sol-sol MAR» | La ventana duplicada cuenta una vez. El primer par vale $1/2$. El umbral cero admite los pares disjuntos. |
| «Árbol 7», «7_ÁRBOL», «7», «luz» | Con $k=1$, el primer par vale 1. Los dos siguientes empatan en $1/2$. Con tope 2 entra $(0,2)$. |
| Documento vacío, uno corto y dos bigramas invertidos | Para $k=2$ todas las parejas valen cero. El ranking conserva las cuatro primeras en orden lexicográfico. |
| Tres copias de «río azul» en cinco posiciones | Con umbral 1 y tope 2 entran $(0,2)$ y $(0,3)$. El fragmento compartido cruza la división del corpus. |
| «a b c d», «a b c x», «b c d», «x y z» | Los dos primeros comparten dos de cuatro bigramas distintos. El tercero comparte dos de tres con el primero y queda por encima. |

Los escenarios pasan las mediciones en orden inverso al ranking y las parejas en orden inverso a las funciones de similitud. Así se distinguen dos contratos que es fácil confundir: el ranking impone un orden y la medición conserva el que recibe. En la prueba de copia completa, los dos textos tienen diez palabras y $k=3$. Sus huellas son idénticas y no vacías, de modo que el puntaje es 1.

**Copias parciales.** La prueba con `corpusConCopias` conserva tres de cuatro palabras y añade un documento de vocabulario disjunto. La pareja original–copia comparte al menos el primer bigrama y ocupa el primer puesto para cualquier sufijo generado. La prueba calcula el puntaje esperado enumerando directamente los tres bigramas de cada documento y verifica el ranking completo de los cuatro detectores.

La fracción copiada y la similitud miden cosas distintas. Con $k=2$, el original «a b c d» y su copia «a b c p0» conservan tres de cuatro palabras, pero comparten dos de los cuatro bigramas de la unión. El rival «x b c y» solo comparte «b c» con cada uno. Con el corpus ordenado como original, rival y copia, el resultado esperado es $\langle(0,2,1/2),(0,1,1/5),(1,2,1/5)\rangle$. El ejemplo comprueba tanto el primer puesto de la copia como el desempate de las otras dos parejas. En un corpus arbitrario otro documento podría ser idéntico al original. Por eso controlamos los competidores para conocer la respuesta de antemano.
