/*
 * Copyright (c) 2026 Berlin Brown. All rights reserved.
 * Kairoki language - See License.md.
 */
package kairo

import java.io.IOException
import java.nio.file.{Files, InvalidPathException, Path}
import scala.io.StdIn

object Main:
  def main(args: Array[String]): Unit =
    args.toList match
      case Nil => interactive()
      case List(filename) =>
        val result =
          try Interpreter.run(Files.readString(Path.of(filename)))
          catch
            case error: IOException => Left(error.getMessage)
            case error: InvalidPathException => Left(error.getMessage)

        result match
          case Right(values) => values.foreach(println)
          case Left(error) => fail(error)
      case _ => fail("Usage: kairo [source-file]")

  private def interactive(): Unit =
    val session = new Interpreter.Session
    println("Kairo. Type :quit to exit.")
    var line = StdIn.readLine("kairo> ")
    while line != null && line.trim != ":quit" do
      session.run(line) match
        case Right(values) => values.foreach(println)
        case Left(error) => Console.err.println(error)
      line = StdIn.readLine("kairo> ")
    if line == null then println()

  private def fail(error: String): Nothing =
    Console.err.println(error)
    sys.exit(1)
