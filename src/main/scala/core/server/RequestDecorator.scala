package scalactite
package core.server

import core.request.{RequestSchema, Result}

import scala.concurrent.{ExecutionContext, Future}

trait RequestDecorator {

  def apply[REQ](context: RouteContext, handler: REQ => Future[Result])
                (implicit schema: RequestSchema[REQ]): REQ => Future[Result]

  def compose(other: RequestDecorator): RequestDecorator = {
    val self = this

    new RequestDecorator {
      override def apply[REQ](context: RouteContext, handler: REQ => Future[Result])
                             (implicit schema: RequestSchema[REQ]): REQ => Future[Result] =
        other.apply(context, self.apply(context, handler))
    }
  }
}

case class RouteContext(pathPrefix: String, ec: ExecutionContext)

object RequestDecorator {

  object Identity extends RequestDecorator {
    override def apply[REQ](context: RouteContext, handler: REQ => Future[Result])
                           (implicit schema: RequestSchema[REQ]): REQ => Future[Result] =
      handler
  }
}

