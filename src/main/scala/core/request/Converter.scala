package scalactite
package core.request

trait Converter[IN, OUT, FMT <: Format] {
  def convert(from: IN): Either[Converter.Error, OUT]
}


object Converter {
  type Error = String

  implicit def identity[T]: Converter[T, T, Format.Plain] = Right(_)

  implicit def derived[IN, MED, OUT, FMT <: Format]
                      (implicit c1: Converter[IN, MED, FMT],
                       c2: Converter[MED, OUT, FMT]
                      ): Converter[IN, OUT, FMT] =
    x => c1.convert(x).flatMap(c2.convert)
}
