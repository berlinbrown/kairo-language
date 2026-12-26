/*
 * Copyright (c) 2026 Berlin Brown. All rights reserved.
 * Kairoki language - See License.md.
 */
package kairo

enum Expr:
  case Integer(value: BigInt)
  case Variable(name: Token)
  case Add(left: Expr, right: Expr)

enum Statement:
  case Let(name: Token, value: Expr)
  case Evaluate(expression: Expr)

final case class Program(statements: Vector[Statement])
