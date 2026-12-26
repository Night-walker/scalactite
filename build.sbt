ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "2.13.18"

lazy val root = (project in file("."))
  .settings(
    name := "scalactite",
    idePackagePrefix := Some("scalactite")
  )

val vertxVersion = "5.2.5"

libraryDependencies ++= Seq(
  "io.vertx" % "vertx-web" % vertxVersion,
  "io.vertx" % "vertx-web-client" % vertxVersion % "test",
  "org.specs2" %% "specs2-core" % "4.23.0" % "test"
)
