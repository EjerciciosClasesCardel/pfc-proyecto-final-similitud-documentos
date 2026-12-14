package proyecto

import org.scalatest.funsuite.AnyFunSuite
import org.junit.runner.RunWith
import org.scalatestplus.junit.JUnitRunner
import Similitud._

/**
 * Pruebas de contrato de la versión secuencial: una por función, con los
 * valores de los dos ejemplos del enunciado. No se modifican.
 *
 * La rúbrica pide además cinco casos propios por función, distintos de estos y
 * de los ejemplos del enunciado. Van al final de este archivo o en un archivo
 * nuevo de esta misma carpeta; las dos formas valen.
 */
@RunWith(classOf[JUnitRunner])
class SimilitudTest extends AnyFunSuite {

  val eps = 1e-9

  // Ejemplo 1 del enunciado, con las palabras ya normalizadas para que estas
  // pruebas no dependan unas de otras.
  val d0: Documento = ("d0", Vector("el", "gato", "duerme", "en", "el", "sofa"))
  val d1: Documento = ("d1", Vector("el", "gato", "duerme", "en", "la", "alfombra"))
  val d2: Documento = ("d2", Vector("la", "lluvia", "moja", "el", "parque"))
  val c1: Corpus = Vector(d0, d1, d2)

  // Ejemplo 2 del enunciado.
  val e0: Documento = ("e0", Vector("la", "funcion", "recursiva", "termina",
    "cuando", "llega", "al", "caso", "base"))
  val e1: Documento = ("e1", Vector("toda", "funcion", "recursiva", "termina",
    "cuando", "llega", "al", "caso", "base"))
  val e2: Documento = ("e2", Vector("el", "paralelismo", "divide", "el",
    "trabajo", "en", "tareas", "independientes"))
  val e3: Documento = ("e3", Vector("el", "paralelismo", "divide", "el",
    "trabajo", "en", "hilos", "independientes"))
  val c2: Corpus = Vector(e0, e1, e2, e3)

  test("normalizar: baja a minúsculas y parte en palabras") {
    assert(normalizar("El Gato Duerme") == Vector("el", "gato", "duerme"))
  }

  test("fragmentos: son las ventanas consecutivas, en orden") {
    val ts = Vector("a", "b", "c", "d")
    assert(fragmentos(ts, 2) ==
      Vector(Vector("a", "b"), Vector("b", "c"), Vector("c", "d")))
  }

  test("huella: el ejemplo 1 tiene 4, 4 y 3 fragmentos") {
    assert(huella(d0, 3).size == 4)
    assert(huella(d1, 3).size == 4)
    assert(huella(d2, 3).size == 3)
  }

  test("huellas: hay una huella por documento") {
    assert(huellas(c1, 3).length == 3)
  }

  test("jaccard: ejemplo 2, las dos parejas dan 0.75 y 0.5") {
    assert(math.abs(jaccard(huella(e0, 3), huella(e1, 3)) - 0.75) < eps)
    assert(math.abs(jaccard(huella(e2, 3), huella(e3, 3)) - 0.5) < eps)
  }

  test("parejas: hay n (n - 1) / 2") {
    assert(parejas(5).length == 10)
  }

  test("similitudes: el ejemplo 1 da 1/3, 0 y 0") {
    val hs = huellas(c1, 3)
    val ms = similitudes(hs, parejas(3)).map(_._3)
    assert(math.abs(ms(0) - 2.0 / 6.0) < eps && ms(1) == 0.0 && ms(2) == 0.0)
  }

  test("indiceInvertido: el fragmento inicial de d0 está en d0 y en d1") {
    val idx = indiceInvertido(huellas(c1, 3))
    assert(idx(Vector("el", "gato", "duerme")) == Set(0, 1))
  }

  test("parejasCandidatas: en el ejemplo 2 quedan dos de seis") {
    val idx = indiceInvertido(huellas(c2, 3))
    assert(parejasCandidatas(idx) == Vector((0, 1), (2, 3)))
  }

  test("ranking: ordena de mayor a menor y trunca a p") {
    val ms: Vector[Medicion] = Vector((0, 1, 0.4), (0, 2, 0.1), (1, 2, 0.9))
    assert(ranking(ms, 0.0, 10).map(_._3) == Vector(0.9, 0.4, 0.1))
    assert(ranking(ms, 0.0, 2).length == 2)
  }

