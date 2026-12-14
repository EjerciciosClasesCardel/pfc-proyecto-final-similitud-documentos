# Informe de paralelización

Con 400 documentos de 300 palabras, el detector directo midió 79 800 parejas. El índice redujo esa cifra a 6231 y conservó el ranking completo. Los cuatro detectores tardaron entre 433 y 3118 ms sobre ese mismo corpus. Para explicar la diferencia separamos el ahorro por descartar parejas del ahorro por repartir las comparaciones.

## Estrategia

| Función | Trabajo que puede ejecutarse al mismo tiempo | Operación posterior |
|---|---|---|
| `huellasPar` | `parallel` calcula las huellas de dos mitades independientes del corpus. | Concatenar izquierda y derecha conserva las posiciones. |
| `similitudesPar` | Cada nodo programa la mitad derecha con `task` y calcula la izquierda en el hilo actual. Bajo el corte, o con una sola pareja, mide en serie. | `join` recupera la derecha antes de concatenar los resultados en orden. |
| `indiceInvertidoPar` y `fusionar` | Cada rama indexa su mitad. La derecha suma el desplazamiento a sus posiciones. | Una rama recorre el segundo mapa y une las listas de posiciones como conjuntos. |
| `detectarDirectoPar` | Reparte la obtención de huellas y después las comparaciones. | Genera las parejas y ordena el ranking en serie. |
| `detectarConIndicePar` | Reparte huellas, construcción local del índice y medición de candidatas, en ese orden. | La fusión, la selección de candidatas y el ranking conservan trabajo secuencial. |

Las huellas tienen paralelismo de datos. Las comparaciones tienen además una división recursiva en tareas. Dejamos el ranking en serie para aplicar el mismo desempate una sola vez. La fusión secuencial simplifica la unión de claves compartidas, pero ese recorrido tiene un costo visible cuando quedan pocas comparaciones.

## Condiciones y reproducción

| Parámetro | Valor |
|---|---|
| Procesador | AMD Ryzen 5 7520U, 4 núcleos físicos, 8 procesadores lógicos disponibles para la JVM |
| Entorno | Windows, Java 17.0.20.1+1, Scala 2.13.11 y el `ForkJoinPool` de `common` |
| Corpus principal | $n\in\{50,100,200,400\}$, $t=300$, $v=32$, $k=4$ |
| Ranking | $\tau=0{,}001$, $p=20$ |
| Repeticiones | Tres muestras por operación. Cada muestra usa `Warmer.Default`, con mínimo 1 y máximo 2 ejecuciones de calentamiento y una ejecución medida. Se reporta la mediana de las tres muestras. |
| Medición | ScalaMeter 0.21, `measure` con tiempos en milisegundos |

El experimento está al final de [SimilitudParTest.scala](../app/src/test/scala/proyecto/SimilitudParTest.scala). Para ejecutarlo desde PowerShell, en la raíz del repositorio:

```powershell
$env:MEDIR_SIMILITUD = '1'
.\gradlew.bat :app:test --tests proyecto.SimilitudParTest --rerun --info
Remove-Item Env:MEDIR_SIMILITUD
```

Las tablas conservan la corrida original del experimento en una JVM de Java 17. El comando anterior repite el mismo cálculo en la JVM de pruebas de Gradle. Los corpus y los rankings son reproducibles; los tiempos y el corte con menor mediana pueden variar entre corridas. Gradle muestra las filas de tiempos en la salida de las pruebas. La variable activa la prueba de rendimiento durante esa ejecución. El generador mezcla el identificador de documento y la posición de palabra con una semilla fija. Cada tamaño es un prefijo del siguiente. La generación queda fuera del reloj. Antes de cronometrar cada tamaño se comprueba la igualdad exacta de los cuatro rankings. Las etapas aisladas reciben entradas ya construidas. En los detectores completos se vuelve a construir todo desde el corpus. Por eso la suma de medianas aisladas y el tiempo completo pueden diferir.

## Cómo cambia el número de candidatas

Con 50 documentos hay 1225 parejas. Se mantuvieron las mismas posiciones de palabra y se cambió el tamaño del vocabulario con la misma función de generación. Cada celda muestra candidatas y porcentaje de las 1225 parejas.

