package scalactite
package core.server

import core.request._

import io.vertx.core.http.HttpMethod
import io.vertx.ext.web.Router

import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

class RouteMapper(server: Server, pathPrefix: String = "")(implicit ec: ExecutionContext) {
  protected val router: Router = server.router(pathPrefix)

  def map[REQ](handler: REQ => Future[Result])(implicit schema: RequestSchema[REQ]): RouteMapper = {
    router
      .route(HttpMethod.valueOf(schema.method), schema.path)
      .handler { ctx =>
        try {
          schema.codec.decode(ctx) match {
            case Right(req) => handler(req) andThen {
              case Success(result) => result.materialize(ctx.response())
              case Failure(error: RequestError) => error.materialize(ctx.response())
              case Failure(error) => ctx.fail(error)
            }

            case Left(error) => error.materialize(ctx.response())
          }
        } catch {
          case error: RequestError => error.materialize(ctx.response())
          case error: Throwable => ctx.fail(error)
        }
      }

    this
  }

  def mapSync[REQ](handler: REQ => Result)(implicit schema: RequestSchema[REQ]): RouteMapper =
    map[REQ](req => Future { handler(req) })

  def withHealthcheck(path: String, isHealthy: () => Future[Boolean]): RouteMapper = {
    router.get(path).handler { ctx =>
      isHealthy() andThen {
        case Success(true) => ctx.response().setStatusCode(204).end()
        case _ => ctx.fail(503)
      }
    }

    this
  }

  def withExecutionContext(ec: ExecutionContext) = new RouteMapper(server, pathPrefix)(ec)

  def withDecorator(decorator: RequestDecorator): RouteMapper = {
    val delegate = this

    new RouteMapper(server, pathPrefix) {
      override def map[REQ](handler: REQ => Future[Result])(implicit schema: RequestSchema[REQ]): RouteMapper =
        delegate.map(decorator.apply(handler))
    }
  }
}
