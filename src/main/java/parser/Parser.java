package parser;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import scanner.Token;
import scanner.TokenType;

public class Parser {

    public static class SyntaxError extends RuntimeException {
        public SyntaxError(String message) {
            super(message);
        }
    }

    private final ParsingTable table = new ParsingTable();

    public void parsing(List<Token> tokens) {

        //parsers stack with terminals and non-terminals
        Deque<Symbol> stack = new ArrayDeque<>();

        stack.push(new Terminal(TokenType.EOF));
        stack.push(NonTerminal.PROGRAM);

        int position = 0;

        while (!stack.isEmpty()) {

            Symbol top = stack.pop();
            Token current = tokens.get(position);

            //terminal case
            if (top instanceof Terminal t) {

                if (t.type() == current.getType()) {
                    position++;
                }

                else {
                    throw new SyntaxError("Syntax Error: Line " + current.getLine() + " column " + current.getColumn() +
                            ", expected terminal " + t.type() + "but found " + current.getType());
                }
            }
            //non-terminal case
            else if (top instanceof NonTerminal nt) {

                Production p = table.getFirst(nt, current.getType());

                if  (p == null) {
                    throw new SyntaxError("Syntax Error: Line " + current.getLine() + " column " + current.getColumn()
                            + ", unexpected " + current.getType());
                }

                List<Symbol> rightSide = p.getRight();

                for (int i = rightSide.size() - 1; i >= 0; i--) {
                    stack.push(rightSide.get(i));
                }
            }
        }
    }
}
