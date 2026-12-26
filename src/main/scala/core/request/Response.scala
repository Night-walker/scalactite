package scalactite
package core.request

import scala.annotation.StaticAnnotation

trait Response

case class status(code: Int) extends StaticAnnotation

@status(200)
trait OkResponse extends Response {
  def respondOk(): Result = OkResult
}

@status(200)
trait PlainTextResponse extends Response {
  def respondOk(body: String): Result = PlainTextResult(200, body)
}

@status(200)
trait EncodableResponse[R] extends Response {
  def respondWith(result: R)(implicit codec: ResponseCodec[R]): Result = EncodableResult(result)
}

trait ErrorResponse extends Response

@status(404)
trait NotFoundResponse extends ErrorResponse {
  def respondNotFound(): Result = new BaseResult(404)
  def respondNotFound(message: String): Result = PlainTextResult(404, message)
}

trait CustomResponse extends ErrorResponse {
  def respondWith(status: Int): Result = new BaseResult(status)
  def respondWith(status: Int, body: Array[Byte]): Result = BytesResult(status, body)
}
