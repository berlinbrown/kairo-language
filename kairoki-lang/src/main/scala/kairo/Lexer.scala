/*
 * Copyright (c) 2026 Berlin Brown. All rights reserved.
 * Kairoki language - See License.md.
 */
package kairo

object Lexer:
  def tokenize(source: String): Either[String, Vector[Token]] =
    import TokenKind.*

    val input = source.replace("\r\n", "\n").replace('\r', '\n')
    val tokens = Vector.newBuilder[Token]
    var offset = 0
    var line = 1
    var column = 1

    def advance(): Unit =
      if input(offset) == '\n' then
        line += 1
        column = 1
      else column += 1
      offset += 1

    while offset < input.length do
      val start = offset
      val startLine = line
      val startColumn = column
      val char = input(offset)

      def emit(kind: TokenKind): Unit =
        tokens += Token(kind, input.substring(start, offset), startLine, startColumn)

      char match
        case ' ' | '\t' => advance()
        case '\n' | ';' =>
          advance()
          emit(Separator)
        case '=' =>
          advance()
          emit(Equals)
        case '+' =>
          advance()
          emit(Plus)
        case digit if isDigit(digit) =>
          advance()
          while offset < input.length && isDigit(input(offset)) do advance()
          emit(Integer)
        case letter if isIdentifierStart(letter) =>
          advance()
          while offset < input.length &&
              (isIdentifierStart(input(offset)) || isDigit(input(offset))) do advance()
          emit(if input.substring(start, offset) == "let" then Let else Identifier)
        case other =>
          return Left(s"$line:$column: unexpected character '$other'")

    tokens += Token(End, "", line, column)
    Right(tokens.result())

  private def isDigit(char: Char): Boolean = char >= '0' && char <= '9'

  private def isIdentifierStart(char: Char): Boolean =
    char == '_' || (char >= 'a' && char <= 'z') || (char >= 'A' && char <= 'Z')
