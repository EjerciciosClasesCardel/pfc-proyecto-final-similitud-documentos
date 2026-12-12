# Informe de paralelización

## Qué se paralelizó

Todo el paralelismo se construye con `parallel` del paquete `common`. No usamos colecciones paralelas (`.par`). Cada
versión paralela produce exactamente el mismo resultado que su versión secuencial, y eso se verificó con pruebas.

Para razonar sobre las ganancias usamos el modelo de trabajo y profundidad visto en clase: el trabajo `W` es el costo
total de la computación y la profundidad `D` es el costo del camino más largo de dependencias. Con `parallel`, la
profundidad de dos tareas es el máximo de las profundidades (más una constante), no su suma, y el tiempo con `P` núcleos
se estima como `T_P ≈ D + W/P`.

**Paralelismo de datos: `huellasPar`.** Resumir un documento no depende de los demás. `huellasPar` parte el corpus en
dos mitades, calcula la huella de cada mitad en paralelo y concatena los resultados en el mismo orden. El trabajo total
es el mismo que el de `huellas`, pero la profundidad es aproximadamente la mitad, porque la partición se hace una sola
vez y no se vuelve a subdividir. Por eso esta etapa no puede usar más de dos núcleos.

**Paralelismo de tareas (dividir y vencer):**

- `similitudesPar` trabaja sobre el vector de parejas. Si quedan como máximo `corte` parejas, las compara de forma
  secuencial. Si no, parte el vector en dos mitades, resuelve las dos con `parallel` y concatena, de modo que el orden
  de las mediciones es el de las parejas de entrada. El trabajo es proporcional al número de parejas; la profundidad es
  la de resolver secuencialmente un bloque de `corte` parejas más el coste de los niveles de partición. Es la etapa que
  más se beneficia del paralelismo, porque en la solución directa concentra casi todo el tiempo y crece con $n^2$.

- `indiceInvertidoPar` construye el índice de cada mitad del corpus en paralelo y después los une con `fusionar`. Hay un
  detalle que no avisan los tipos: la mitad derecha se indexa sobre un vector que empieza en cero, así que hay que
  sumarle el tamaño de la mitad izquierda a todos sus documentos antes de fusionar. Cuando un fragmento aparece en dos
  índices, `fusionar` une los dos conjuntos de documentos. Esa corrección del desplazamiento y la fusión se ejecutan en
  un solo hilo y son trabajo que la versión secuencial no tiene.
- **`detectarDirectoPar`** combina `huellasPar` y `similitudesPar` sobre todas las parejas.
- **`detectarConIndicePar`** combina `huellasPar`, `indiceInvertidoPar` y `similitudesPar` aplicada solo a las parejas
  candidatas.

**Lo que no paralelizamos:**

- `parejas`, `parejasCandidatas` y `ranking`. Se ejecutan una sola vez sobre estructuras ya construidas y su costo es
  pequeño frente al de las demás etapas (tabla 7 del anexo). Paralelizarlas añadiría sobrecarga sin una ganancia clara.
- La normalización y la construcción de fragmentos dentro de un documento. Cada documento ya es una unidad pequeña de
  trabajo; lo que repartimos es el conjunto de documentos o de parejas.
- `huellasPar` e `indiceInvertidoPar` parten el trabajo en solo dos tareas (una por mitad del corpus). No lo hicimos
  recursivo, así que esas dos etapas no pueden usar más de dos núcleos. Esto limita lo que se puede ganar y lo retomamos
  en el análisis de Amdahl.

## Condiciones de la medición

| Parámetro                             | Valor                                   | 
|---------------------------------------|-----------------------------------------|
| Palabras por documento, `t`           | 500                                     |
| Vocabulario, `v`                      | 40                                      |
| Tamaño de fragmento, `k`              | 4                                       |
| Corte                                 | 128                                     |
| Equipo                                | MacBook Air M5, 16 GB de memoria        |
| Sistema operativo                     | macOS 27.2.1                            |
| Procesadores disponibles según la JVM | 10 (4 de rendimiento y 6 de eficiencia) |
| Java                                  | OpenJDK 17.0.20.1                       |
| Memoria de la JVM                     | `-Xms4g -Xmx4g`                         |

Otros parámetros fijos: umbral 0,05 y `p` = 20. 
Herramienta: ScalaMeter 0.21, con `withWarmer(new Warmer.Default) measure`. Las mediciones adicionales (otros valores de `t`,
de corte, de `v` y `k`) están en el anexo, al final.

