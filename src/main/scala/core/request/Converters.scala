package scalactite
package core.request

import java.util.Base64
import scala.util.{Failure, Success, Try}
import core.request.Converter.Error

object Converters {

 implicit object StringToInt extends Converter[String, Int, Format.Plain] {

   override def convert(from: String): Either[Error, Int] = Try(from.toInt) match {
     case Success(value) => Right(value)
     case Failure(exception) => Left(s"String [Plain] => Int conversion error: ${exception.getMessage}")
   }
 }

  implicit object IntToString extends Converter[Int, String, Format.Plain] {
    override def convert(from: Int): Either[Error, String] = Right(from.toString)
  }

  implicit object Base64StringToBytes extends Converter[String, Array[Byte], Format.Base64] {
    private val decoder = Base64.getDecoder

    override def convert(from: String): Either[Error, Array[Byte]] = Try(decoder.decode(from)) match {
      case Success(value) => Right(value)
      case Failure(exception) => Left(s"Base64 decoding error: ${exception.getMessage}")
    }
  }

  implicit object BytesToBase64String extends Converter[Array[Byte], String, Format.Base64] {
    private val encoder = Base64.getEncoder

    override def convert(from: Array[Byte]): Either[Error, String] =
      Right(encoder.encodeToString(from))
  }

  implicit object StringToSeq extends Converter[String, Seq[String], Format.Plain] {

    override def convert(from: String): Either[Error, Seq[String]] = {
      val items = from.split(',').map(_.trim).filter(_.nonEmpty).toSeq
      Right(items)
    }
  }
}
