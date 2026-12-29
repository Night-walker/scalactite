package scalactite
package core.request

import com.github.plokhotnyuk.jsoniter_scala.core.{JsonValueCodec, writeToString}

import scala.annotation.StaticAnnotation

trait Response

case class status(code: Int) extends StaticAnnotation
case class contentType(value: String) extends StaticAnnotation

@status(200)
trait OkResponse extends Response {
  def respondOk(): Result = OkResult
}

@status(200)
@contentType("text/plain; charset=utf-8")
trait PlainTextResponse extends Response {
  def respond(body: String): Result = PlainTextResult(200, body)
}

@status(200)
@contentType("application/json")
trait JsonResponse extends Response {

  def respond[T](body: T)(implicit codec: JsonValueCodec[T]): Result =
    JsonResult(200, writeToString(body))
}

@status(200)
trait EncodableResponse[R] extends Response {
  def respond(result: R)(implicit codec: ResponseCodec[R]): Result = EncodableResult(result)
}

trait ErrorResponse extends Response

@status(404)
trait NotFoundResponse extends ErrorResponse {
  def respondNotFound(): Result = new BaseResult(404)
  def respondNotFound(message: String): Result = PlainTextResult(404, message)
}

@status(409)
trait ConflictResponse extends ErrorResponse {
  def respondConflict(): Result = new BaseResult(409)
  def respondConflict(message: String): Result = PlainTextResult(409, message)
}

trait CustomResponse extends ErrorResponse {
  def respond(status: Int): Result = new BaseResult(status)
  def respond(status: Int, body: Array[Byte]): Result = BytesResult(status, body)
}
