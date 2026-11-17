package parser;

import java.util.ArrayList;
import java.util.List;
import scanner.Token;

/**
 * A node of the parse tree.
 * A non-terminal node has one child for each symbol of the production that was applied.
 * A terminal node is a leaf and keeps the token it matched.
 */
public class ParserNode {

    //the terminal or non-terminal of this node
    private final Symbol symbol;

    //the children (empty for terminals, and for non-terminals that became ε)
    private final List<ParserNode> children = new ArrayList<>();

    //only for terminals, it gets the token it matched
    private Token token;

    /** Creates a node for a terminal or a non-terminal, without children. */
    public ParserNode(Symbol symbol) {
        this.symbol = symbol;
    }

    public Symbol getSymbol() {
        return symbol;
    }

    public List<ParserNode> getChildren() {
        return children;
    }

    /** Token matched by a terminal node, or null for a non-terminal. */
    public Token getToken() {
        return token;
    }

    public void addChild(ParserNode child) {
        children.add(child);
    }

    public void setToken(Token token) {
        this.token = token;
    }

    /** Prints the tree, one node per line, with more indentation the deeper it is. */
    public void print(int depth) {

        String text;

        //terminal: show the token type and the lexeme, e.g. ID "x"
        if (symbol instanceof Terminal t) {
            text = t.type() + " \"" + token.getLexeme() + "\"";
        }

        //non-terminal without children: it became ε
        else if (children.isEmpty()) {
            text = symbol + " -> ε";
        }

        //non-terminal with children
        else {
            text = symbol.toString();
        }

        System.out.println("  ".repeat(depth) + text);

        for (ParserNode child : children) {
            child.print(depth + 1);
        }
    }
}