/*
 * Copyright (c) 2026 Berlin Brown. All rights reserved.
 * Kairoki language - See License.md.
 */
package kairo

object Parser:
  def parse(source: String): Either[String, Program] =
    Lexer.tokenize(source).flatMap(tokens => new Parser(tokens).program())

private final class Parser(tokens: Vector[Token]):
  import TokenKind.*

  private var offset = 0
  private def current: Token = tokens(offset)

  private def consume(): Token =
    val token = current
    offset += 1
    token

  private def expect(kind: TokenKind, description: String): Either[String, Token] =
    if current.kind == kind then Right(consume())
    else Left(s"${current.location}: expected $description")

  def program(): Either[String, Program] =
    val statements = Vector.newBuilder[Statement]
    while current.kind != End do
      if current.kind == Separator then consume()
      else
        statement() match
          case Left(error) => return Left(error)
          case Right(parsed) => statements += parsed
        if current.kind != Separator && current.kind != End then
          return Left(s"${current.location}: expected a newline or ';' between statements")
    Right(Program(statements.result()))

  private def statement(): Either[String, Statement] =
    if current.kind == Let then
      consume()
      for
        name <- expect(Identifier, "a variable name")
        _ <- expect(Equals, "'='")
        value <- expression()
      yield Statement.Let(name, value)
    else expression().map(Statement.Evaluate.apply)

  private def expression(): Either[String, Expr] =
    val terms = Vector.newBuilder[Expr]
    atom() match
      case Left(error) => return Left(error)
      case Right(term) => terms += term
    while current.kind == Plus do
      consume()
      atom() match
        case Left(error) => return Left(error)
        case Right(term) => terms += term
    Right(terms.result().reduceLeft(Expr.Add.apply))

  private def atom(): Either[String, Expr] =
    current.kind match
      case Integer => Right(Expr.Integer(BigInt(consume().text)))
      case Identifier => Right(Expr.Variable(consume()))
      case _ => Left(s"${current.location}: expected an integer or variable")
