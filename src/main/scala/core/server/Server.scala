package scalactite
package core.server

import core.implicits.FutureImplicits._

import io.vertx.core.Vertx
import io.vertx.core.http.{HttpServer, HttpServerConfig}
import io.vertx.core.net.ServerSSLOptions
import io.vertx.ext.web.Router

import java.util.concurrent.TimeUnit
import scala.collection.mutable
import scala.concurrent.duration.Duration
import scala.concurrent.{ExecutionContext, Future}

class Server(vertx: Vertx,
             config: HttpServerConfig = new HttpServerConfig,
             sslOptions: Option[ServerSSLOptions] = None) {
  protected val server: HttpServer = createServer()
  private val rootRouter = Router.router(vertx)
  private val subRouters = mutable.Map.empty[String, Router]
  private var isStarted = false

  val executionContext: ExecutionContext = new ExecutionContext {
    private val ctx = vertx.getOrCreateContext()

    override def execute(runnable: Runnable): Unit = ctx.runOnContext(_ => runnable.run())
    override def reportFailure(cause: Throwable): Unit = ctx.runOnContext(_ => throw cause)
  }

  def mapper(pathPrefix: String = "")(implicit ec: ExecutionContext): RouteMapper =
    new RouteMapper(this, pathPrefix)

  def start(): Future[Unit] = {
    if (isStarted) {
      throw new RuntimeException("The server was already started")
    }

    isStarted = true

    subRouters.foreach { case (prefix, router) =>
      router.route(prefix).subRouter(router)
    }

    server
      .requestHandler(rootRouter)
      .listen()
      .mapEmpty()
      .asScala
  }

  def stop(timeout: Duration): Future[Unit] = {
    if (!isStarted) {
      throw new RuntimeException("The server was not started")
    }

    server
      .shutdown(timeout.toMillis, TimeUnit.MILLISECONDS)
      .asScala
  }

  protected def createServer(): HttpServer = {
    val builder = vertx.httpServerBuilder().`with`(config)
    sslOptions.map(builder.`with`).getOrElse(builder).build()
  }

  private[scalactite] def router(pathPrefix: String = ""): Router = {
    normalizePathPrefix(pathPrefix) match {
      case "/*" => rootRouter
      case _ => subRouters.getOrElseUpdate(pathPrefix, Router.router(vertx))
    }
  }

  private def normalizePathPrefix(prefix: String) =
    prefix.stripSuffix("*").stripSuffix("/") + "/*"
}
