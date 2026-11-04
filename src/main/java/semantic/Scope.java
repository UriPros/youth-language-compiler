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

    //variable name
    private final Map<String, Token> variables = new LinkedHashMap<>();

    public Scope(String name) {
        this.name = name;
    }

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

    public boolean isDeclared(String variable) {
        return variables.containsKey(variable);
    }

    public Token getDeclaration(String variable) {
        return variables.get(variable);
    }

    public Map<String, Token> getVariables() {
        return variables;
    }
}