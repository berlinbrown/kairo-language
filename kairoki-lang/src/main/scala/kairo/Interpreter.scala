/*
 * Copyright (c) 2026 Berlin Brown. All rights reserved.
 * Kairoki language - See License.md.
 */
package kairo

object Interpreter:
  def run(source: String): Either[String, Vector[BigInt]] =
    new Session().run(source)

  def evaluate(program: Program): Either[String, Vector[BigInt]] =
    evaluateFrom(program, Map.empty).map(_._2)

  final class Session:
    private var variables = Map.empty[String, BigInt]

    def run(source: String): Either[String, Vector[BigInt]] =
      Parser.parse(source).flatMap(program => evaluateFrom(program, variables)).map {
        case (updated, results) =>
          variables = updated
          results
      }

  private def evaluateFrom(
      program: Program,
      initialVariables: Map[String, BigInt]
  ): Either[String, (Map[String, BigInt], Vector[BigInt])] =
    val results = Vector.newBuilder[BigInt]
    var variables = initialVariables
    val statements = program.statements.iterator

    while statements.hasNext do
      statements.next() match
        case Statement.Let(name, value) =>
          if variables.contains(name.text) then
            return Left(s"${name.location}: variable '${name.text}' is already defined")
          expression(value, variables) match
            case Left(error) => return Left(error)
            case Right(result) => variables = variables.updated(name.text, result)
        case Statement.Evaluate(value) =>
          expression(value, variables) match
            case Left(error) => return Left(error)
            case Right(result) => results += result

    Right((variables, results.result()))

  private def expression(expr: Expr, variables: Map[String, BigInt]): Either[String, BigInt] =
    // Addition has no side effects, so its terms can be summed in source order.
    var pending = List(expr)
    var sum = BigInt(0)
    while pending.nonEmpty do
      val term = pending.head
      pending = pending.tail
      term match
        case Expr.Integer(value) => sum += value
        case Expr.Variable(name) =>
          variables.get(name.text) match
            case Some(value) => sum += value
            case None => return Left(s"${name.location}: undefined variable '${name.text}'")
        case Expr.Add(left, right) => pending = left :: right :: pending
    Right(sum)
