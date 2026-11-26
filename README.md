# Youth Language compiler
### Group 3 - Alex Vilamitjana, Oriol Pros & Sara Gibert

Compiler for Youth Language, the language we made for the Programming Languages project. It is written in Java.

It reads a `.yl` file and goes through the scanner, the parser, the semantic analyzer and the TAC generator.
If everything is correct, it prints the TAC of the program. If there is an error, it prints it and stops.

## Requirements

- IntelliJ IDEA
- Java 17 or newer

## Opening the project

1. In IntelliJ, go to File > Open.
2. Select the `youth-scanner` folder (the one with `pom.xml` inside), not the folder above it.
3. If it asks, click Trust Project and wait until it finishes loading.
4. In File > Project Structure > Project, check that the SDK is Java 17 or newer.

## Running it

1. Open `src/main/java/Main.java`.
2. Click the green play button next to `public class Main` and run it.
3. The result is shown in the Run window at the bottom.

By default it runs `examples/fibonacci_recursive.yl`.

## Expected output

For the default file it should print:

```
No lexical errors.

No syntactic errors.

No semantic errors.


TAC:
(0) DECL n, int
(1) DECL res, int
(2) MOV n, 10
(3) MOV res, 0
(4) PARAMREF n
(5) PARAMREF res
(6) CALL quest1, 2
(7) HALT
(8) FUNC quest1
(9) FORMALREF n, 0
(10) FORMALREF res, 1
(11) DECL saved, int
(12) DECL first, int
(13) LT n, 2
(14) JMPF (13), (17)
(15) MOV res, n
(16) RET
(17) MOV saved, n
(18) SUB saved, 1
(19) MOV n, (18)
(20) PARAMREF n
(21) PARAMREF res
(22) CALL quest1, 2
(23) MOV first, res
(24) SUB saved, 2
(25) MOV n, (24)
(26) PARAMREF n
(27) PARAMREF res
(28) CALL quest1, 2
(29) ADD first, res
(30) MOV res, (29)
(31) MOV n, saved
(32) RET
(33) ENDFUNC quest1
```

## Changing the example

In `Main.java` there is this line:

```java
String file = "examples/fibonacci_recursive.yl";
```

Change the name of the file to the one you want, for example `examples/example3.yl`, and run `Main` again.

To test a new program, create a new `.yl` file inside the `examples` folder and put its name in that line.

## Examples

| File | What it does |
|---|---|
| `fibonacci_recursive.yl` | Recursive Fibonacci (default) |
| `example.yl` | Uses every token of the language |
| `example1.yl` | Sum from 1 to n with a loop |
| `example2.yl` | Multiplication with additions inside a function |
| `example3.yl` | Fibonacci with a loop |
| `example4.yl` | Integer division, quotient and remainder |
| `example5.yl` | If and else inside other ifs |
| `example6.yl` | Two functions, one calls the other |
| `example7.yl` | Recursive countdown |
| `example8.yl` | Search that ends the program with `go-home` |

## Errors

If the `.yl` file has errors, the compiler shows all the errors of the phase where it stopped, with the line and
column, and does not print the TAC. For example:

```
Semantic error: Line 3, Column 8: variable a is already declared in main (line 2)
Semantic error: Line 4, Column 3: variable b is not declared in main
```

This means the `.yl` program is wrong, not the compiler.

## Common problems

- `File not found`: the project was opened from the wrong folder (open `youth-scanner`), or the name of the
  file in `Main.java` is wrong.
- The code appears in red or there is no play button: wait until IntelliJ finishes loading, and check that the
  SDK is Java 17 or newer.

## Reading the TAC

- Each line is `(n) OPERATION arg1, arg2`, as in the TAC cheatsheet of the class.
- First go the declarations and the main, then `HALT`, and then the functions.
- Functions in Youth Language have no name, so we call them `quest1`, `quest2`... in the order they appear.
- Parameters are passed by reference (`PARAMREF` and `FORMALREF`).

## Language summary

| Youth Language | Meaning |
|---|---|
| `cookin` ... `cooked` | start and end of a block |
| `main-character` | main |
| `side-quest` | function |
| `ma-gang` | parameters of a function |
| `ma-fam` | call to a function |
| `bro` | declare a variable |
| `fact` | assignment |
| `vibe-check` / `or-nah` | if / else |
| `let-him-cook` | loop |
| `go-home` | return (in the main it ends the program) |
| `cap` / `no-cap` | true / false |
| `L` / `W` | plus / minus |
| `goofy` / `goofy-ahh` / `twin` | greater / less / equal |
| `fr` / `idk` | and / or |
| `-` and `--` | open and close parenthesis |
| `lowkey` | comment |


A small program looks like this:

```
lowkey adds 1 to x three times
cookin main-character
  bro -x--
  bro -i--
  x fact 0
  i fact 0
  - let-him-cook - i goofy-ahh 3 --
      x fact x L 1
      i fact i L 1
  --
cooked
```

Some things to remember:

- Variables are declared at the start, before the rest of the code.
- There is no precedence, operations go from left to right. Use `-` and `--` to group them.
- `L` and `W` need spaces around them (`a L b`, not `aLb`).
- A call uses the same names as the parameters of the function.

## Folders

```
youth-scanner/
  examples/     example programs
  src/main/java/
    Main.java
    error/      errors of each phase
    scanner/    DFA and scanner
    parser/     grammar, parsing table and parser
    semantic/   semantic analyzer and symbol table
    tac/        TAC generator
```