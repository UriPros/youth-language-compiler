package parser;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.ArrayList;
import scanner.Token;
import scanner.TokenType;

public class Parser {

    private final ParsingTable table = new ParsingTable();

    private final List<String> errors = new ArrayList<>();
    private int matchesSinceError = 3;

    public ParserNode parsing(List<Token> tokens) {

        //parsers stack with terminals and non-terminals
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
                    matchesSinceError++;
                }

                else if (t.type() == TokenType.EOF) {
                    errorLine(current, "unexpected " + current.getLexeme() + " after end of program");
                }

                else {
                    errorLine(current, "expected " + t.type() + " but found " + current.getLexeme());
                }
            }
            //non-terminal case
            else if (top.getSymbol() instanceof NonTerminal nt) {

                Production p = table.getFirst(nt, current.getType());

                if  (p == null) {
                    errorLine(current, "unexpected " + current.getLexeme() + " while parsing " + nt);

                    while (current.getType() != TokenType.EOF
                            && table.getFirst(nt, current.getType()) == null
                            && current.getType() != TokenType.CLAUIN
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

        if (!errors.isEmpty()) {
            return null;
        }

        return root;
    }

    public List<String>  getErrors() {
        return errors;
    }

    private void errorLine(Token token, String message) {
        if (matchesSinceError >= 3) {
            errors.add("Line " + token.getLine() + ", column " + token.getColumn() + ": " + message);
        }
        matchesSinceError = 0;
    }
}
