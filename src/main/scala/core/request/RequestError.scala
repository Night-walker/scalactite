package scalactite
package core.request

import io.vertx.core.http.HttpServerResponse

trait RequestError {
  def materialize(resp: HttpServerResponse): Unit
}

class BadRequestError(message: String) extends RuntimeException(message) with RequestError {

  override def materialize(resp: HttpServerResponse): Unit =
    resp
      .setStatusCode(400)
      .putHeader("Content-Type", "text/plain; charset=utf-8")
      .end(message)
}
