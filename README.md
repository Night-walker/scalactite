# Scalactite

A high-level, high-performance web framework for Scala.

Conceptual example:

```scala
// endpoint definition via case classes and cake pattern
case class GetItem(@path id: String)
  extends Get["/item/:id"] with JsonBodyResponse[Item] with NotFoundResponse

case class CreateItem(@jsonBody item: Item)
  extends Post["/item"] with OkResponse with ConflictResponse


class ItemController(mapper: RouteMapper, service ItemService) {
  // compile-time derivation of request/response conversion to/from low-level representation
  mapper
    .mapSync(getItem)
    .map(createItem)

  // request resolution tide to its formal definition
  def getItem(request: GetItem): Result = {
    service.findItem(request.id) match {
      case Some(item) => request.respondWith(item)
      case None => request.respondNotFound(s"No item with id ${request.id} found")
    }
  }

  // asynchronous execution model
  def createItem(request: CreateItem): Future[Result] = {
    service.createItem(request.item) andThen {
      case Success(_) => request.respondOk()
      case Failure(error) => request.respondConflict(s"Failed to create item: ${error.message}")
    }
  }
}
```

Current state: early prototype, work in progress.

### Design goals
- high-level, safe and extensible API (while being reasonably straightforward)
- high-performance backend (Vert.x), compile-time code generation (Magnolia, jsoniter)
- built-in OpenAPI spec generator, request metrics and other quality of life features
