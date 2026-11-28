package proyecto

import common._
import Similitud._

/**
 * Detección de similitud entre documentos — versión paralela.
 *
 * Hay paralelismo de datos donde cada documento se resume por separado, y
 * paralelismo de tareas, dividir y vencer, donde se reparten las parejas por
 * comparar, que es donde está el grueso del trabajo.
 *
 * Complete cada función con `parallel` y `task` del paquete `common`. Las
 * firmas no se modifican, y cada versión paralela tiene que dar exactamente lo
 * mismo que su versión secuencial.
 */
object SimilitudPar {

  /** Resume las dos mitades del corpus en paralelo. */
  def huellasPar(c: Corpus, k: Int): Vector[Huella] = {

    val (corpusIzq, corpusDer) = c.splitAt(c.length / 2)
    val (huellasIzq, huellasDer) = parallel(huellas(corpusIzq, k), huellas(corpusDer, k))
    huellasIzq ++ huellasDer
  }
  /**
   * Dividir y vencer sobre el vector de parejas: por debajo de `corte` se
   * resuelve secuencialmente, y por encima se parte en dos mitades que se
   * calculan en paralelo. El orden de las mediciones es el de `ps`.
   */
  def similitudesPar(hs: Vector[Huella], ps: Vector[Pareja],
                     corte: Int): Vector[Medicion] = {
    // Caso base: Si la cantidad de parejas es menor o igual al corte, o existe como máximo
    // una pareja, se usa la solución secuencial
    if (ps.length <= corte || ps.length <= 1){
      similitudes(hs, ps)
    }
    else{
      // Ejecuta las dos llamadas recursivas en paralelo, cada tarea calcula las
      // similitudes de su mitad
      val (izq, der) = ps.splitAt(ps.length / 2)
      val (mIzq, mDer) = parallel(
        similitudesPar(hs, izq, corte),
        similitudesPar(hs, der, corte))
      // Concatena las mediciones de ambas mitades, conservando el orden original de las parejas
      mIzq ++ mDer

    }
  }

  /**
   * Une dos índices. Cuando un fragmento está en los dos, el conjunto
   * resultante es la unión de los dos conjuntos de documentos.
   */
  def fusionar(i1: Indice, i2: Indice): Indice = {
    // Función auxiliar que obtiene los fragmentos asociados a un fragmento dentro de un índice
    def docs(idx: Indice, f: Fragmento): Set[Int] = {
      // Comprueba si el fragmento existe en el índice
      if (idx.contains(f)) {
        // Devuelve el conjunto de documentos asociados
        idx(f)
      }
      else {
        // Si el fragmento no existe, devuelve un conjunto vacío
        Set()
      }
    }
    // Recorre las entradas del segundo índice usando el primer índice
    // como acumulador inicial
    i2.foldLeft(i1){
      // acc: índice acumulado hasta el momento
      // f: fragmento que se está procesando
      // ds: conjunto de documentos asociados al fragmento
        case (acc, (f, ds)) =>
          // Obtiene los documentos existentes en el acumulador los une con los documentos del
          // segundo índice y genera un nuevo mapa actualizado
          acc + (f -> (docs(acc, f) ++ds))
    }

  }

  /**
   * Construye el índice de cada mitad en paralelo y los fusiona.
   *
   * Cuidado con las posiciones: la mitad derecha se indexa sobre un vector que
   * empieza en cero, así que sus documentos quedan desplazados respecto del
   * corpus completo, y nada en los tipos lo advierte.
   */
  def indiceInvertidoPar(hs: Vector[Huella]): Indice = {
    // Calcula la posición central del vector de huellas
    val m = hs.length / 2
    // Divide el vector de huellas en dos mitades
    val (izq, der) = hs.splitAt(m)
    // Construye el índice invertido de cada mitad mediante dos tareas ejecutadas en paralelo
    val(iIzq, iDer) = parallel(
      indiceInvertido(izq),
      indiceInvertido(der)
    )
    // Corrige las posiciones de los documentos pertenecientes a la mitad derecha
    val iDerDesplazado: Indice = {
      // Recorre cada entrada del índice derecho
      iDer.map{
        // f: Representa el fragmento
        // ds: Conjunto de posiciones de los documentos asociados
        // Suma m a cada posición para recuperar su posición original en el vector completo
        case(f, ds) => (f, ds.map(d => d + m))
      }
    }
    // Fusiona el índice izquierdo con el índice derecho después de haber corregido
    // sus posiciones
    fusionar(iIzq, iDerDesplazado)

  }

  /** La solución directa, con las huellas y las comparaciones en paralelo. */
  def detectarDirectoPar(c: Corpus, k: Int, umbral: Double, p: Int,
                         corte: Int): Vector[Medicion] = {
    val huellasCorpus = huellasPar(c, k)
    val todasLasParejas = parejas(huellasCorpus.length)
    ranking(similitudesPar(huellasCorpus, todasLasParejas, corte), umbral, p)
  }

  /** La solución con índice, con las tres etapas en paralelo. */
  def detectarConIndicePar(c: Corpus, k: Int, umbral: Double, p: Int,
                           corte: Int): Vector[Medicion] = {
    // Calcula las huellas de los documentos en paralelo usando fragmentos
    // de k palabras consecutivas
    val hs = huellasPar(c, k)
    // Construye el índice invertido en paralelo asociando cada fragmento con los
    // documentos que lo contienen
    val idx = indiceInvertidoPar(hs)
    // Genera el ranking de las parejas sospechosas
    ranking(
      // Calcula en paralelo las similitudes de las parejas candidatas obtenidas del índice
      // invertido, el corte determina cuándo se usa la versión secuencial
      similitudesPar(hs, parejasCandidatas(idx), corte),
      // Similitud mínima que alcanza una pareja para ser incluida en el ranking
      umbral,
      // Cantidad máxima de mediciones que se devuelven
      p
    )
  }

}
