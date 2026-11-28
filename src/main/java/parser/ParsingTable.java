package parser;

import java.util.Map;
import java.util.Set;

import scanner.TokenType;

/** The LL(1) parsing table built by Grammar. It checks that the grammar has no conflicts. */
public class ParsingTable {

    private final Map<NonTerminal, Map<TokenType, Production>> table;
    private final Grammar grammar = new Grammar();

    /** Gets the table from Grammar, and stops the program if the grammar is not LL(1). */
    public ParsingTable() {

        if (!grammar.isLL1()) {
            throw new IllegalStateException("The grammar is not LL(1): " + grammar.getConflicts());
        }

        table = grammar.getTable();

        for (Production p : Production.values()) {
            if (!table.get(p.getLeft()).containsValue(p)) {
                throw new IllegalStateException("Production " + p + " is not in the parsing table, check FIRST and FOLLOW");
            }
        }

    }

    /** Returns the production in the cell (nt, token), or null if the cell is empty. */
    public Production getFirst(NonTerminal nt, TokenType token) {

        Map<TokenType, Production> row = table.get(nt);

        if (row == null) {
            return null;
        }

        else  {
            return row.get(token);
        }
    }

    /** FOLLOW set of a non-terminal, used by the parser to recover from errors. */
    public Set<TokenType> getFollow(NonTerminal nt) {
        return grammar.getFollow(nt);
    }
}