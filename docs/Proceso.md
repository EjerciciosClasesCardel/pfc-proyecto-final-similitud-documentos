# Informe de procesos

| Integrante | Código |
|---|---|
| Karen Dayana Sepulveda Rendón | 2559773 |
| John Freddy Hurtado Valencia | 2559863 |
| Maria Valentina Ospina Espinosa | 2559760 |

## De palabras a parejas

Tomemos «sur sur sur mar» con $k=2$. Al mover una palabra el inicio de la ventana aparecen, en orden, $(sur,sur)$, $(sur,sur)$ y $(sur,mar)$. Conservamos las tres ventanas en `fragmentos` porque representan tres posiciones distintas. En `huella` pasamos a un conjunto y quedan dos elementos. Esta distinción explica por qué repetir un párrafo puede aumentar la longitud del texto sin aumentar su similitud en la misma proporción.

```mermaid
flowchart LR
    C[Corpus normalizado] --> H[Huellas en orden]
    H --> P[Todas las parejas]
    H --> I[Índice por fragmento]
    I --> Q[Elegir parejas candidatas]
    P --> M[Medir Jaccard]
    Q --> M
    M --> R[Filtrar, desempatar y truncar]
```

## La pila de fragmentos

`avanzar(inicio, acumulados)` conserva las ventanas completas cuyo inicio ya visitó. En este ejemplo llamamos $a=(sur,sur)$ y $b=(sur,mar)$. El último inicio válido es $4-2=2$.

| Paso | Marco activo de `avanzar` | Operación |
|---|---|---|
| 0 | $(0,\langle\rangle)$ | Lee las palabras en las posiciones 0 y 1. |
| 1 | $(1,\langle a\rangle)$ | Lee las posiciones 1 y 2. Aparece $a$ por segunda vez. |
| 2 | $(2,\langle a,a\rangle)$ | Lee las posiciones 2 y 3. |
| 3 | $(3,\langle a,a,b\rangle)$ | El inicio excede 2. Entrega el acumulador. |

```mermaid
stateDiagram-v2
    [*] --> inicio0
    inicio0 --> inicio1: añadir sur-sur
    inicio1 --> inicio2: añadir sur-sur
    inicio2 --> inicio3: añadir sur-mar
    inicio3 --> [*]: entregar tres ventanas
```

El marco exterior de `fragmentos` espera el resultado. En cada transición, sumar la ventana al vector ocurre **antes** de llamar de nuevo a `avanzar`. Por eso el compilador puede reutilizar el marco del auxiliar. La anotación `@tailrec` comprueba esa propiedad. El vector crece con la salida y la pila del auxiliar ocupa espacio constante.

## La pila de similitudesPar

Con cuatro parejas $A,B,C,D$ y corte 3, la llamada raíz abre dos ramas de dos parejas. La derecha se entrega a `task` y el hilo de la izquierda sigue trabajando. Cada hoja usa `similitudes` porque $2<3$. Escribimos $m_A$ para la medición de $A$. Una ejecución posible es la siguiente.

| Paso | Hilo de la raíz | Tarea derecha |
|---|---|---|
| 1 | Activo $[ABCD]$. Divide el vector. | Aún sin tarea. |
| 2 | Pila $[ABCD,AB]$. Calcula $m_A,m_B$. | Pila $[CD]$. Calcula $m_C,m_D$. |
| 3 | Activo $[ABCD]$. Conserva $\langle m_A,m_B\rangle$. | Termina y deja $\langle m_C,m_D\rangle$ disponible. |
| 4 | `join` recupera el segundo resultado. La raíz concatena y sale. | Tarea finalizada. |

```mermaid
sequenceDiagram
    participant R as Raíz ABCD
    participant I as Rama AB
    participant D as Tarea CD
    R->>D: programar CD
    R->>I: resolver AB
    I-->>R: mediciones A y B
    D-->>R: mediciones C y D disponibles en join
    Note over R: concatenar AB seguido de CD
```

Si la rama derecha acaba primero, la concatenación sigue teniendo la misma orientación. Con más parejas cada rama repite el proceso. Un vector vacío o unitario llega directamente al caso base, incluso con corte 1. A diferencia de `avanzar`, aquí cada nodo interno conserva una operación pendiente, la concatenación. Una rama equilibrada ocupa $O(\log m)$ niveles para $m$ parejas.

## Operaciones de alto orden

`map` encaja en `huellas` y `similitudes` porque cada elemento de entrada produce exactamente una salida en la misma posición. En `indiceInvertido` hay que combinar información de distintos documentos. El `foldLeft` exterior lleva el mapa acumulado y el interior agrega la posición actual a cada fragmento. Si «sur mar» aparece primero en el documento 0 y después en el 2, su entrada pasa de $\{0\}$ a $\{0,2\}$. Los mapas y conjuntos de cada paso son inmutables.

Estas son las traducciones de las comprensiones empleadas:

- En `parejas`, `(0 until n).flatMap(i => (i + 1 until n).map(j => (i, j))).toVector` recorre solamente la mitad superior de la matriz de comparaciones. Para $n=3$ produce $(0,1),(0,2),(1,2)$.
- En el complemento del ranking con umbral cero, el iterador exterior también usa `flatMap`. El interior aplica `withFilter` para descartar las parejas ya medidas y `map` para formar $(i,j,0)$. Su evaluación es perezosa y `take` se detiene al llenar los puestos libres.
- En el experimento, el barrido de vocabulario y longitud de ventana equivale a `vocabularios.flatMap(v => longitudes.map(k => medirRegimen(v,k)))`, donde `medirRegimen` representa el cuerpo de la comprensión. Cada combinación aporta una fila.

Antes de repartir una etapa hay que tener sus entradas. Por ejemplo, aunque dos documentos puedan resumirse al mismo tiempo, construir sus entradas del índice requiere que las huellas existan. Esa dependencia reaparece en los tiempos del informe de paralelización.
