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
object  SimilitudPar {

  /** Resume las dos mitades del corpus en paralelo. */
  def huellasPar(c: Corpus, k: Int): Vector[Huella] = {
    val (izquierda, derecha) = c.splitAt(c.size / 2)
    val (a, b) = parallel(huellas(izquierda, k), huellas(derecha, k))
    a ++ b
  }

  /**
   * Dividir y vencer sobre el vector de parejas: por debajo de `corte` se
   * resuelve secuencialmente, y por encima se parte en dos mitades que se
   * calculan en paralelo. El orden de las mediciones es el de `ps`.
   */
  def similitudesPar(hs: Vector[Huella], ps: Vector[Pareja],
                     corte: Int): Vector[Medicion] = {
    // Una pareja es indivisible, incluso cuando el corte vale uno.
    if (ps.size <= 1 || ps.size < corte) similitudes(hs, ps)
    else {
      val (izquierda, derecha) = ps.splitAt(ps.size / 2)
      val pendiente = task(similitudesPar(hs, derecha, corte))
      val medidas = similitudesPar(hs, izquierda, corte)
      medidas ++ pendiente.join()
    }
  }

  /**
   * Une dos índices. Cuando un fragmento está en los dos, el conjunto
   * resultante es la unión de los dos conjuntos de documentos.
   */
  def fusionar(i1: Indice, i2: Indice): Indice = i2.foldLeft(i1) { case (indice, (g, posiciones)) =>
<<<<<<< HEAD
    indice.updated(g, indice.getOrElse(g, Set.empty[Int]) ++ posiciones)
  }
=======
      indice.updated(g, indice.getOrElse(g, Set.empty[Int]) ++ posiciones)
    }
>>>>>>> 71582ff (Actualiza SimilitudPar)

  /**
   * Construye el índice de cada mitad en paralelo y los fusiona.
   *
   * Cuidado con las posiciones: la mitad derecha se indexa sobre un vector que
   * empieza en cero, así que sus documentos quedan desplazados respecto del
   * corpus completo, y nada en los tipos lo advierte.
   */
  def indiceInvertidoPar(hs: Vector[Huella]): Indice = {
    val mitad = hs.size / 2
    val (izquierda, derecha) = hs.splitAt(mitad)
    val (a, b) = parallel(indiceInvertido(izquierda), {
      // La posición local cero a la derecha corresponde a mitad en el corpus.
      indiceInvertido(derecha).map { case (g, docs) => g -> docs.map(_ + mitad) }
    })
    fusionar(a, b)
  }

  /** La solución directa, con las huellas y las comparaciones en paralelo. */
  def detectarDirectoPar(c: Corpus, k: Int, umbral: Double, p: Int,
                         corte: Int): Vector[Medicion] = {
    val hs = huellasPar(c, k)
    ranking(similitudesPar(hs, parejas(c.size), corte), umbral, p)
  }

  /** La solución con índice, con las tres etapas en paralelo. */
  def detectarConIndicePar(c: Corpus, k: Int, umbral: Double, p: Int,
                           corte: Int): Vector[Medicion] = {
    val hs = huellasPar(c, k)
    val ps = parejasCandidatas(indiceInvertidoPar(hs))
    val mediciones = similitudesPar(hs, ps, corte)
    val primeras = ranking(mediciones, umbral, p)
    if (umbral > 0 || primeras.size >= p) primeras
    else {
      // Las ausentes tienen valor conocido cero y solo hacen falta los puestos libres.
      val medidas = ps.toSet
      val ceros = for {
        i <- (0 until c.size).iterator
        j <- (i + 1 until c.size).iterator if !medidas.contains((i, j))
      } yield (i, j, 0.0)
      primeras ++ ceros.take(p - primeras.size)
    }
  }
}
