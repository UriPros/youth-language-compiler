import parser.Parser;
import parser.ParserNode;
import scanner.Scanner;
import scanner.Token;
import scanner.TokenType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Runs the scanner and parser on a Youth Language file.
 * Usage: java Main examples/example.yl [--table]
 */
public class Main {
    public static void main(String[] args) throws IOException {
        String file = "C:\\Users\\avila\\Downloads\\PL Project\\llpr-2627-ai-g3\\youth-scanner\\examples/test.yl";

        if (args.length > 0) {
            file = args[0];
        }

        String source = Files.readString(Path.of(file));

        List<Token> tokens = new Scanner(source).scanAll();

        int errors = 0;
        for (Token token : tokens) {
            if (token.getType() == TokenType.ERROR) {
                System.out.println("Lexical error: line " + token.getLine()
                        + ", column " + token.getColumn()
                        + ": unexpected character '" + token.getLexeme() + "'");
                errors++;
            }
        }

        if (errors > 0) {
            return;
        }

        System.out.println("\nNo lexical errors.\n");

        Parser parser = new Parser();
        ParserNode tree = parser.parsing(tokens);

        if (parser.getErrors().isEmpty()) {
            System.out.println("No syntax errors.\n");
            tree.print(0);
        }

        else {
            for (String error : parser.getErrors()) {
                System.out.println("Syntax error: " + error);
            }
        }
    }
}
