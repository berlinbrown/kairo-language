package kairo

enum TokenKind:
  case Let, Identifier, Integer, Equals, Plus, Separator, End

final case class Token(kind: TokenKind, text: String, line: Int, column: Int):
  def location: String = s"$line:$column"
