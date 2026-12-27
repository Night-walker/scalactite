package scalactite
package core.request

trait Converter[IN, OUT, FMT <: Format] {
  def convert(from: IN): Either[Converter.Error, OUT]
}

object Converter {
  type Error = String

  implicit def identity[T]: Converter[T, T, Format.Plain] = Right(_)

  implicit def composite[IN, OUT]
                        (implicit base: Converter[IN, Seq[String], Format.Plain],
                         nested: Converter[String, OUT, Format.Plain]
                        ): Converter[IN, Seq[OUT], Format.Plain] =
    from => base.convert(from).flatMap(convertWith(_, nested))

  private def convertWith[T](seq: Seq[String],
                         converter: Converter[String, T, Format.Plain]
                        ): Either[Converter.Error, Seq[T]] = {
    val mapped = seq.map { item =>
      converter.convert(item) match {
        case Right(value) => value
        case Left(error) => return Left(error)
      }
    }

    Right(mapped)
  }
}
