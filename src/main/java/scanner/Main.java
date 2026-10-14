package scanner;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Runs the scanner on a Youth Language file and prints the tokens.
 * Usage: java scanner.Main examples/example.yl [--table]
 */
public class Main {
    public static void main(String[] args) throws IOException {
        String file = args.length > 0 ? args[0] : "examples/example.yl";
        String source = Files.readString(Path.of(file));

        if (args.length > 1 && args[1].equals("--table")) {
            new DFA().printTable();
            System.out.println();
        }

        int errors = 0;
        for (Token token : new Scanner(source).scanAll()) {
            System.out.println(token);
            if (token.getType() == TokenType.ERROR) errors++;
        }
        System.out.println(errors == 0 ? "\nNo lexical errors." : "\nLexical errors: " + errors);
    }
}
