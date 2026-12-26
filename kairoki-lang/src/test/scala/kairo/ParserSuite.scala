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

  test("allows semicolon and newline separators between declarations") {
    assertEquals(
      Parser.parse("let x=1; let y=x+2\n y;").map(_.statements.size),
      Right(3)
    )
  }

  test("reports malformed declaration components") {
    assertEquals(Parser.parse("let 123=4"), Left("1:5: expected a variable name"))
    assertEquals(Parser.parse("let x 3"), Left("1:7: expected '='"))
    assertEquals(Parser.parse("let x="), Left("1:7: expected an integer or variable"))
  }

  test("distinguishes an isolated identifier from the reserved word") {
    val result = Parser.parse("let1")
    assert(result.isRight)
    result.foreach(program =>
      assertEquals(program.statements, Vector(
        Statement.Evaluate(Expr.Variable(Token(TokenKind.Identifier, "let1", 1, 1)))
      ))
    )
  }
