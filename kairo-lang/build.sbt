val scala3Version = "3.10.1"

lazy val root = project
  .in(file("."))
  .settings(
    name := "kairo-lang",
    version := "0.1.0-SNAPSHOT",

    scalaVersion := scala3Version,
    Compile / run / connectInput := true,

    libraryDependencies += "org.scalameta" %% "munit" % "1.3.6" % Test
  )
