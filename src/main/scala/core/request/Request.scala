package scalactite
package core.request

trait Request[METHOD <: String with Singleton, PATH <: String with Singleton]

trait Get[PATH <: String with Singleton] extends Request["GET", PATH]
trait Post[PATH <: String with Singleton] extends Request["POST", PATH]
trait Put[PATH <: String with Singleton] extends Request["PUT", PATH]
trait Patch[PATH <: String with Singleton] extends Request["PATCH", PATH]
trait Head[PATH <: String with Singleton] extends Request["HEAD", PATH]
trait Delete[PATH <: String with Singleton] extends Request["DELETE", PATH]
trait Options[PATH <: String with Singleton] extends Request["OPTIONS", PATH]
