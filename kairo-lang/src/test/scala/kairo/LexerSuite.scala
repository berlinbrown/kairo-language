package kairo

class LexerSuite extends munit.FunSuite:
  test("recognizes keywords, identifiers, integers, and separators") {
    import TokenKind.*
    assertEquals(
      Lexer.tokenize("let letter_2=3\r\n3+letter_2;").map(_.map(_.kind)),
      Right(Vector(Let, Identifier, Equals, Integer, Separator, Integer, Plus,
        Identifier, Separator, End))
    )
  }

  test("reports the line and column of an unexpected character") {
    assertEquals(Lexer.tokenize("1\n @"), Left("2:2: unexpected character '@'"))
  }
