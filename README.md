# Youth Language compiler: scanner

Lexical analyser of Youth Language, built as a direct simulation of the DFA designed in Miro (no regex library).

## Structure

```
src/main/java/scanner/
  TokenType.java   all token types (Table 1 of the report) + ERROR and EOF
  Token.java       type, lexeme, line and column of one token
  DFA.java         the automaton as a transition table (118 states)
  Scanner.java     reads the source character by character and runs the DFA
  Main.java        runs the scanner on a file and prints the tokens
src/test/java/scanner/
  ScannerTest.java JUnit 5 unit tests
examples/
  example.yl       example program that uses every token
```

## How to run

In IntelliJ: open the folder as a Maven project (pom.xml), then run `Main` with the program arguments
`examples/example.yl` (add `--table` to also print the DFA transition table).
Run the tests with right click on `ScannerTest` > Run.

## Rules the scanner follows

- **Longest match:** it reads while the DFA has a transition and returns the last final state it went through.
  The extra characters are read again (`goofy-a` gives GREATER, then `-a`).
- **Keyword priority:** `bro` is VAR, not ID. A keyword glued to more letters is an ID (`brother`).
- `-` is PARIN and `--` is PAROUT. Spaces, tabs and new lines separate tokens. `lowkey ...` comments are skipped.
- A character that doesn't start any token gives an ERROR token, and the scanner keeps going.
- `L` and `W` are letters, so `a L b` needs the spaces (`aLb` is one ID).