  test("detectar: el ejemplo 2 reporta (0, 1) con 0.75 y (2, 3) con 0.5") {
    val r = detectarDirecto(c2, 3, 0.3, 5)
    assert(r.map(m => (m._1, m._2)) == Vector((0, 1), (2, 3)))
    assert(math.abs(r(0)._3 - 0.75) < eps && math.abs(r(1)._3 - 0.5) < eps)
  }

  test("detectar: las dos soluciones coinciden en los ejemplos") {
    assert(detectarDirecto(c1, 3, 0.2, 5) == detectarConIndice(c1, 3, 0.2, 5))
    assert(detectarDirecto(c2, 3, 0.3, 5) == detectarConIndice(c2, 3, 0.3, 5))
  }

  // Pasos Propios : ---------------------------

  SimilitudTest.casos.foreach { e =>
    val c: Corpus = e.palabras.zipWithIndex.map {
      case (palabras, i) => (s"d$i", palabras)
    }
    test(s"normalizar - ${e.nombre}") {
      assert(e.textos.map(normalizar) == e.palabras)
    }

    test(s"fragmentos - ${e.nombre}") {
      assert(e.palabras.map(fragmentos(_, e.k)) == e.ventanas)
    }
    test(s"huella - ${e.nombre}") {
      assert(c.map(huella(_, e.k)) == e.hs)
    }
    test("huellas: hay una huella por documento") {
    assert(huellas(c1, 3).length == 3)
    }
    test("jaccard: ejemplo 2, las dos parejas dan 0.75 y 0.5") {
    assert(math.abs(jaccard(huella(e0, 3), huella(e1, 3)) - 0.75) < eps)
    assert(math.abs(jaccard(huella(e2, 3), huella(e3, 3)) - 0.5) < eps)
    }
    test("parejas: hay n (n - 1) / 2") {
    assert(parejas(5).length == 10)
    }
    test("similitudes: el ejemplo 1 da 1/3, 0 y 0") {
    val hs = huellas(c1, 3)
    val ms = similitudes(hs, parejas(3)).map(_._3)
    assert(math.abs(ms(0) - 2.0 / 6.0) < eps && ms(1) == 0.0 && ms(2) == 0.0)
    }
    test("indiceInvertido: el fragmento inicial de d0 está en d0 y en d1") {
    val idx = indiceInvertido(huellas(c1, 3))
    assert(idx(Vector("el", "gato", "duerme")) == Set(0, 1))
    }


    
  }
}

