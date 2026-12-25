# Kairo syntax

```kairo
let x= 3

3 + x;
```

A program contains statements separated by newlines or semicolons. Blank lines and trailing semicolons are allowed. Spaces and tabs are optional between tokens where the tokens can still be distinguished.

A declaration has the form `let name = expression`. It evaluates the expression and binds the result for the rest of the program. Each name can be declared once. Names are case-sensitive and start with an ASCII letter or underscore. Subsequent characters can also be digits. The word `let` is reserved.

An expression is a decimal integer or a variable name, optionally followed by more terms joined by `+`. Integers have arbitrary precision. A variable must be declared before it is used. The CLI prints each standalone expression result on its own line after successful evaluation.
