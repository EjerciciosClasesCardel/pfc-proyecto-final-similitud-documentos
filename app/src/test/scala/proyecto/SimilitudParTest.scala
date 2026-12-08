
package proyecto

import org.scalatest.funsuite.AnyFunSuite
import org.junit.runner.RunWith
import org.scalatestplus.junit.JUnitRunner
import Similitud._
import SimilitudPar._

/**
 * Pruebas de contrato de la versión paralela: cada una compara contra la
 * versión secuencial, que es la condición que pide el enunciado.
 */
@RunWith(classOf[JUnitRunner])
class SimilitudParTest extends AnyFunSuite {

  val c1: Corpus = Vector(
    ("d0", Vector("el", "gato", "duerme", "en", "el", "sofa")),
    ("d1", Vector("el", "gato", "duerme", "en", "la", "alfombra")),
    ("d2", Vector("la", "lluvia", "moja", "el", "parque")))

  val c2: Corpus = Vector(
    ("e0", Vector("la", "funcion", "recursiva", "termina", "cuando", "llega",
      "al", "caso", "base")),
    ("e1", Vector("toda", "funcion", "recursiva", "termina", "cuando", "llega",
      "al", "caso", "base")),
    ("e2", Vector("el", "paralelismo", "divide", "el", "trabajo", "en",
      "tareas", "independientes")),
    ("e3", Vector("el", "paralelismo", "divide", "el", "trabajo", "en",
      "hilos", "independientes")))

  // Corpus adicionales para las pruebas
  val cVacio: Corpus = Vector.empty

  val cUno: Corpus = Vector(
    ("u0", Vector("el", "gato", "duerme", "en", "casa")))

  val cDos: Corpus = Vector(
    ("v0", Vector("el", "gato", "duerme", "en", "casa")),
    ("v1", Vector("el", "perro", "duerme", "en", "casa")))

  // Pruebas originales del profesor

  test("huellasPar: da lo mismo que la secuencial") {
    assert(huellasPar(c1, 3) == huellas(c1, 3))
    assert(huellasPar(c2, 3) == huellas(c2, 3))
  }

  test("similitudesPar: da lo mismo que la secuencial, y conserva el orden") {
    val hs = huellas(c2, 3)
    val ps = parejas(c2.length)
    assert(similitudesPar(hs, ps, 1) == similitudes(hs, ps))
    assert(similitudesPar(hs, ps, 100) == similitudes(hs, ps))
  }

  // Cinco pruebas adicionales para huellasPar

  test("huellasPar: funciona con un corpus vacio") {
    assert(huellasPar(cVacio, 2) == huellas(cVacio, 2))
  }

  test("huellasPar: funciona con un solo documento") {
    assert(huellasPar(cUno, 2) == huellas(cUno, 2))
  }

  test("huellasPar: funciona con dos documentos") {
    assert(huellasPar(cDos, 2) == huellas(cDos, 2))
  }

  test("huellasPar: conserva los resultados con un numero impar de documentos") {
    assert(huellasPar(c1, 3) == huellas(c1, 3))
  }

  test("huellasPar: conserva los resultados con un numero par de documentos") {
    assert(huellasPar(c2, 3) == huellas(c2, 3))
  }

  // Cinco pruebas adicionales para similitudesPar

  test("similitudesPar: funciona cuando no hay parejas") {
    val hs = huellas(cUno, 2)
    val ps = parejas(cUno.length)
    assert(similitudesPar(hs, ps, 1) == similitudes(hs, ps))
  }

  test("similitudesPar: funciona con una sola pareja") {
    val hs = huellas(cDos, 2)
    val ps = parejas(cDos.length)
    assert(similitudesPar(hs, ps, 1) == similitudes(hs, ps))
  }

  test("similitudesPar: funciona con un numero impar de parejas") {
    val hs = huellas(c1, 2)
    val ps = parejas(c1.length)
    assert(similitudesPar(hs, ps, 1) == similitudes(hs, ps))
  }

  test("similitudesPar: funciona con un numero par de parejas") {
    val hs = huellas(c2, 2)
    val ps = parejas(c2.length)
    assert(similitudesPar(hs, ps, 2) == similitudes(hs, ps))
  }

  test("similitudesPar: funciona cuando el corte es igual al numero de parejas") {
    val hs = huellas(c1, 2)
    val ps = parejas(c1.length)
    assert(similitudesPar(hs, ps, ps.length) == similitudes(hs, ps))
  }

  // Pruebas originales de las demás funciones

  test("fusionar: une los conjuntos del fragmento que está en los dos") {
    val g: Fragmento = Vector("a", "b")
    val h: Fragmento = Vector("c", "d")
    val i1: Indice = Map(g -> Set(0), h -> Set(1))
    val i2: Indice = Map(g -> Set(2))
    assert(fusionar(i1, i2) == Map(g -> Set(0, 2), h -> Set(1)))
    assert(fusionar(i1, Map()) == i1)
  }

  test("indiceInvertidoPar: da lo mismo que la secuencial en los ejemplos") {
    assert(indiceInvertidoPar(huellas(c1, 3)) == indiceInvertido(huellas(c1, 3)))
    assert(indiceInvertidoPar(huellas(c2, 3)) == indiceInvertido(huellas(c2, 3)))
  }

  test("detectar: las cuatro versiones coinciden") {
    val directo = detectarDirecto(c2, 3, 0.3, 5)
    assert(detectarConIndice(c2, 3, 0.3, 5) == directo)
    assert(detectarDirectoPar(c2, 3, 0.3, 5, 2) == directo)
    assert(detectarConIndicePar(c2, 3, 0.3, 5, 2) == directo)
  }
}
