package scalactite
package core.request

import io.vertx.core.buffer.Buffer
import io.vertx.core.http.HttpServerResponse

import scala.collection.mutable
import scala.jdk.CollectionConverters._

sealed trait Result {
  def status: Int
  def headers: Map[String, Seq[String]] = Map.empty
  def withHeader(name: String, value: String): Result
  def withHeader(name: String, values: Seq[String]): Result

  private[scalactite] def materialize(response: HttpServerResponse): Unit
}

class BaseResult private[scalactite](override val status: Int,
                                     private val headerMap: mutable.Map[String, Seq[String]] = mutable.Map.empty)
  extends Result {

  override def headers: Map[String, Seq[String]] = headerMap.toMap

  override final def withHeader(name: String, value: String): Result = {
    headerMap.update(name, Seq(value))
    this
  }

  override final def withHeader(name: String, values: Seq[String]): Result = {
    headerMap.update(name, values)
    this
  }

  protected final def baseResponse(response: HttpServerResponse): HttpServerResponse = {
    response.setStatusCode(status)
    headers.foreach { case (name, values) => response.putHeader(name, values.asJava) }
    response
  }

  override private[scalactite] def materialize(response: HttpServerResponse): Unit =
    baseResponse(response).end()
}

private[scalactite] object OkResult extends BaseResult(200)

case class PlainTextResult private[scalactite](override val status: Int, body: String)
  extends BaseResult(status, mutable.Map("Content-Type" -> Seq("text/plain; charset=utf-8"))) {

  override private[scalactite] def materialize(response: HttpServerResponse): Unit = {
    baseResponse(response).end(body)
  }
}

case class JsonResult private[scalactite](override val status: Int, body: String)
  extends BaseResult(status, mutable.Map("Content-Type" -> Seq("application/json"))) {

  override private[scalactite] def materialize(response: HttpServerResponse): Unit = {
    baseResponse(response).end(body)
  }
}

case class BytesResult private[scalactite](override val status: Int, body: Array[Byte])
  extends BaseResult(status) {

  override private[scalactite] def materialize(response: HttpServerResponse): Unit = {
    baseResponse(response).end(Buffer.buffer(body))
  }
}

case class EncodableResult[R] private[scalactite](result: R)(implicit codec: ResponseCodec[R])
  extends BaseResult(200) {

  override private[scalactite] def materialize(response: HttpServerResponse): Unit = {
    codec.encode(result, baseResponse(response))
  }
}
