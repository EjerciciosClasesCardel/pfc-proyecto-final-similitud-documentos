package proyecto

import org.scalatest.funsuite.AnyFunSuite
import org.junit.runner.RunWith
import org.scalatestplus.junit.JUnitRunner
import Similitud._
import SimilitudPar._

/**
 * Pruebas de contrato de la versión paralela: cada una compara contra la
 * versión secuencial, que es la condición que pide el enunciado. No se
 * modifican.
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

  val eps = 1e-9

  def corpusFijo(n: Int, t: Int, v: Int): Corpus =
    Vector.tabulate(n)(i =>
      ("F" + i, Vector.tabulate(t)(j => "w" + ((i * 7 + j * 3 + i * j) % v))))

  test("huellasPar: da lo mismo que la secuencial") {
    assert(huellasPar(c1, 3) == huellas(c1, 3))
    assert(huellasPar(c2, 3) == huellas(c2, 3))
  }

  test ("huellasPar: un corpus vacio da un vector vacio") {
    assert(huellasPar (Vector(), 3) == Vector())
    assert(huellasPar (Vector(), 3) == huellas(Vector(), 3))
  }

  test ("huellasPar: un solo documento, con una de las mitades vacias") {
    val c: Corpus = Vector(c2(0))
    assert(huellasPar(c, 3) == huellas(c, 3))
    assert(huellasPar(c, 3).length == 1)
    assert(huellasPar(c, 3).head == huella(c2(0), 3))
  }

  test ("huellasPar: con un numero impar de documentos no pierde ninguno") {
    val c = corpusFijo(7, 12, 5)
    assert(huellasPar(c, 2).length == 7)
    assert(huellasPar(c, 2) == huellas(c, 2))
  }

  test ("huellasPar: conserva el orden, la huella i es la del documento i"){
    val c = corpusFijo(9, 15, 6)
    val hs = huellasPar(c, 3)
    assert(c.indices.forall(i => hs(i) == huella(c(i), 3)))
  }

  test ("huellasPar: con k mayor que el documento todas las huellas son vacias"){
    val hs = huellasPar(c2, 30)
    assert(hs.length == c2.length)
    assert(hs.forall(_.isEmpty))
    assert(hs == huellas(c2, 30))
  }

  test("similitudesPar: da lo mismo que la secuencial, y conserva el orden") {
    val hs = huellas(c2, 3)
    val ps = parejas(c2.length)
    assert(similitudesPar(hs, ps, 1) == similitudes(hs, ps))
    assert(similitudesPar(hs, ps, 100) == similitudes(hs, ps))
  }

  test ("similitudesPar: sin parejas da un vector vacio, con cualquier corte"){
    val hs = huellas(c2, 3)
    assert(similitudesPar(hs, Vector(), 1)== Vector())
    assert(similitudesPar(hs, Vector(), 0)== Vector())
    assert(similitudesPar(hs, Vector(), 100)== Vector())
  }

  test("similitudesPar: un corte cero o negativo termina y da lo mismo"){
    val hs = huellas(c2, 3)
    val ps = parejas(c2.length)
    assert(similitudesPar(hs, ps, 0) == similitudes(hs, ps))
    assert(similitudesPar(hs, ps, -5) == similitudes(hs, ps))
  }

  test("similitudesPar: da lo mismo con cualquier corte, de 1 a mas que las parejas"){
    val c = corpusFijo(8, 20, 6)
    val hs = huellas(c, 2)
    val ps = parejas(c.length)
    val esperado = similitudes(hs, ps)
    assert((1 to ps.length + 1).forall(corte => similitudesPar(hs, ps, corte) == esperado))
  }

  test("similitudesPar: los valores del ejemplo 2 son 0.75, 0.5 y cuatro ceros"){
    val hs = huellas(c2, 3)
    val ms = similitudesPar(hs, parejas(4), 1)
    assert(ms.map {case (i, j, _)=> (i,j)} == parejas(4))
    assert(math.abs(ms(0)._3 - 0.75) < eps)
    assert(math.abs(ms(5)._3 - 0.5) < eps)
    assert(Vector(1, 2, 3, 4).forall(i => ms(i)._3 == 0.0))
  }

  test("similitudesPar: respeta el orden de ps aunque no sea el natural"){
    val hs = huellas(c2, 3)
    val ps: Vector[Pareja]= Vector((2,3), (0,1), (1,3), (0,3), (1,2))
    val ms = similitudesPar(hs, ps, 2)
    assert(ms == similitudes(hs, ps))
    assert(ms.map {case (i, j, _) => (i, j)} == ps)
  }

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

  // --- Pruebas propias para detectarDirectoPar ---
  test("detectarDirectoPar propio 1: corpus vacío o de un solo documento produce ranking vacío") {
    assert(detectarDirectoPar(Vector.empty, 3, 0.2, 5, 2).isEmpty)
    assert(detectarDirectoPar(Vector(c1(0)), 3, 0.2, 5, 2).isEmpty)
  }

  test("detectarDirectoPar propio 2: coincide con detectarDirecto para múltiples valores de corte") {
    val c = corpusFijo(10, 18, 6)
    val esperado = detectarDirecto(c, 3, 0.15, 10)
    assert(Vector(1, 2, 4, 16, 100).forall(corte =>
      detectarDirectoPar(c, 3, 0.15, 10, corte) == esperado))
  }

  test("detectarDirectoPar propio 3: respeta desempate por índices y tope p ante copias idénticas") {
    val doc: Documento = ("d", Vector("a", "b", "c", "d"))
    val cIguales: Corpus = Vector(doc, doc, doc, doc)
    val res = detectarDirectoPar(cIguales, 2, 0.9, 3, 1)
    assert(res.map(m => (m._1, m._2)) == Vector((0, 1), (0, 2), (0, 3)))
  }

  test("detectarDirectoPar propio 4: umbral 1.0 solo incluye documentos con huellas idénticas") {
    val dA: Documento = ("A", Vector("uno", "dos", "tres", "cuatro"))
    val dB: Documento = ("B", Vector("uno", "dos", "tres", "cinco"))
    val dC: Documento = ("C", Vector("uno", "dos", "tres", "cuatro"))
    val res = detectarDirectoPar(Vector(dA, dB, dC), 2, 1.0, 5, 1)
    assert(res.length == 1 && res.head._1 == 0 && res.head._2 == 2 && math.abs(res.head._3 - 1.0) < eps)
  }

  test("detectarDirectoPar propio 5: detecta la pareja copiada en primer lugar") {
    val base = corpusFijo(6, 30, 12)
    val copia: Documento = ("copia0", base(0)._2.take(24) ++ Vector("z1", "z2", "z3", "z4", "z5", "z6"))
    val c = base :+ copia
    val res = detectarDirectoPar(c, 3, 0.2, 5, 3)
    assert(res.nonEmpty && res.head._1 == 0 && res.head._2 == 6)
    assert(res == detectarDirecto(c, 3, 0.2, 5))
  }
}
