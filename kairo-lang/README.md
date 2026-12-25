# Kairo

Kairo is a small interpreted language implemented in Scala 3. It currently supports integer variables and addition.

Start the interactive interpreter from the project root with `sbt run`.

```text
kairo> let x= 3
kairo> 3 + x;
6
kairo> :quit
```

Bindings persist for the session. Each line is evaluated when you press Enter, and an error leaves earlier bindings available. Type `:quit` or press Ctrl-D to exit.

To run a source file, pass its path.

```sh
sbt "run examples/decide.kairo"
```

The program prints `6`. Run the test suites with `sbt test`.

See the [syntax reference](docs/syntax.md) for the supported syntax and evaluation rules.
