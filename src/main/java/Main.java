import error.ErrorHandler;
import parser.Parser;
import parser.ParserNode;
import scanner.Scanner;
import scanner.Token;
import semantic.SemanticAnalyzer;
import tac.TACGenerator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Runs the whole compiler (scanner, parser, semantic analysis and TAC) on a Youth Language file.
 * Usage: java Main examples/example.yl
 */
public class Main {

    /** Reads the file and runs every phase of the compiler. It stops at the first phase that finds errors. */
    public static void main(String[] args) throws IOException {

        //Put whatever file you want as an example
        String file = "examples/fibonacci_recursive.yl";

        if (args.length > 0) {
            file = args[0];
        }

        if (!Files.exists(Path.of(file))) {
            System.out.println("File not found: " + file);
            return;
        }

        String source = Files.readString(Path.of(file));

        try {
            ErrorHandler errorHandler = new ErrorHandler();


            //Scanner
            Scanner scanner = new Scanner(source, errorHandler);
            List<Token> tokens = scanner.scanAll();
            if (!errorHandler.hasErrors()) {
                System.out.println("\nNo lexical errors.\n");
            }
            else {
                errorHandler.printErrors();
                return;
            }

            //Parser
            Parser parser = new Parser(errorHandler);
            ParserNode tree = parser.parsing(tokens);
            if (!errorHandler.hasErrors()) {
                System.out.println("No syntactic errors.\n");
            }
            else{
                errorHandler.printErrors();
                return;
            }

            //Semantic analyzer
            SemanticAnalyzer semantic = new SemanticAnalyzer(errorHandler);
            semantic.analyze(tree);
            if (!errorHandler.hasErrors()) {
                System.out.println("No semantic errors.\n");
            }
            else{
                errorHandler.printErrors();
                return;
            }

            // uncomment the next line to print the parse tree
            //tree.print(0);

            System.out.println("\nTAC:");
            TACGenerator tac = new TACGenerator();
            tac.generateTAC(tree);
            tac.printTAC();
        }
        catch (RuntimeException e) {
            // it is a bug inside the compiler, not an error in the .yl file
            System.out.println("Internal compiler error: " + e);
        }

    }
}