| Vocabulario | $k=3$ | $k=4$ |
|---:|---:|---:|
| 20 | 1225 (100,0 %) | 470 (38,4 %) |
| 32 | 1133 (92,5 %) | 90 (7,3 %) |
| 40 | 927 (75,7 %) | 41 (3,3 %) |
| 80 | 192 (15,7 %) | 2 (0,2 %) |

Con 20 palabras y trigramas, el índice termina enviando **todas** las parejas a Jaccard. Con 80 palabras y ventanas de cuatro, quedan solo dos. Para los tiempos elegimos $v=32$ y $k=4$, dentro de la banda de supervivencia del 5 al 80 %. Si se aumenta $k$, una coincidencia exige otra palabra consecutiva igual. Si se aumenta $v$, cada palabra tiene más alternativas. Como orientación, el número esperado de coincidencias entre dos textos aleatorios es del orden de $(t-k+1)^2/v^k$ bajo el supuesto de palabras uniformes e independientes. Una pareja puede aportar varias coincidencias, de modo que esta expresión no es directamente el porcentaje de candidatas.

## Curva del corte

Sobre las 4950 parejas del corpus de 100 documentos, con huellas ya calculadas:

| Corte | 8 | 32 | 128 | 512 |
|---|---:|---:|---:|---:|
| Mediana de `similitudesPar` (ms) | 60,54 | 38,50 | 45,59 | 37,58 |

El corte 512 obtuvo la menor mediana y se usó para todos los tamaños. El corte controla cuántas tareas se crean: al reducirlo, cada hoja recibe menos parejas y cada comparación soporta una mayor fracción del costo de programar la tarea. Estos cuatro valores describen esta corrida en esta máquina.

## Tiempos de los detectores completos

La columna de ahorro expresa el porcentaje de tiempo evitado, $100(1-T_p/T_s)$. El factor de aceleración expresa cuántas veces cabe el tiempo paralelo dentro del secuencial, $S=T_s/T_p$.

**Tabla 1. Detector directo**

| Documentos | Secuencial (ms) | Paralelo (ms) | Ahorro | Factor |
|---:|---:|---:|---:|---:|
| 50 | 97,75 | 30,59 | 68,7 % | 3,20× |
| 100 | 239,02 | 70,53 | 70,5 % | 3,39× |
| 200 | 846,61 | 163,89 | 80,6 % | 5,17× |
| 400 | 3118,16 | 658,38 | 78,9 % | 4,74× |

**Tabla 2. Cambio de algoritmo en un hilo**

| Documentos | Parejas | Candidatas | Supervivencia | Directo (ms) | Con índice (ms) |
|---:|---:|---:|---:|---:|---:|
| 50 | 1225 | 90 | 7,3 % | 97,75 | 96,48 |
| 100 | 4950 | 396 | 8,0 % | 239,02 | 99,26 |
| 200 | 19900 | 1588 | 8,0 % | 846,61 | 208,75 |
| 400 | 79800 | 6231 | 7,8 % | 3118,16 | 610,95 |

**Tabla 3. Detector con índice**

| Documentos | Secuencial (ms) | Paralelo (ms) | Ahorro | Factor |
|---:|---:|---:|---:|---:|
| 50 | 96,48 | 66,63 | 30,9 % | 1,45× |
| 100 | 99,26 | 107,99 | -8,8 % | 0,92× |
| 200 | 208,75 | 183,43 | 12,1 % | 1,14× |
| 400 | 610,95 | 433,41 | 29,1 % | 1,41× |

## Qué etapa explica la diferencia

Medianas en milisegundos. En esta tabla «comparar» abarca **todas** las parejas y «indexar» incluye en la variante paralela tanto el desplazamiento como la fusión.

| Documentos | Huellas sec. | Huellas par. | Comparar sec. | Comparar par. | Indexar sec. | Indexar par. |
|---:|---:|---:|---:|---:|---:|---:|
| 50 | 16,41 | 14,05 | 44,44 | 13,97 | 19,19 | 37,31 |
| 100 | 23,14 | 12,96 | 176,17 | 40,08 | 37,56 | 56,82 |
| 200 | 44,85 | 22,73 | 750,72 | 158,56 | 94,28 | 137,73 |
| 400 | 76,11 | 39,63 | 2539,62 | 448,10 | 154,43 | 236,79 |

