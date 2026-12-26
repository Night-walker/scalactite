package scalactite
package core.implicits

import scala.concurrent.{Future, Promise}
import scala.util.{Failure, Success}

object FutureImplicits {
  implicit class VoidFutureExt(val future: io.vertx.core.Future[Void]) {

    def asScala: Future[Unit] = {
      val promise = Promise[Unit]

      future.andThen { (value, error) =>
        promise.complete(if (error != null) Failure(error) else Success(()))
      }

      promise.future
    }
  }

  implicit class FutureExt[T](val future: io.vertx.core.Future[T]) {

    def asScala: Future[T] = {
      val promise = Promise[T]

      future.andThen { (value, error) =>
        promise.complete(if (error != null) Failure(error) else Success(value))
      }

      promise.future
    }
  }
}
