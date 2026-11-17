# Youth Language compiler

Front-end compiler for Youth Language, written in Java 17. It reads a `.yl` program and goes
through four phases. Each phase only runs if the previous one found no errors, and the final
output is the program in Three-Address Code (triples).

```
source (.yl) → Scanner → Parser → Semantic analyzer → TAC generator → TAC
                  └──────────┴──────────┴─────→ ErrorHandler
```

## Structure

```
src/main/java/
  Main.java                runs the whole compiler on a file
  error/                   ErrorHandler and the exceptions of each phase (lexical, syntax, semantic)
  scanner/                 DFA (transition table, 118 states), Scanner, Token, TokenType
  parser/                  LL(1) parser: Production (grammar), Grammar (FIRST, FOLLOW and table), ParsingTable, Parser, ParserNode (parse tree)
  semantic/                SemanticAnalyzer, SymbolTable, Scope
  tac/                     TACGenerator and Instruction
examples/
  example.yl               program that uses every token of the language
  example1.yl ... example8.yl   complete programs (loops, functions, recursion, ...)
  fibonacci_recursive.yl   recursive fibonacci
javadoc/                   generated documentation.
```

Dependencies only go downwards: `error` depends on nothing, `scanner` on `error`,
`parser` on `scanner` and `error`, `semantic` on `parser`, `scanner` and `error`,
and `tac` on `parser` and `scanner`.

## How to run

In IntelliJ, open the folder as a Maven project (`pom.xml`) and run `Main`.
By default it compiles `examples/fibonacci_recursive.yl`; another file can be passed as a program argument,
for example `examples/example3.yl`.

## Output

If there are no errors, it prints the TAC, for example:

```
(0) DECL a, variable
(1) MOV a, 2
...
(24) HALT
(25) FUNC quest1
(26) FORMALREF a, 0
...
(32) ENDFUNC quest1
```

The layout follows the TAC conventions of the course: declarations and main, `HALT`, and then
every function. Functions have no name in Youth Language, so they are named quest1, quest2... in order
of appearance. Parameters are passed by reference (`PARAMREF` and `FORMALREF`).

If there are errors, it prints all the errors of the phase where it stopped, sorted by line:

```
Semantic error: Line 3, Column 8: variable a is already declared in main (line 2)
```

## Language rules worth knowing

- Longest match in the scanner: `goofy-a` gives GREATER, then `-a`. A keyword glued to more letters is an ID (`brother`).
- `-` opens and `--` closes. `L` and `W` are letters, so `a L b` needs the spaces.
- Operators have no precedence: expressions are evaluated from left to right, so dashes are needed to group (`i goofy-ahh - n L 1 --`).
- Functions are identified by their ordered list of parameters, so a call uses the same names as the parameters.
- `go-home` ends the program when it is used in the main, and returns when it is used in a function.