En el corpus mayor, repartir todas las comparaciones redujo su tiempo de 2539,62 a 448,10 ms. Construir el índice pasó de 154,43 ms en serie a 236,79 ms con dos ramas. La segunda ruta también desplaza posiciones y recorre los mapas para fusionarlos. La fusión por sí sola tomó 131,21 ms.

Frente al directo secuencial, repartir el detector directo dio un factor de 4,74× y usar solo el índice dio 5,10× con 400 documentos. La combinación alcanzó 7,19×, pues quedaron 6231 parejas para comparar. Al tomar como referencia el detector ya indexado, el factor adicional fue 1,41×. Con índice, las medianas paralelas fueron menores para los tamaños 50, 200, 400. Para 100 documentos, el costo de repartir y reunir el trabajo absorbió la ganancia.

## Techo según la ley de Amdahl

Para comparar **el mismo trabajo** estimamos el tiempo en serie de las etapas que ejecuta el detector paralelo con índice, incluida la fusión que el índice secuencial ordinario evita. Con 400 documentos, estas fueron las medianas:

| Etapa | ms | Paralelismo disponible |
|---|---:|---|
| Huellas | 76,11 | Dos mitades |
| Indexar las dos mitades en serie, incluido el desplazamiento | 264,35 | Dos mitades |
| Fusionar los mapas | 131,21 | Un hilo |
| Generar y ordenar las candidatas | 37,33 | Un hilo |
| Comparar solo las candidatas | 272,45 | División recursiva |
| Ranking | 3,78 | Un hilo |

La suma de medianas de las etapas ejecutadas en serie da una referencia de $W=785,23$ ms. Las tres etapas seriales suman 172,32 ms. Su fracción estimada es $f=172,32/785,23≈0,219$. La ley de Amdahl da $S(P)=1/(f+(1-f)/P)$. Así, $S(8)≈3,15$ y el techo ideal con recursos ilimitados es $1/f≈4,56$.

Las huellas y el índice local admiten solo dos ramas. Incluso con ocho trabajadores ideales para comparar candidatas, el factor que resulta de esta distribución es $W/(172,32+(76,11+264,35)/2+272,45/8)≈2,09$. La medición completa dio $W/433,41≈1,81$ con esa misma referencia. La tabla 3 usa como base el tiempo real del algoritmo secuencial con índice, que evita la fusión. Estas estimaciones suman medianas tomadas por separado; el tiempo completo también depende de las asignaciones de memoria y de la planificación de tareas.

## Segunda ejecución de control

Repetimos el experimento completo con la misma JVM, los mismos corpus y tres muestras por operación. En los cuatro tamaños, los rankings de las cuatro versiones coincidieron exactamente antes de medir. Se reprodujeron las ocho cantidades del barrido de vocabulario y el corte 512 volvió a ganar, con 45,66 ms para 4950 parejas. La tabla muestra las medianas de esta segunda ejecución por separado.

| Documentos | Candidatas | Directo sec. (ms) | Directo par. (ms) | Índice sec. (ms) | Índice par. (ms) |
|---:|---:|---:|---:|---:|---:|
| 50 | 90 | 54,79 | 21,20 | 41,93 | 49,06 |
| 100 | 396 | 205,31 | 135,60 | 109,97 | 119,67 |
| 200 | 1588 | 1000,82 | 172,46 | 258,35 | 230,52 |
| 400 | 6231 | 3012,00 | 649,18 | 531,73 | 444,17 |

Con 50 documentos se invirtió el orden de las dos versiones con índice. En la primera ejecución el paralelismo ahorró 29,85 ms y en la segunda costó 7,13 ms adicionales. Por eso evitamos fijar un tamaño mínimo universal para paralelizar. Con 400 documentos, en ambas ejecuciones ganó el índice paralelo. En la segunda, cambiar de algoritmo en serie dio un factor de $3012/531{,}729 \approx 5{,}66$ y paralelizar después el índice aportó un factor adicional de $531{,}729/444{,}165 \approx 1{,}20$.
