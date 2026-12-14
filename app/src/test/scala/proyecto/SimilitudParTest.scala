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

  // Pasos Propios : ---------------------------
  SimilitudTest.casos.foreach { e =>
    val c: Corpus = e.palabras.zipWithIndex.map { case (ts, i) => ("D" + i, ts) }
    test(s"huellasPar - ${e.nombre}") {
      assert(huellasPar(c, e.k) == e.hs)
    }
    test(s"similitudesPar - ${e.nombre}") {
      assert(similitudesPar(e.hs, e.pares.reverse, e.corte) == e.medidas.reverse)
    }
    test(s"fusionar - ${e.nombre}") {
      val medio = c.size / 2
      val a = e.indice.map { case (g, ids) => g -> ids.filter(_ < medio) }.filter(_._2.nonEmpty)
      val b = e.indice.map { case (g, ids) => g -> ids.filter(_ >= medio) }.filter(_._2.nonEmpty)
      assert(fusionar(a, b) == e.indice)
    }
    test(s"indiceInvertidoPar - ${e.nombre}") {
      assert(indiceInvertidoPar(e.hs) == e.indice)
    }
    test(s"detectarDirectoPar - ${e.nombre}") {
      assert(detectarDirectoPar(c, e.k, e.umbral, e.tope, e.corte) == e.resultado)
    }
    test(s"detectarConIndicePar - ${e.nombre}") {
      assert(detectarConIndicePar(c, e.k, e.umbral, e.tope, e.corte) == e.resultado)
    }
  }

  test("dos huellas vacías y corpus vacío") {
    assert(jaccard(Set.empty, Set.empty) == 0.0)
    assert(detectarConIndicePar(Vector.empty, 2, 0.0, 5, 1).isEmpty)
  }

  test("copia completa inyectada en un corpus de un documento") {
    val c = corpusConCopias(1, 10, 5, 1, 1.0)
    assert(detectarConIndicePar(c, 3, 1.0, 1, 2) == Vector((0, 1, 1.0)))
  }

  test("corpusConCopias: con tres candidatos al ranking gana el prefijo copiado") {
    val generados = corpusConCopias(1, 4, 8, 1, 0.75)
    val (original, copia) = (generados(0), generados(1))
    assert(copia._2.take(3) == original._2.take(3))
    val ajeno: Documento = ("otro", Vector("sur", "norte", "este", "oeste"))
    val corpus = Vector(original, ajeno, copia)

    // Enumeración independiente de los tres bigramas posibles de un texto de cuatro palabras.
    def bigramas(d: Documento): Set[(String, String)] = {
      val w = d._2
      Set((w(0), w(1)), (w(1), w(2)), (w(2), w(3)))
    }
    val a = bigramas(original)
    val b = bigramas(copia)
    val valor = (a intersect b).size.toDouble / (a union b).size
    val esperado = Vector((0, 2, valor), (0, 1, 0.0), (1, 2, 0.0))
    assert(detectarDirecto(corpus, 2, 0.0, 3) == esperado)
    assert(detectarConIndice(corpus, 2, 0.0, 3) == esperado)
    assert(detectarDirectoPar(corpus, 2, 0.0, 3, 1) == esperado)
    assert(detectarConIndicePar(corpus, 2, 0.0, 3, 1) == esperado)
  }

  test("copia parcial: la pareja con Jaccard 1/2 supera a la pareja con 1/5") {
    val original: Documento = ("original", Vector("a", "b", "c", "d"))
    // Con un vocabulario de tamaño uno, la cuarta palabra de la copia siempre es p0.
    val copia = copiaParcial(original, "copia", 0.75, 1)
    val rival: Documento = ("rival", Vector("x", "b", "c", "y"))
    val c = Vector(original, rival, copia)
    val esperado = Vector((0, 2, 0.5), (0, 1, 0.2), (1, 2, 0.2))
    assert(copia._2 == Vector("a", "b", "c", "p0"))
    assert(detectarDirecto(c, 2, 0.1, 3) == esperado)
    assert(detectarConIndice(c, 2, 0.1, 3) == esperado)
    assert(detectarDirectoPar(c, 2, 0.1, 3, 1) == esperado)
    assert(detectarConIndicePar(c, 2, 0.1, 3, 1) == esperado)
  }

  if (sys.env.get("MEDIR_SIMILITUD").contains("1")) {
    test("ScalaMeter verifica los cuatro rankings y mide los detectores") {
      import org.scalameter._
      val medidor = config(
        Key.exec.minWarmupRuns := 1,
        Key.exec.maxWarmupRuns := 2,
        Key.exec.benchRuns := 1
      ).withWarmer(new Warmer.Default)

      // Cada muestra usa el calentamiento de ScalaMeter. La mediana excluye esos tiempos.
      def medir[A](calculo: => A): Double = {
        val muestras = Vector.fill(3) {
          val tiempo = medidor measure { calculo }
          tiempo.value
        }
        muestras.sorted.apply(1)
      }

      // Una palabra depende solo de su documento, su posición y el vocabulario.
      // La mezcla de bits permite reproducir el corpus sin un generador compartido.
      def corpus(n: Int, t: Int, v: Int): Corpus =
        Vector.tabulate(n) { i =>
          val palabras = Vector.tabulate(t) { j =>
            val mezcla = scala.util.hashing.MurmurHash3.mix(20261129 + i, j)
            val codigo = scala.util.hashing.MurmurHash3.finalizeHash(mezcla, 2)
            "p" + Math.floorMod(codigo, v)
          }
          ("D" + i, palabras)
        }

      println("JVM " + System.getProperty("java.runtime.version") +
        " / procesadores " + Runtime.getRuntime.availableProcessors())
      val regimenes = for {
        v <- Vector(20, 32, 40, 80)
        k <- Vector(3, 4)
      } yield {
        val hs = huellas(corpus(50, 300, v), k)
        (v, k, parejasCandidatas(indiceInvertido(hs)).size)
      }
      println("REGIMEN " + regimenes.mkString(" "))

      val base = huellas(corpus(100, 300, 32), 4)
      val pares = parejas(base.size)
      val cortes = Vector(8, 32, 128, 512).map { corte =>
        corte -> medir(similitudesPar(base, pares, corte))
      }
      val corte = cortes.minBy(_._2)._1
      println("CORTES " + cortes.mkString(" "))
      println("FILA n pares candidatas huellasSeq huellasPar similitudesSeq similitudesPar " +
        "indiceSeq indicePar directoSeq directoPar conIndiceSeq conIndicePar " +
        "generarCandidatas ranking medirCandidatas fusion indexarMitadesEnSerie (ms)")
      Vector(50, 100, 200, 400).foreach { n =>
        val c = corpus(n, 300, 32)
        val hs = huellas(c, 4)
        val idx = indiceInvertido(hs)
        val ps = parejas(n)
        val candidatas = parejasCandidatas(idx)
        val ms = similitudes(hs, candidatas)
        val umbral = 0.001
        val p = 20
        val referencia = detectarDirecto(c, 4, umbral, p)
        assert(Vector(detectarConIndice(c, 4, umbral, p),
          detectarDirectoPar(c, 4, umbral, p, corte),
          detectarConIndicePar(c, 4, umbral, p, corte)).forall(_ == referencia))
        val (izq, der) = hs.splitAt(n / 2)
        val indiceIzq = indiceInvertido(izq)
        def derechaGlobal(): Indice =
          indiceInvertido(der).map { case (g, ids) => g -> ids.map(_ + izq.size) }
        val indiceDer = derechaGlobal()
        val tiempos = Vector(
          medir(huellas(c, 4)), medir(huellasPar(c, 4)),
          medir(similitudes(hs, ps)), medir(similitudesPar(hs, ps, corte)),
          medir(indiceInvertido(hs)), medir(indiceInvertidoPar(hs)),
          medir(detectarDirecto(c, 4, umbral, p)), medir(detectarDirectoPar(c, 4, umbral, p, corte)),
          medir(detectarConIndice(c, 4, umbral, p)), medir(detectarConIndicePar(c, 4, umbral, p, corte)),
          medir(parejasCandidatas(idx)), medir(ranking(ms, umbral, p)),
          medir(similitudes(hs, candidatas)), medir(fusionar(indiceIzq, indiceDer)),
          medir((indiceInvertido(izq), derechaGlobal())))
        println(s"FILA $n ${ps.size} ${candidatas.size} " + tiempos.map(x => f"$x%.3f").mkString(" "))
      }
    }
  }
}
