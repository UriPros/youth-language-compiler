import error.ErrorHandler;
import parser.Parser;
import parser.ParserNode;
import scanner.Scanner;
import scanner.Token;
import error.SemanticException;
import semantic.SemanticAnalyzer;
import tac.TACGenerator;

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

        String file = "examples/example.yl";

        if (args.length > 0) {
            file = args[0];
        }

        String source = Files.readString(Path.of(file));

        ErrorHandler errorHandler = new ErrorHandler();

        List<Token> tokens = new Scanner(source, errorHandler).scanAll();

        if (!errorHandler.hasErrors()) {
            System.out.println("\nNo lexical errors.\n");
        }

        Parser parser = new Parser(errorHandler);
        ParserNode tree = parser.parsing(tokens);

        if (errorHandler.hasErrors()) {
            errorHandler.printErrors();
            return;
        }


        SemanticAnalyzer semantic = new SemanticAnalyzer();
        semantic.analyze(tree);

        if (!semantic.getErrors().isEmpty()) {
            for (SemanticException error : semantic.getErrors()) {
                System.out.println(error);
            }
            return;
        }

        System.out.println("No errors.\n");

        tree.print(0);

        System.out.println("\nTAC:\n");
        TACGenerator tac = new TACGenerator();
        tac.generate(tree);
        tac.printTAC();

    }
}
