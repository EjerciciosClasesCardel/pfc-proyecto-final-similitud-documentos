# Conclusiones

Durante el desarrollo del proyecto se aprendió que detectar similitudes entre documentos requiere varios procesos, 
como normalizar textos, generar fragmentos y calcular su similitud mediante Jaccard. También descubrimos que no basta 
que el programa funcione, sino que debemos comprobar que sus funciones produzcan resultados correctos y analizar su 
eficiencia

Si volviéramos a comenzar, organizaríamos mejor las pruebas desde el inicio y evaluaríamos antes las diferentes 
soluciones. Esto nos permitiría identificar errores más fácilmente y comparar el rendimiento de los algoritmos con mayor
precisión.

Finalmente, comprendimos que el rendimiento depende tanto del algoritmo usado como de la cantidad de documentos. Aunque 
realizamos pruebas con corpus de hasta 400 documentos, todavía desconocemos el límite real de nuestra solución. Quedó 
pendiente evaluar conjuntos más grandes, optimizar algunas operaciones y aclarar las diferencias encontradas en las 
mediciones 

## Andrés

Me encargué de `normalizar`, `fragmentos`, `jaccard`, `parejas`, `parejasCandidatas` y `ranking`, son sus informes de 
proceso y de correción, Son las etapas que no se reparten entre hilos: en la solución con índice con n = 400,
`parejasCandidatas` toma 15,7 ms (4,7 % del total) y `ranking` solo 0,011 ms, así que paralelizarlas no habría dado ganancia.

Lo que resultó distinto de lo esperado fue la comparación entre el índice y el paralelismo. 
Esperaba que el índice rindiera más. En el Mac pasó lo contrario en todos los tamaños: con n = 400 
la solución directa paralela mejora 5,5 veces y el índice secuencial 3,1 veces. Con  = 50 el índice 
ni siquiera gana (23,2 ms contra 22,0 ms del directo), porque construirlo tiene un costo fijo. 

Si empezara de nuevo, cambiaría `parejasCandidatas`: hoy genera todas las parejas hasta el mayor índice y las filtra, en vez
de construir directamente las candidatas. No medí esa alternativa, así que es una opinión, el beneficio sería pequeño porque
la etapa pesa menos del 5%.