private[proyecto] object SimilitudTest {
  private def g(texto: String): Fragmento = texto.split(" ").toVector

  case class Caso(nombre: String, k: Int, umbral: Double, tope: Int, corte: Int,
                  textos: Vector[String], palabras: Vector[Vector[String]],
                  ventanas: Vector[Vector[Fragmento]], hs: Vector[Huella], indice: Indice,
                  pares: Vector[Pareja], medidas: Vector[Medicion],
                  candidatas: Vector[Pareja], resultado: Vector[Medicion])



  // Los resultados esperados están escritos aquí, independientemente del detector.
  val casos = Vector(
    Caso("ventanas repetidas", 2, 0, 3, 1,
      Vector("SOL,sol;SOL", "Sol-sol MAR", "mar luz"),
      Vector(Vector("sol", "sol", "sol"), Vector("sol", "sol", "mar"), Vector("mar", "luz")),
      Vector(Vector(g("sol sol"), g("sol sol")), Vector(g("sol sol"), g("sol mar")), Vector(g("mar luz"))),
      Vector(Set[Fragmento](g("sol sol")), Set[Fragmento](g("sol sol"), g("sol mar")), Set[Fragmento](g("mar luz"))),
      Map(g("sol sol") -> Set(0, 1),
        g("sol mar") -> Set(1),
        g("mar luz") -> Set(2)),
      Vector((0, 1), (0, 2), (1, 2)),
      Vector((0, 1, 0.5), (0, 2, 0), (1, 2, 0)),
      Vector((0, 1)),
      Vector((0, 1, 0.5), (0, 2, 0), (1, 2, 0))),
    Caso("palabras acentuadas y empate", 1, 0.5, 2, 2,
      Vector("Árbol 7", "7_ÁRBOL", "7", "luz"),
      Vector(Vector("árbol", "7"), Vector("7", "árbol"), Vector("7"), Vector("luz")),
      Vector(Vector(g("árbol"), g("7")), Vector(g("7"), g("árbol")), Vector(g("7")), Vector(g("luz"))),
      Vector(Set[Fragmento](g("árbol"), g("7")), Set[Fragmento](g("7"), g("árbol")), Set[Fragmento](g("7")), Set[Fragmento](g("luz"))),
      Map(g("árbol") -> Set(0, 1),
        g("7") -> Set(0, 1, 2),
        g("luz") -> Set(3)),
      Vector((0, 1), (0, 2), (0, 3), (1, 2), (1, 3), (2, 3)),
      Vector((0, 1, 1), (0, 2, 0.5), (0, 3, 0), (1, 2, 0.5), (1, 3, 0), (2, 3, 0)),
      Vector((0, 1), (0, 2), (1, 2)),
      Vector((0, 1, 1), (0, 2, 0.5))),
    Caso("documentos cortos", 2, 0, 4, 3,
      Vector("?!", "uno", "uno+dos", "dos/uno"),
      Vector(Vector(), Vector("uno"), Vector("uno", "dos"), Vector("dos", "uno")),
      Vector(Vector(), Vector(), Vector(g("uno dos")), Vector(g("dos uno"))),
      Vector(Set[Fragmento](), Set[Fragmento](), Set[Fragmento](g("uno dos")), Set[Fragmento](g("dos uno"))),
      Map(g("uno dos") -> Set(2),
        g("dos uno") -> Set(3)),
      Vector((0, 1), (0, 2), (0, 3), (1, 2), (1, 3), (2, 3)),
      Vector((0, 1, 0), (0, 2, 0), (0, 3, 0), (1, 2, 0), (1, 3, 0), (2, 3, 0)),
      Vector(),
      Vector((0, 1, 0), (0, 2, 0), (0, 3, 0), (1, 2, 0))),
    Caso("copia entre mitades", 2, 1, 2, 4,
      Vector("Río AZUL", "otra cosa", "río...azul", "RÍO azul", "fin"),
      Vector(Vector("río", "azul"), Vector("otra", "cosa"), Vector("río", "azul"), Vector("río", "azul"), Vector("fin")),
      Vector(Vector(g("río azul")), Vector(g("otra cosa")), Vector(g("río azul")), Vector(g("río azul")), Vector()),
      Vector(Set[Fragmento](g("río azul")), Set[Fragmento](g("otra cosa")), Set[Fragmento](g("río azul")), Set[Fragmento](g("río azul")), Set[Fragmento]()),
      Map(g("río azul") -> Set(0, 2, 3),
        g("otra cosa") -> Set(1)),
      Vector((0, 1), (0, 2), (0, 3), (0, 4), (1, 2), (1, 3), (1, 4), (2, 3), (2, 4), (3, 4)),
      Vector((0, 1, 0), (0, 2, 1), (0, 3, 1), (0, 4, 0), (1, 2, 0), (1, 3, 0), (1, 4, 0), (2, 3, 1), (2, 4, 0), (3, 4, 0)),
      Vector((0, 2), (0, 3), (2, 3)),
      Vector((0, 2, 1), (0, 3, 1))),
    Caso("solapamiento parcial", 2, 0.3, 8, 128,
      Vector("a,b,c,d", "a b c x", "b c d", "x:y:z"),
      Vector(Vector("a", "b", "c", "d"), Vector("a", "b", "c", "x"), Vector("b", "c", "d"), Vector("x", "y", "z")),
      Vector(Vector(g("a b"), g("b c"), g("c d")), Vector(g("a b"), g("b c"), g("c x")), Vector(g("b c"), g("c d")), Vector(g("x y"), g("y z"))),
      Vector(Set[Fragmento](g("a b"), g("b c"), g("c d")), Set[Fragmento](g("a b"), g("b c"), g("c x")), Set[Fragmento](g("b c"), g("c d")), Set[Fragmento](g("x y"), g("y z"))),
      Map(g("a b") -> Set(0, 1),
        g("b c") -> Set(0, 1, 2),
        g("c d") -> Set(0, 2),
        g("c x") -> Set(1),
        g("x y") -> Set(3),
        g("y z") -> Set(3)),
      Vector((0, 1), (0, 2), (0, 3), (1, 2), (1, 3), (2, 3)),
      Vector((0, 1, 0.5), (0, 2, 2.0 / 3.0), (0, 3, 0), (1, 2, 0.25), (1, 3, 0), (2, 3, 0)),
      Vector((0, 1), (0, 2), (1, 2)),
      Vector((0, 2, 2.0 / 3.0), (0, 1, 0.5))))
}




