package semantic;

import java.util.LinkedHashMap;
import java.util.Map;
import scanner.Token;

/**
 * One scope of the program, either the main, or one function.
 * It keeps the variables that can be used inside it, with the token where each one was declared.
 */
public class Scope {

    //name used in the error messages
    private final String name;

    //variable name -> token where it was declared
    private final Map<String, Token> variables = new LinkedHashMap<>();

    /** Creates an empty scope with the name used in the error messages. */
    public Scope(String name) {
        this.name = name;
    }

    /** Name used in the error messages, "main" or "function [a, b]". */
    public String getName() {
        return name;
    }

    /** Adds a variable. Returns false if it was already declared in this scope. */
    public boolean declare(Token id) {

        if (variables.containsKey(id.getLexeme())) {
            return false;
        }

        variables.put(id.getLexeme(), id);
        return true;
    }

    /** True if the variable is declared in this scope. */
    public boolean isDeclared(String variable) {
        return variables.containsKey(variable);
    }

    /** Token where the variable was declared, or null if it is not declared. */
    public Token getDeclaration(String variable) {
        return variables.get(variable);
    }

    public Map<String, Token> getVariables() {
        return variables;
    }
}