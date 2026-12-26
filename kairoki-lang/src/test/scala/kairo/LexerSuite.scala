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

  test("normalizes carriage returns and preserves token positions") {
    val result = Lexer.tokenize("  let x\r\n\tx_1=42\r")
    assert(result.isRight)
    val tokens = result.toOption.get
    assertEquals(tokens.map(_.location),
      Vector("1:3", "1:7", "1:8", "2:2", "2:5", "2:6", "2:8", "3:1"))
  }

  test("recognizes reserved and identifier-like words without ambiguity") {
    assertEquals(
      Lexer.tokenize("let let1 _name Name").map(_.map(_.text)),
      Right(Vector("let", "let1", "_name", "Name", ""))
    )
  }

  test("keeps integer and identifier text separate") {
    assertEquals(
      Lexer.tokenize("123abc").map(_.map(_.kind)),
      Right(Vector(TokenKind.Integer, TokenKind.Identifier, TokenKind.End))
    )
  }
