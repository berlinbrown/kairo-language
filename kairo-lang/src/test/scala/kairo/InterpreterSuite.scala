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
