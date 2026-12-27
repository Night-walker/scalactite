package scalactite
package core.request

trait Converter[IN, OUT, FMT <: Format] {
  def convert(from: IN): Either[Converter.Error, OUT]
}

object Converter {
  type Error = String

  implicit def identity[T]: Converter[T, T, Format.Plain] = Right(_)
}
