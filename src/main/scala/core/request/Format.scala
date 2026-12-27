package scalactite
package core.request

abstract class Format

object Format {
  final class Plain extends Format
  final class Base64 extends Format
}

