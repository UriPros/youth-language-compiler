package semantic;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The symbol table of the program.
 * It has the scope of the main and the scope of every function.
 * Functions have no name, so each one is identified by its list of parameters.
 */
public class SymbolTable {

    private final Scope main = new Scope("main");

    //list of parameters -> scope of that function
    private final Map<List<String>, Scope> functions = new LinkedHashMap<>();

    public Scope getMain() {
        return main;
    }

    /** Adds a function. Returns false if there is already one with the same parameters. */
    public boolean addFunction(List<String> parameters, Scope scope) {

        if (functions.containsKey(parameters)) {
            return false;
        }

        functions.put(parameters, scope);
        return true;
    }

    /** Returns the function with these parameters, or null if there is none. */
    public Scope getFunction(List<String> parameters) {
        return functions.get(parameters);
    }

    /** Prints the whole table (useful for checking and for the report). */
    public void print() {

        System.out.println("main: " + main.getVariables().keySet());

        for (Map.Entry<List<String>, Scope> function : functions.entrySet()) {
            System.out.println("function " + function.getKey() + ": " + function.getValue().getVariables().keySet());
        }
    }
}