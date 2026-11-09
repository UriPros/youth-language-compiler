import error.ErrorHandler;
import parser.Parser;
import parser.ParserNode;
import scanner.Scanner;
import scanner.Token;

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

        ErrorHandler errorHandler = new ErrorHandler();

        List<Token> tokens = new Scanner(source, errorHandler).scanAll();

        System.out.println("\nNo lexical errors.\n");

        Parser parser = new Parser(errorHandler);
        ParserNode tree = parser.parsing(tokens);

        if (errorHandler.hasErrors()) {
            errorHandler.printErrors();
        }

        else {
            System.out.println("No errors.\n");
            tree.print(0);
        }
    }
}
