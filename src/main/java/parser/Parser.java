package parser;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import scanner.Token;
import scanner.TokenType;

public class Parser {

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

            //non-terminal case

        }

    }
}