**Método.**
Cada punto se mide con ScalaMeter después de dejar que la JVM se caliente con `Warmer.Default`, para no medir la
compilación inicial. Hicimos tres corridas completas, con cinco minutos de pausa entre ellas, y cada tabla reporta la
mediana de las tres. Donde hace falta, damos también el rango (mínimo y máximo). Cada corrida genera sus corpus con 
`corpusAlAzar`, así que el número de parejas candidatas cambia un poco de una corrida a otra, y filas distintas usan
corpus distintos aunque tengan los mismos parámetros. Las tres corridas se hicieron con el equipo conectado a la 
corriente y sin otros programas abiertos; el sistema no registró avisos térmicos ni de rendimiento. 

**Alcance.**
Los tiempos dependen de la máquina: cuántos núcleos reales tiene, su frecuencia y su memoria cambian las cifras.
En otros computadores los tiempos absolutos serán distintos. Lo que debería mantenerse es la forma de las tablas y el
sentido de las tendencias.

## Tabla 1: la solución directa contra su versión paralela

| Docs `n` | Secuencial (ms) | Paralela (ms) | Aceleración (%) | Veces | Rango de veces |
|----------|-----------------|---------------|-----------------|-------|----------------|
| 50       | 22,0            | 5,9           | 73,3            | 3,8   | 3,7 a 3,8      |
| 100      | 79,3            | 17,3          | 78,3            | 4,6   | 4,5 a 4,7      |
| 200      | 291,0           | 52,3          | 82,0            | 5,6   | 5,5 a 5,6      |
| 400      | 1141,2          | 209,0         | 81,7            | 5,5   | 5,5 a 5,7      |

La aceleración es (secuencial - paralela) / secuencial. "Veces" = secuencial / paralela, y es la mediana de las tres 
razones, una por corrida; por eso puede no coincidir exactamente con el cociente de las dos columnas de tiempos.

## Tabla 2: los dos algoritmos secuenciales, y cuántas parejas sobreviven

| Docs `n` | Parejas totales | Candidatas | Directo (ms) | Con índice (ms) |
|----------|-----------------|------------|--------------|-----------------|
| 50       | 1225            | 113        | 22,0         | 23,2            |
| 100      | 4950            | 439        | 79,3         | 53,7            |
| 200      | 19900           | 1743       | 291,0        | 133,8           |
| 400      | 79800           | 7019       | 1141,2       | 367,4           |

Las candidatas son la mediana de las tres corridas; cambian porque cada corrida genera corpus nuevos. 

## Tabla 3: la solución con índice, secuencial contra paralela

| Docs `n` | Con índice (ms) | Con índice paralela (ms) | Aceleración (%) | Veces | Rango de veces |
|----------|-----------------|--------------------------|-----------------|-------|----------------|
| 50       | 23,2            | 18,8                     | 19,0            | 1,2   | 1,2 a 1,3      |
| 100      | 53,7            | 39,4                     | 28,0            | 1,4   | 1,4 a 1,4      |
| 200      | 133,8           | 95,1                     | 28,9            | 1,4   | 1,4 a 1,4      |
| 400      | 367,4           | 212,9                    | 45,7            | 1,8   | 1,7 a 2,0      |

## Análisis

### 1. Tamaños en los que el paralelismo gana y tamaños en los que la sobrecarga pesa

**Solución directa.** El paralelismo gana en todos los tamaños medidos y la ganancia crece con n: de 1,7 veces con n =
50 a 2,3 veces con n = 200 y n = 400 (tabla 1). Con pocos documentos hay poco trabajo que repartir y el costo fijo de
crear y esperar tareas pesa proporcionalmente más; a medida que n crece, el trabajo de comparar parejas crece con $n^2$,
y ese costo queda diluido. A partir de n = 200 la ganancia parece estabilizarse (aunque esa fila es dudosa se explica en Limitaciones), lo que indica que se alcanzó el paralelismo
que la máquina puede ofrecer a esta etapa. Con solo dos núcleos físicos una aceleración cercana a 2 es lo que cabe esperar. Medida por etapa (tabla 4 del anexo), `similitudesPar` alcanza entre 1,6 y
2,1 veces, mientras que `huellasPar` mejora entre 1, 3 y 2,3 veces, con el valor más bajo en `n = 200`.

