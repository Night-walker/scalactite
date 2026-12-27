package scalactite
package core.server

import core.request._

import io.vertx.core.http.HttpMethod
import io.vertx.ext.web.{Route, Router}

import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Success, Try}

class RouteMapper(server: Server, pathPrefix: String = "")(implicit ec: ExecutionContext) {
  protected val router: Router = server.router(pathPrefix)

  def map[REQ](handler: REQ => Future[Result])(implicit schema: RequestSchema[REQ]): RouteMapper = {
    routeFor(schema).handler { ctx =>
      schema.codec.decode(ctx) match {
        case Right(req) =>
          val result = Future.fromTry(Try(handler(req))).flatten

          result.map(_.materialize(ctx.response())) recover {
            case error: RequestError => error.materialize(ctx.response())
            case error: Throwable => ctx.fail(error)
          }

        case Left(error) => error.materialize(ctx.response())
      }
    }

    this
  }

  def mapSync[REQ](handler: REQ => Result)(implicit schema: RequestSchema[REQ]): RouteMapper =
    map[REQ](req => Future { handler(req) })

  def healthCheck(path: String, isHealthy: () => Future[Boolean]): RouteMapper = {
    router.get(path).handler { ctx =>
      isHealthy() andThen {
        case Success(true) => ctx.response().setStatusCode(204).end()
        case _ => ctx.fail(503)
      }
    }

    this
  }

  def withDecorator(decorator: RequestDecorator): RouteMapper = {
    val delegate = this

    new RouteMapper(server, pathPrefix) {
      override def map[REQ](handler: REQ => Future[Result])(implicit schema: RequestSchema[REQ]): RouteMapper =
        delegate.map(decorator.apply(handler))
    }
  }

  def withExecutionContext(ec: ExecutionContext): RouteMapper = {
    val delegate = this

    new RouteMapper(server, pathPrefix)(ec) {
      override def map[REQ](handler: REQ => Future[Result])(implicit schema: RequestSchema[REQ]): RouteMapper =
        delegate.map(handler)
    }
  }

  protected def routeFor[REQ](schema: RequestSchema[REQ]): Route =
    router.route(HttpMethod.valueOf(schema.method), schema.path)
}
