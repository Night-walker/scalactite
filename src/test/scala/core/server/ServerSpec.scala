package scalactite
package core.server

import core.implicits.FutureImplicits._
import core.request._
import core.server.ItemController._

import com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec
import com.github.plokhotnyuk.jsoniter_scala.macros.JsonCodecMaker
import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import io.vertx.core.http.HttpServerConfig
import io.vertx.ext.web.client.{HttpResponse, WebClient}
import org.specs2.mutable.Specification
import org.specs2.specification.{AfterAll, BeforeEach}

import scala.concurrent.duration.DurationInt
import scala.concurrent.{Await, Future}

class ServerSpec extends Specification with BeforeEach with AfterAll {
  sequential
  private val config = new HttpServerConfig().setPort(3030)
  private lazy val vertx = Vertx.vertx()
  private lazy val client = WebClient.create(vertx)
  private lazy val server = createServer()

  private def createServer(): Server = {
    val srv = new Server(vertx, config)
    val mapper = srv.mapper()(srv.executionContext)

    new ItemController(mapper)
    mapper.healthCheck("/health", () => Future.successful(true))
    Await.result(srv.start(), 3.seconds)
    srv
  }

  override protected def before: Unit = server

  override def afterAll: Unit = {
    client.close()
    Await.result(server.stop(3.seconds), 3.seconds)
    Await.result(vertx.close().asScala, 1.second)
  }

  "GET /item/:id" should {
    "return item when found" in {
      val response = get("/item/12")

      response.statusCode() shouldEqual 200
      response.getHeader("Content-Type") shouldEqual "application/json"
      response.bodyAsString() shouldEqual """{"id":"12","name":"item"}"""
    }

    "return 404 when item not found" in {
      val response = get("/item/abc")

      response.statusCode() shouldEqual 404
      response.bodyAsString() shouldEqual "No item with id abc found"
    }
  }

  "GET /healthcheck" should {
    "return 204" in {
      val response = get("/health")
      response.statusCode() shouldEqual 204
    }
  }

  private def get(path: String): HttpResponse[Buffer] = {
    val response = client
      .get(config.getTcpPort, "localhost", path)
      .send()
      .asScala

    Await.result(response, 1.second)
  }
}


case class GetItem(id: String)
  extends Get["/item/:id"] with JsonResponse with NotFoundResponse

class ItemController(mapper: RouteMapper) {
  mapper.mapSync(getItem)

  def getItem(request: GetItem): Result = {
    if (request.id.matches("[0-9]+")) {
      request.respond(Item(request.id, "item"))
    } else {
      request.respondNotFound(s"No item with id ${request.id} found")
    }
  }
}

object ItemController {
  case class Item(id: String, name: String)

  implicit val itemCodec: JsonValueCodec[Item] = JsonCodecMaker.make

  implicit val rq: RequestCodec[GetItem] = ctx =>
    Option(ctx.pathParam("id"))
      .map(GetItem)
      .toRight(new BadRequestError("item id is missing"))
}