**Solución con índice.** La ganancia es considerablemente menor, entre 1,2 y 1,3 veces, y apenas varía con $n$ (tabla
3). En el tamaño más grande el paralelismo ahorra unos 250 ms de 1371. En nuestras mediciones no hay un tamaño en el que
el paralelismo rinda de forma importante con el índice; la sobrecarga y las partes no repartidas absorben la mayor parte
de lo que se podría ganar (punto 5).

**Largo de los documentos.** Con documentos más largos cada comparación cuesta más y el paralelismo gana algo más en la
solución directa: 2,0 veces con t = 300 y 2,1 veces con t = 1000 (tabla 5 del anexo). La fila de t = 500 (1,4 veces)
rompe la tendencia y además no coincide con la tabla 1 para el mismo (n, t); se discute en las limitaciones.

### 2. Valor de `corte` que mejor funciona

La tabla 6 del anexo reporta siete valores separados por un factor de cuatro, de 4 a 16384.

- **Con índice.** El mejor valor medido fue `corte = 64` (386,9 ms), con 16 y 256 cerca (418,3 y 408,7 ms). Con
  `corte = 4` el tiempo sube a 513,8 ms, prácticamente igual al secuencial de esa corrida (512,6 ms): hay tantas tareas
  diminutas que su costo de creación y espera consume lo que se gana. Con `corte = 16384`, que supera las 1697 parejas
  candidatas, `similitudesPar` ni siquiera se parte y esa etapa corre de forma secuencial.
- **Directo.** La curva es casi plana entre 4 y 4096 (541 a 580 ms) y las diferencias caben dentro del ruido de las
  mediciones. Cada comparación de pareja cuesta unos 47 $\mu s$ (3728,5 ms entre 79800 parejas, tabla 4), de modo que
  aun con `corte = 4` cada tarea hace suficiente trabajo para que su creación no domine. Solo con `corte = 16384`, que
  deja apenas dos tareas, el tiempo sube a 695,5 ms, cerca del secuencial.

El criterio es el esperado del enfoque dividir y vencer: un corte demasiado pequeño genera sobrecarga y uno demasiado
grande deja núcleos sin trabajo. En esta máquina un corte entre 16 y 256 funciona bien. Se usó 128, dentro de ese rango;
no medimos una diferencia significativa respecto de 64.

### 3. Efecto de `v` y `k` sobre las parejas candidatas

Dos documentos comparten un fragmento de `k` palabras con una probabilidad que cae rápidamente al aumentar `k` o `v`, y
el índice solo conserva las parejas que comparten al menos un fragmento. La tabla de supervivencia del anexo lo confirma
(n = 100, t = 500):

- Con `v = 40`, pasar de `k = 3` a `k = 4` baja la fracción de 97,8% a 9,3%, y con `k = 5` queda en 0,2%.
- Con `k = 4`, subir `v` de 20 a 40 la baja de 77,0% a 9,3%, y con `v = 100` queda en 0,2%.

En los extremos el experimento deja de ser informativo: con `v = 20` y `k = 3` sobreviven todas las parejas y el índice
no descarta nada, y con `v = 400` casi ninguna sobrevive, de modo que no hay qué comparar. Por eso se trabajó en
`v = 40` y `k = 4`, dentro del rango del 5 % al 80% que plantea el enunciado.

En las instancias de las tablas, la fracción medida fue 9,0% con n = 50 y n = 100, 8,5% con n = 200 y 8,7% con n = 400
(110 de 1225, 445 de 4950, 1697 de 19900 y 6952 de 79800 parejas). Es estable respecto de n, como corresponde a una
cantidad que depende de `v`, `k` y `t` y no del número de documentos.

### 4. Índice invertido o paralelismo: cuál rinde más

El índice rinde más. Con n = 400 reduce el tiempo de 4889,5 ms a 1370,8 ms (3,6 veces), mientras que el paralelismo
aplicado a la solución directa lo reduce a 2158,7 ms (2,3 veces). La diferencia de fondo es que el índice disminuye el
trabajo total (deja de comparar alrededor del 91% de las parejas), mientras que el paralelismo reparte el mismo trabajo
entre varios hilos y no puede superar el número de núcleos efectivos. El índice tiene un costo fijo de construcción: con
n = 50 la solución con índice (74,5 ms) es más lenta que la directa (50,4 ms), y solo empieza a ganar a partir de
n = 100.

### 5. ¿Se acumulan las dos ganancias?

