package scalactite
package core.request

case class RequestSchema[R](method: String, path: String, codec: RequestCodec[R])

object RequestSchema {

  implicit def schema[R, METHOD <: String with Singleton, PATH <: String with Singleton]
                     (implicit ev: R <:< Request[METHOD, PATH],
                      method: ValueOf[METHOD],
                      path: ValueOf[PATH],
                      codec: RequestCodec[R]
                     ): RequestSchema[R] =
    RequestSchema(method.value, path.value, codec)
}

