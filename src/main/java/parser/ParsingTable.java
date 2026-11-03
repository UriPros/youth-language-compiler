package parser;

import java.util.Map;
import java.util.Set;

import scanner.TokenType;

public class ParsingTable {

    private final Map<NonTerminal, Map<TokenType, Production>> table;
    private final Grammar grammar = new Grammar();

    public ParsingTable() {

        if (!grammar.isLL1()) {
            throw new IllegalStateException("The grammar is not LL(1): " + grammar.getConflicts());
        }

        table = grammar.getTable();
    }

    public Production getFirst(NonTerminal nt, TokenType token) {

        Map<TokenType, Production> row = table.get(nt);

        if (row == null) {
            return null;
        }

        else  {
            return row.get(token);
        }
    }

    public Set<TokenType> getFollow(NonTerminal nt) {
        return grammar.getFollow(nt);
    }
}