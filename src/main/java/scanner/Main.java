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

        String file = "examples/example.yl";
        if (args.length > 0) {
            file = args[0];
        }        
        String source = Files.readString(Path.of(file));

        if (args.length > 1 && args[1].equals("--table")) {
            new DFA().printTable();
            System.out.println();
        }
        
        Scanner scanner = new Scanner(source);
        int errors = 0;

        for (Token token : scanner.scanAll()) {
            System.out.println(token);
            if (token.getType() == TokenType.ERROR) {
                errors++;
            }
        }

        System.out.println();
        if (errors == 0) {
            System.out.println("No lexical errors.");
        } 
        else {
            System.out.println("Lexical errors: " + errors);
        }
    }
}
