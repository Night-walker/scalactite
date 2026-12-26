package scalactite
package core.server

import core.request.{RequestSchema, Result}

import scala.concurrent.{ExecutionContext, Future}

trait RequestDecorator {
  def apply[REQ](handler: REQ => Future[Result])
                (implicit schema: RequestSchema[REQ], ec: ExecutionContext): REQ => Future[Result]
}