Las dos técnicas mejoran el rendimiento cuando se usan juntas, pero sus beneficios no se multiplican directamente. 
Con n = 400, pasar de la solución directa secuencial (4889,5 ms) a la solución con índice paralela
(1120,7 ms) da 4,4 veces, mientras que el producto de las dos ganancias individuales sería 3,6 x 2,3 = 8,3 veces.
Además, sobre la solución con índice el paralelismo solo mejora de 1370,8 ms a 1120,7 ms (1,2 veces), frente a las 2,3
veces que aportaba sobre la solución directa. Aun así, la solución con índice paralela es claramente mejor que la
directa paralela (1120,7 frente a 2158,7 ms): el índice sigue siendo útil al combinarse con el paralelismo.

**A dónde se fue el trabajo.** El paralelismo ganaba en la solución directa porque casi todo el tiempo estaba en
`similitudes` sobre 79800 parejas (3728,5 de 4889,5 ms), que es justamente lo que `similitudesPar` reparte bien.
El índice descarta la mayoría de esas parejas, y `similitudes` pasa a ocupar solo 269,9 ms (tabla 7 del anexo).
Una vez hecho eso, el tiempo lo dominan otras etapas:

- `indiceInvertido` (472,9 ms, el 55% de la suma de etapas), que `indiceInvertidoPar` solo parte en dos mitades.
  Esa versión paralela gana poco por sí misma: 1,15 veces con n = 50, 0,93 con n = 200 y 1,12 con n = 400 (tabla 4).
- `desplazar` y `fusionar` (198 ms), que son trabajo extra de la versión paralela y se ejecutan en un solo hilo.
- `parejasCandidatas` (64 ms), que no se reparte.

En resumen: la parte que sabíamos repartir bien casi desapareció con el índice, las partes que quedaron o se repartieron
en solo dos tareas o no se reparten.

### 6. Techo de aceleración según la ley de Amdahl, y comparación con lo medido

**Modelo.** Con `P` núcleos, la aceleración es `S_P = 1 / (f + (1 - f)/P)`, donde `f` es la fracción del tiempo
secuencial que no se reparte, y con infinitos núcleos el techo es `1/f`. La fracción `f` no se supuso: se midió, de dos
maneras, para la solución con índice con n = 400.

**(a) A partir de las etapas medidas por separado (tabla 7).** Las partes que no se reparten son `parejasCandidatas`
(64,0 ms), `ranking` (0,0 ms) y, en la versión paralela, `desplazar` más `fusionar` (198,0 ms). Con la suma de etapas
secuenciales de 861,5 ms, resulta `f = 262,0 / 861,5 = 30,4%` y un techo clásico de `1/f = 3,3` veces. Este valor es
optimista, porque `huellas` e `indiceInvertido` solo se dividen en dos tareas y no usan más de dos núcleos. Incorporando
esa limitación, el modelo predice 1,5 veces con 4 núcleos y 1,6 veces con infinitos núcleos.

**(b) A partir de la aceleración medida de punta a punta.** La solución con índice secuencial tardó 1372,4 ms y la
paralela 1132,8 ms: `S = 1,21` veces con `P = 4`. Despejando, `f = (1/S - 1/P) / (1 - 1/P) ≈ 0,77`. Es decir, en la
práctica alrededor del 77% del tiempo se comporta como no repartido, diferente del `7,4%`de la estimación idealizada del apartado 
(a). Con ese valor el techo sería `1/0,77 ≈ 1,3` veces. Esta fracción efectiva reúne todo lo que la ley de Amdahl no separa: las
partes no paralelizadas, las etapas limitadas a dos tareas, el costo de crear y esperar tareas y los efectos de memoria.

**Hallazgo abierto.** Las etapas de la tabla 7 suman 861,5 ms, mientras que la ejecución completa de `detectarConIndice`
tardó 1372,4 ms: hay una diferencia de unos 511 ms (37 %) cuyo origen no hemos identificado.
Todavía no sabemos por qué aparece esa diferencia entre las etapas medidas por separado y el flujo completo, y la
investigación sigue abierta. Como observación, si ese tiempo se comportara como trabajo no repartido, el modelo
predeciría unos 1104 ms con 4 núcleos, cercano a los 1133 ms medidos; pero eso es solo una coincidencia del ajuste, no
una medición, y no la usamos como conclusión.

**Conclusión.** Para esta implementación, en esta máquina, el techo realista de la solución con índice paralela es bajo:
entre 1,3 y 1,6 veces según el modelo, frente a 1,2 veces medido. Mientras el índice mantenga el trabajo repartible tan
pequeño, agregar núcleos no ayuda; las mejoras que más rendirían son reducir la parte que no se reparte: paralelizar de
forma recursiva la construcción del índice y abaratar la fusión. Esto coincide con lo visto en clase: disminuir la
fracción secuencial rinde más que aumentar el número de núcleos.

