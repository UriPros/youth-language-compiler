package error;

import java.util.ArrayList;
import java.util.List;
import scanner.TokenType;
import scanner.Token;

public class ErrorHandler {

    private final List<CompilerException> errors = new ArrayList<>();

    //lexical
    public void invalidCharacter(Token token) {
        addError(new LexicalException(token.getLine(), token.getColumn(), "unexpected character " + token.getLexeme()));
    }

    //syntax
    public void expectedToken(Token found, TokenType expected) {
        addError(new SyntaxException(found.getLine(), found.getColumn(), "expected " + expected + " but found " + describeType(found)));
    }

    public void unexpectedToken(Token found, String nt) {
        addError(new SyntaxException(found.getLine(), found.getColumn(), "unexpected " + describeType(found) + " while parsing " + nt));
    }

    public void extraAfter(Token found) {
        addError(new SyntaxException(found.getLine(), found.getColumn(), "unexpected " + describeType(found) + " after the end of program"));
    }

    //semantic
    public void undeclaredVariable(Token id, String scope) {
        addError(new SemanticException(id.getLine(), id.getColumn(),
                "variable " + id.getLexeme() + " is not declared in " + scope));
    }

    public void duplicateVariable(Token id, String scope) {
        addError(new SemanticException(id.getLine(), id.getColumn(),
                "variable " + id.getLexeme() + " is already defined in " + scope));
    }

    public void duplicateParameter(Token id, String function) {
        addError(new SemanticException(id.getLine(), id.getColumn(),
                "parameter " + id.getLexeme() + " is already defined in " + function));
    }

    public void duplicateFunction(Token func, List<String> parameters) {
        addError(new SemanticException(func.getLine(), func.getColumn(),
                "a function with parameters " + parameters + " already exists"));
    }

    public void unknownFunction(Token call, List<String> parameters) {
        addError(new SemanticException(call.getLine(), call.getColumn(),
                "no function with parameters " + parameters + " exists"));
    }

    public void returnMain(Token ret) {
        addError(new SemanticException(ret.getLine(), ret.getColumn(),
                "go-home can only be used in side quests"));
    }

    private void addError(CompilerException e) {
        errors.add(e);
    }

    public List<CompilerException> getErrors() {
        return errors;
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    private String describeType(Token token) {
        if (token.getType() == TokenType.EOF) {
            return "end of file";
        }

        else {
            return token.getLexeme();
        }
    }

    public void printErrors() {
        for (CompilerException e : errors) {
            System.out.println(e.toString());
        }
    }
}
