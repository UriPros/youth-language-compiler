package semantic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import parser.NonTerminal;
import parser.ParserNode;
import parser.Terminal;
import scanner.Token;
import scanner.TokenType;

/**
 * Semantic analysis: walks the parse tree and checks that the program makes sense.
 * Ensures every variable that is used is declared in its scope, no variable is declared
 * twice in the same scope, no two functions have the same list of parameters, every call
 * matches an existing function.
 * It works in two passes: first it registers the main and all the functions,
 * then it checks the statements.
 */
public class SemanticAnalyzer {

    private final SymbolTable table = new SymbolTable();
    private final List<String> errors = new ArrayList<>();

    //the scope that belongs to each function node of the tree
    private final Map<ParserNode, Scope> functionScopes = new HashMap<>();

    public void analyze(ParserNode root) {

        //PROGRAM -> MAIN FUNCS
        ParserNode main = root.getChildren().get(0);
        List<ParserNode> functions = getFunctions(root.getChildren().get(1));

        //pass 1: declarations of the main and of every function
        //MAIN -> clauin main DECLS STMTS clauout
        declareVariables(main.getChildren().get(2), table.getMain());

        for (ParserNode function : functions) {
            registerFunction(function);
        }

        //pass 2: check the statements
        checkStatements(main.getChildren().get(3), table.getMain());

        for (ParserNode function : functions) {
            //FUNC -> clauin func PARAMS DECLS STMTS clauout
            checkStatements(function.getChildren().get(4), functionScopes.get(function));
        }
    }

    /** FUNCS -> FUNC FUNCS | ε : goes down the chain and returns every FUNC node. */
    private List<ParserNode> getFunctions(ParserNode funcs) {

        List<ParserNode> functions = new ArrayList<>();

        while (!funcs.getChildren().isEmpty()) {
            functions.add(funcs.getChildren().get(0));
            funcs = funcs.getChildren().get(1);
        }

        return functions;
    }

    /** Returns every identifier found under a node, in order. */
    private List<Token> collectIds(ParserNode node) {

        List<Token> ids = new ArrayList<>();
        collectIds(node, ids);
        return ids;
    }

    private void collectIds(ParserNode node, List<Token> ids) {

        if (node.getSymbol() instanceof Terminal t && t.type() == TokenType.ID) {
            ids.add(node.getToken());
        }

        for (ParserNode child : node.getChildren()) {
            collectIds(child, ids);
        }
    }

    private List<String> getNames(List<Token> ids) {

        List<String> names = new ArrayList<>();

        for (Token id : ids) {
            names.add(id.getLexeme());
        }

        return names;
    }

    // NOIS FALTA AIXÒ
    private void declareVariables(ParserNode decls, Scope scope) {
        //TODO: pass 1, add the variables of a DECLS node to the scope

        for (Token id : collectIds(decls)) {

            if (!scope.declare(id)) {
                Token first = scope.getDeclaration(id.getLexeme());
                //error
            }
        }
    }

    private void registerFunction(ParserNode function) {
        //TODO: pass 1, create the scope of a function and add it to the table

        List<Token> parameters = collectIds(function.getChildren().get(2));
        List<String> names =  getNames(parameters);

        Scope scope = new Scope("function " + names);

        for (Token param : parameters) {
            if (!scope.declare(param)) {
                //error
            }
        }

        declareVariables(function.getChildren().get(3), scope);

        if(!table.addFunction(names, scope)) {
            Token func_name = function.getChildren().get(1).getToken();
            //error
        }

        functionScopes.put(function, scope);
    }

    private void checkStatements(ParserNode node, Scope scope) {
        //TODO: pass 2, check the variables and calls of the statements
    }


    private void error(Token token, String message) {
        errors.add("Line " + token.getLine() + ", column " + token.getColumn() + ": " + message);
    }

    public List<String> getErrors() {
        return errors;
    }

    public SymbolTable getTable() {
        return table;
    }
}