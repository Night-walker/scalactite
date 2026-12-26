package scalactite
package core.request

import io.vertx.ext.web.RoutingContext

trait RequestCodec[R] {
  def decode(ctx: RoutingContext): Either[_ <: RequestError, R]
}


