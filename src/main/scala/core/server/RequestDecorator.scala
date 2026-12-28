package scalactite
package core.server

import core.request.{RequestSchema, Result}

import scala.concurrent.{ExecutionContext, Future}

trait RequestDecorator {

  def apply[REQ](pathPrefix: String, handler: REQ => Future[Result])
                (implicit schema: RequestSchema[REQ], ec: ExecutionContext): REQ => Future[Result]

  def compose(other: RequestDecorator): RequestDecorator = {
    val self = this

    new RequestDecorator {
      override def apply[REQ](pathPrefix: String, handler: REQ => Future[Result])
                             (implicit schema: RequestSchema[REQ], ec: ExecutionContext): REQ => Future[Result] =
        other.apply(pathPrefix, self.apply(pathPrefix, handler))
    }
  }
}

object RequestDecorator {

  object Identity extends RequestDecorator {
    override def apply[REQ](pathPrefix: String, handler: REQ => Future[Result])
                           (implicit schema: RequestSchema[REQ], ec: ExecutionContext): REQ => Future[Result] =
      handler
  }
}

