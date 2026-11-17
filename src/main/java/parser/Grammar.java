package parser;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import scanner.TokenType;

/**
 * Builds the LL(1) parsing table from the rules in Production,
 * calculating FIRST and FOLLOW automatically instead of by hand.
 */
public class Grammar {

    //FIRST set of each non-terminal
    private final Map<NonTerminal, Set<TokenType>> first = new HashMap<>();

    //FOLLOW set of each non-terminal
    private final Map<NonTerminal, Set<TokenType>> follow = new HashMap<>();

    //non-terminals that can be ε
    private final Set<NonTerminal> nullable = new HashSet<>();

    //the parsing table
    private final Map<NonTerminal, Map<TokenType, Production>> table = new HashMap<>();

    //cells with more than one production
    private final List<String> conflicts = new ArrayList<>();

    /** Calculates FIRST, FOLLOW and the parsing table when the grammar is created. */
    public Grammar() {

        //every set starts empty
        for (NonTerminal nt : NonTerminal.values()) {
            first.put(nt, new HashSet<>());
            follow.put(nt, new HashSet<>());
            table.put(nt, new HashMap<>());
        }

        calculateFirst();
        calculateFollow();
        createTable();
    }

    /**
     * Calculates FIRST of a list of symbols and adds it to 'result'. Returns true if all the symbols can be ε.
     */
    private boolean firstOf(List<Symbol> symbols, Set<TokenType> result) {

        for (Symbol s : symbols) {

            //terminal case: the list starts with this token, so we stop here
            if (s instanceof Terminal t) {
                result.add(t.type());
                return false;
            }

            //non-terminal case: add its FIRST
            else if (s instanceof NonTerminal nt) {
                result.addAll(first.get(nt));

                //if it can't be ε, the symbols after it don't matter
                if (!nullable.contains(nt)) {
                    return false;
                }
            }
        }

        //we went through every symbol and all of them can be ε
        return true;
    }

    /**
     * Calculates FIRST of every non-terminal.
     * We go over all the productions again and again until a whole pass changes nothing.
     */
    private void calculateFirst() {

        boolean changed = true;

        while (changed) {

            changed = false;

            for (Production p : Production.values()) {

                NonTerminal left = p.getLeft();

                //FIRST of the right side of the production
                Set<TokenType> rightFirst = new HashSet<>();
                boolean canBeEmpty = firstOf(p.getRight(), rightFirst);

                //everything the right side can start with, the left side can start with too
                if (first.get(left).addAll(rightFirst)) {
                    changed = true;
                }

                //if the right side can be ε, the left side can be ε too
                if (canBeEmpty && !nullable.contains(left)) {
                    nullable.add(left);
                    changed = true;
                }
            }
        }
    }

    /**
     * Calculates FOLLOW of every non-terminal.
     * Same idea as FIRST: we repeat until a whole pass changes nothing.
     */
    private void calculateFollow() {

        //the axiom is always followed by the end of the input
        follow.get(NonTerminal.PROGRAM).add(TokenType.EOF);

        boolean changed = true;

        while (changed) {

            changed = false;

            for (Production p : Production.values()) {

                List<Symbol> right = p.getRight();

                //look at every non-terminal on the right side of the production
                for (int i = 0; i < right.size(); i++) {

                    if (right.get(i) instanceof NonTerminal nt) {

                        //the symbols that come after nt in this production
                        List<Symbol> after = right.subList(i + 1, right.size());

                        Set<TokenType> afterFirst = new HashSet<>();
                        boolean afterCanBeEmpty = firstOf(after, afterFirst);

                        //rule 1: whatever 'after' can start with, can follow nt
                        if (follow.get(nt).addAll(afterFirst)) {
                            changed = true;
                        }

                        //rule 2: if 'after' can be ε (or nt is the last symbol),
                        //whatever follows the left side can also follow nt
                        if (afterCanBeEmpty) {
                            if (follow.get(nt).addAll(follow.get(p.getLeft()))) {
                                changed = true;
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Fills the parsing table.
     */
    private void createTable() {

        for (Production p : Production.values()) {

            NonTerminal left = p.getLeft();

            //the columns where this production goes
            Set<TokenType> columns = new HashSet<>();
            boolean canBeEmpty = firstOf(p.getRight(), columns);

            if (canBeEmpty) {
                columns.addAll(follow.get(left));
            }

            //put the production in each of those cells
            for (TokenType token : columns) {

                Production previous = table.get(left).get(token);

                //the cell already had a production: the grammar is not LL(1)
                if (previous != null) {
                    conflicts.add("(" + left + ", " + token + "): " + previous + " and " + p);
                }

                table.get(left).put(token, p);
            }
        }
    }

    public Map<NonTerminal, Map<TokenType, Production>> getTable() {
        return table;
    }

    /** Returns the cells with more than one production, empty if the grammar is LL(1). */
    public List<String> getConflicts() {
        return conflicts;
    }

    public Set<TokenType> getFollow(NonTerminal nt) {
        return follow.get(nt);
    }

    /** True if the table has no conflicts. */
    public boolean isLL1() {
        return conflicts.isEmpty();
    }

}