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


        //Scanner
        Scanner scanner = new Scanner(source, errorHandler);
        List<Token> tokens = scanner.scanAll();
        if (!errorHandler.hasErrors()) {
            System.out.println("\nNo lexical errors.\n");
        }
        else{
            errorHandler.printErrors();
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


        //tree.print(0);

        System.out.println("\nTAC:");
        TACGenerator tac = new TACGenerator();
        tac.generateTAC(tree);
        tac.printTAC();

    }
}
