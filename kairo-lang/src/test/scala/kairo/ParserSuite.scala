package kairo

class ParserSuite extends munit.FunSuite:
  test("parses declarations and left-associative addition") {
    val name = Token(TokenKind.Identifier, "x", 1, 5)
    val reference = Token(TokenKind.Identifier, "x", 3, 1)
    val expected = Program(Vector(
      Statement.Let(name, Expr.Integer(3)),
      Statement.Evaluate(Expr.Add(Expr.Add(Expr.Variable(reference), Expr.Integer(2)), Expr.Integer(1)))
    ))
    assertEquals(Parser.parse("let x=3\n\nx+2+1;"), Right(expected))
  }

  test("requires a separator between statements") {
    assertEquals(Parser.parse("let x=3 4"), Left("1:9: expected a newline or ';' between statements"))
  }

  test("requires a term after addition") {
    assertEquals(Parser.parse("3 +"), Left("1:4: expected an integer or variable"))
  }
