package error;

import java.util.ArrayList;
import java.util.List;

/**
 * Takes the errors of every phase of the compiler and prints them sorted by line.
 * It only receives line, column and text, so it doesn't depend on any package.
 */
public class ErrorHandler {

    private final List<CompilerException> errors = new ArrayList<>();

    //lexical

    /** Lexical error: a character or word that doesn't form any token. */
    public void invalidCharacter(int line, int column, String text) {
        addError(new LexicalException(line, column, "unexpected character " + text));
    }

    //syntax

    /** Syntax error: the parser expected one token and found another. */
    public void expectedToken(int line, int column, String expected, String found) {
        addError(new SyntaxException(line, column, "expected " + expected + " but found " + found));
    }

    /** Syntax error: no production of the non-terminal starts with the token found. */
    public void unexpectedToken(int line, int column, String found, String nt) {
        addError(new SyntaxException(line, column, "unexpected " + found + " while parsing " + nt));
    }

    /** Syntax error: there are tokens after the end of the program. */
    public void extraAfter(int line, int column, String found) {
        addError(new SyntaxException(line, column, "unexpected " + found + " after the end of program"));
    }

    //semantic

    /** Semantic error: a variable is used but not declared in its scope. */
    public void undeclaredVariable(int line, int column, String name, String scope) {
        addError(new SemanticException(line, column, "variable " + name + " is not declared in " + scope));
    }

    /** Semantic error: a variable is declared twice in the same scope. */
    public void duplicateVariable(int line, int column, String name, String scope, int firstLine) {
        addError(new SemanticException(line, column, "variable " + name + " is already declared in " + scope + " (line " + firstLine + ")"));
    }

    /** Semantic error: a function repeats a parameter. */
    public void duplicateParameter(int line, int column, String name, String function) {
        addError(new SemanticException(line, column, "parameter " + name + " is already declared in " + function));
    }

    /** Semantic error: two functions have the same list of parameters. */
    public void duplicateFunction(int line, int column, List<String> parameters) {
        addError(new SemanticException(line, column, "there is already a function with the parameters " + parameters));
    }

    /** Semantic error: a call doesn't match any function. */
    public void unknownFunction(int line, int column, List<String> parameters) {
        addError(new SemanticException(line, column, "there is no function with the parameters " + parameters));
    }


    // common functions

    /** Adds an error to the list. */
    private void addError(CompilerException e) {
        errors.add(e);
    }

    public List<CompilerException> getErrors() {
        return errors;
    }

    /** True if any phase has found an error. */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /** Prints every error, sorted by line and column. */
    public void printErrors() {

        errors.sort(java.util.Comparator.comparingInt(CompilerException::getLine).thenComparingInt(CompilerException::getColumn));

        for (CompilerException e : errors) {
            System.out.println(e.toString());
        }
    }
}
