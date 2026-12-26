package kairo

class InterpreterSuite extends munit.FunSuite:
  test("interactive submissions retain bindings and recover from errors") {
    val session = new Interpreter.Session
    assertEquals(session.run("let x=3"), Right(Vector.empty[BigInt]))
    assertEquals(session.run("let y=5; missing"), Left("1:10: undefined variable 'missing'"))
    assertEquals(session.run("y"), Left("1:1: undefined variable 'y'"))
    assertEquals(session.run("3 + x;"), Right(Vector(BigInt(6))))
  }

  test("evaluates the example") {
    assertEquals(Interpreter.run("let x= 3\n\n3 + x;"), Right(Vector(BigInt(6))))
  }

  test("supports expression initializers and large integers") {
    val large = BigInt("999999999999999999999")
    assertEquals(
      Interpreter.run(s"let x = $large; let y = x + 2; x; y"),
      Right(Vector(large, large + 2))
    )
  }

  test("reports undefined variables and duplicate declarations") {
    assertEquals(Interpreter.run("x; let x=3"), Left("1:1: undefined variable 'x'"))
    assertEquals(Interpreter.run("let x=3\nlet x=4"), Left("2:5: variable 'x' is already defined"))
  }

  test("empty programs and declarations produce no output") {
    assertEquals(Interpreter.run("\n;"), Right(Vector.empty[BigInt]))
    assertEquals(Interpreter.run("let x=3"), Right(Vector.empty[BigInt]))
  }

  test("does not leak bindings from a submission that fails") {
    val session = new Interpreter.Session
    assertEquals(session.run("let x=3"), Right(Vector.empty[BigInt]))
    assertEquals(session.run("let y=x+2; missing"), Left("1:12: undefined variable 'missing'"))
    assertEquals(session.run("y"), Left("1:1: undefined variable 'y'"))
    assertEquals(session.run("x"), Right(Vector(BigInt(3))))
  }

  test("variable names are case-sensitive and underscores are identifiers") {
    assertEquals(Interpreter.run("let x=1\nlet X=2\nlet _ok=x+X\n_ok;"),
      Right(Vector(BigInt(3))))
  }

  test("evaluates declarations before later statements in source order") {
    assertEquals(
      Interpreter.run("let x=1\nlet y=x+2\nx+y; y+x"),
      Right(Vector(BigInt(4), BigInt(4)))
    )
  }

  test("reports a declaration before evaluating later statements") {
    assertEquals(
      Interpreter.run("let x=1; let x=2; x"),
      Left("1:14: variable 'x' is already defined")
    )
  }
