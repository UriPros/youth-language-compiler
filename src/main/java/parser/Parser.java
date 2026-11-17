package parser;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.ArrayList;
import scanner.Token;
import scanner.TokenType;
import error.ErrorHandler;

/** LL(1) table-driven parser. It builds the parse tree from the tokens using a stack and the parsing table, and recovers from errors in panic mode. */
public class Parser {

    private final ParsingTable table = new ParsingTable();
    private final ErrorHandler errorHandler;

    // true after an error, so only the first error is reported until a token matches again
    private boolean recover = false;

    /** Creates a parser that reports its errors to the given ErrorHandler. */
    public Parser(ErrorHandler errorHandler) {
        this.errorHandler = errorHandler;
    }

    /** Parses the list of tokens and returns the root of the parse tree, or null if there were syntax errors. */
    public ParserNode parsing(List<Token> tokens) {

        // stack of the parser, with terminals and non-terminals
        Deque<ParserNode> stack = new ArrayDeque<>();

        ParserNode root = new ParserNode(NonTerminal.PROGRAM);

        stack.push(new ParserNode(new Terminal(TokenType.EOF)));
        stack.push(root);

        int position = 0;

        while (!stack.isEmpty()) {

            ParserNode top = stack.pop();
            Token current = tokens.get(position);

            //terminal case
            if (top.getSymbol() instanceof Terminal t) {

                if (t.type() == current.getType()) {
                    top.setToken(current);
                    position++;
                    recover = false;
                }

                else if (t.type() == TokenType.EOF) {
                    if (!recover) {
                        errorHandler.extraAfter(current.getLine(), current.getColumn(), describe(current));
                    }
                    recover = true;
                }

                else {
                    if (!recover) {
                        errorHandler.expectedToken(current.getLine(), current.getColumn(), t.type().toString(), describe(current));
                    }
                    recover = true;
                }
            }
            //non-terminal case
            else if (top.getSymbol() instanceof NonTerminal nt) {

                Production p = table.getFirst(nt, current.getType());

                if  (p == null) {

                    if (!recover) {
                        errorHandler.unexpectedToken(current.getLine(), current.getColumn(), describe(current), nt.toString());
                    }
                    recover = true;

                    // skip tokens until one that can start nt or can follow it
                    while (current.getType() != TokenType.EOF
                            && table.getFirst(nt, current.getType()) == null
                            && !table.getFollow(nt).contains(current.getType())) {

                        position++;
                        current = tokens.get(position);
                    }

                    p = table.getFirst(nt, current.getType());
                }

                if (p != null) {

                    List<Symbol> rightSide = p.getRight();

                    ParserNode[] children = new ParserNode[rightSide.size()];

                    for (int  i = 0; i < rightSide.size(); i++) {
                        children[i] = new ParserNode(rightSide.get(i));
                        top.addChild(children[i]);
                    }

                    for (int i = children.length - 1; i >= 0; i--) {
                        stack.push(children[i]);
                    }
                }
            }
        }

        if (errorHandler.hasErrors()) {
            return null;
        }

        return root;
    }

    /** Text shown in the error messages, the lexeme, or "end of file" for EOF. */
    private String describe(Token token) {
        if (token.getType() == TokenType.EOF) {
            return "end of file";
        }
        return token.getLexeme();
    }

}