## Anexo: mediciones adicionales

Son las mediciones que usa el análisis además de las tres tablas principales.

### Fracción de parejas que sobreviven al índice

Se midió con n = 100 y t = 500.

| v \ k  | k = 3  | k = 4 | k = 5 |
|--------|--------|-------|-------|
| v = 20 | 100,0% | 77,0% | 7,1%  |
| v = 40 | 97,8%  | 9,3%  | 0,2%  |
| v = 100 | 21,2%  | 0,2%  | 0,0%  |
| v = 400 | 0,2%   | 0,0%  | 0,0%  |

### Tabla 4: cada etapa por separado (ms)

| Docs `n` | huellas | huellasPar | similitudes (todas las parejas) | similitudesPar | indiceInvertido | indiceInvertidoPar |
|----------|---------|------------|---------------------------------|----------------|-----------------|--------------------|
| 50       | 9,4     | 5,2        | 39,7                            | 25,2           | 41,5            | 36,0               |
| 100      | 12,7    | 6,7        | 172,1                           | 84,3           | 109,2           | 86,1               |
| 200      | 27,2    | 20,7       | 1108,8                          | 518,9          | 336,1           | 363,0              |
| 400      | 93,3    | 40,4       | 3728,5                          | 1974,4         | 609,0           | 542,2              |

### Tabla 5: efecto del largo `t`, con n = 200 (ms)

| t    | Directo | Directo par | Veces | Con índice | Con índice par. | Veces |
|------|---------|-------------|-------|------------|-----------------|-------|
| 300  | 644,6   | 317,3       | 2,0   | 371,9      | 209,1           | 1,8   |
| 500  | 740,4   | 547,2       | 1,4   | 393,0      | 328,9           | 1,2   |
| 1000 | 2666,3  | 1277,9      | 2,1   | 1930,0     | 1336,4          | 1,4   |

### Tabla 6: efecto del corte, con n = 200 y t = 500 (ms)

| Corte | Directo par. | Con índice par. | 
|-------|--------------|-----------------|
| 4     | 541,6        | 513,8           | 
| 16    | 559,3        | 418,3           |
| 64    | 567,3        | 386,9           | 
| 256   | 573,8        | 408,7           | 
| 1024  | 560,8        | 555,1           | 
| 4096  | 580,0        | 462,6           | 
| 16384 | 695,5        | 573,4           | 

Referencia secuencial en esta corrida: directo 736,9 ms, con índice 512,6 ms.

### Tabla 7: desglose de la solución con índice (n = 400, ms)

| Etapa                                              | Tiempo (ms) | Parte de la suma (%) | Cómo se reparte |
|----------------------------------------------------|-------------|----------------------|-----------------|
| huellas                                            | 54,6        | 6,3                  | 2 tareas        |
| indiceInvertido                                    | 472,9       | 54,9                 | 2 tareas        |
| parejasCandidatas                                  | 64,0        | 7,4                  | no se reparte   |
| similitudes (solo candidatas)                      | 269,9       | 31,3                 | hasta el corte  |
| ranking                                            | 0,0         | 0,0                  | no se reparte   |
| **Suma de las etapas (secuencial)**                | **861,5**   | 100                  |                 |
| desplazar + fusionar (solo en la versión paralela) | 198,0       |                      | no se reparte   |


## Limitaciones y trabajo pendiente

- **Variabilidad entre mediciones.** Con las mismas condiciones (n = 200, t = 500), la solución directa tardó 1233,0 ms en la tabla 1, 740,4 ms en la tabla 5 y 736,9 ms en la referencia de la tabla 6. La diferencia es mayor de lo que explicaría el cambio de corpus: de n = 100 a n = 200 el tiempo de la tabla 1 se multiplica por 6, cuando por la dependencia en $n^2$ cabría esperar algo cercano a 4. Por eso, la aceleración de 2,3 veces para n = 200 en la tabla 1 debe leerse con cautela; las tablas 5 y 6 sugieren alrededor de 1,4 veces.
- **Un valor por punto.** No se conservaron las corridas individuales ni la desviación, por lo que no se puede separar con rigor una diferencia real de la variabilidad. Las diferencias pequeñas, por ejemplo entre cortes de 4 a 1024 en la solución directa, no deben interpretarse.
- **Una sola máquina.** Todo se midió en un solo computador; con más núcleos los resultados serían otros.
