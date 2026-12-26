package scalactite
package core.request

import io.vertx.core.http.HttpServerResponse

trait ResponseCodec[R] {
  def encode(value: R, response: HttpServerResponse): Unit
}
