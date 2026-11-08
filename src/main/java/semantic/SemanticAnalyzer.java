package semantic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import error.SemanticException;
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
    private final List<SemanticException> errors = new ArrayList<>();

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

    /** Pass 1: adds the variables of a DECLS node to the scope. */
    private void declareVariables(ParserNode decls, Scope scope) {

        for (Token id : collectIds(decls)) {

            if (!scope.declare(id)) {
                Token first = scope.getDeclaration(id.getLexeme());
                error(id, "variable " + id.getLexeme() + " is already declared in " + scope.getName()
                        + " (line " + first.getLine() + ")");
            }
        }
    }

    /** Pass 1: creates the scope of a function (parameters + its own variables) and adds it to the table. */
    private void registerFunction(ParserNode function) {

        //FUNC -> clauin func PARAMS DECLS STMTS clauout
        List<Token> parameters = collectIds(function.getChildren().get(2));
        List<String> names = getNames(parameters);

        Scope scope = new Scope("function " + names);

        for (Token param : parameters) {
            if (!scope.declare(param)) {
                error(param, "parameter " + param.getLexeme() + " is repeated in " + scope.getName());
            }
        }

        declareVariables(function.getChildren().get(3), scope);

        if (!table.addFunction(names, scope)) {
            Token funcName = function.getChildren().get(1).getToken();
            error(funcName, "there is already a function with the parameters " + names);
        }

        functionScopes.put(function, scope);
    }

    /** Pass 2: goes through the statements and checks every variable used and every call. */
    private void checkStatements(ParserNode node, Scope scope) {

        //a call: check its arguments and that the function exists
        if (node.getSymbol() == NonTerminal.CALL) {
            checkCall(node, scope);
            return;
        }

        //an identifier: it must be declared in this scope
        if (node.getSymbol() instanceof Terminal t && t.type() == TokenType.ID) {
            checkDeclared(node.getToken(), scope);
        }

        for (ParserNode child : node.getChildren()) {
            checkStatements(child, scope);
        }
    }

    /** CALL -> call parin IDS parout */
    private void checkCall(ParserNode call, Scope scope) {

        Token callToken = call.getChildren().get(0).getToken();
        List<Token> arguments = collectIds(call);

        for (Token argument : arguments) {
            checkDeclared(argument, scope);
        }

        List<String> names = getNames(arguments);

        if (table.getFunction(names) == null) {
            error(callToken, "there is no function with the parameters " + names);
        }
    }

    private void checkDeclared(Token id, Scope scope) {

        if (!scope.isDeclared(id.getLexeme())) {
            error(id, "variable " + id.getLexeme() + " is not declared in " + scope.getName());
        }
    }

    private void error(Token token, String message) {
        errors.add(new SemanticException(token.getLine(), token.getColumn(), message));
    }

    public List<SemanticException> getErrors() {
        return errors;
    }

    public SymbolTable getTable() {
        return table;
    }
}