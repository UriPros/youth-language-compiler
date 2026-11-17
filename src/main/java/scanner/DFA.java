package scanner;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The finite automaton that recognises every token of Youth Language.
 *
 * The automaton is stored as a transition table: each state has a row with its transitions
 * (character -> next state) and, if it is a final state, the token type it accepts.
 *
 * It follows the DFA we designed in Miro:
 * - All keywords start at the same state and split at the first character where they differ.
 *   This part is built from the KEYWORDS table, so each keyword is one path of states.
 * - A keyword state that reads one more letter, digit or _ goes to the ID state ("brother" is an ID).
 * - ID, NUM and the comment have their own states with a loop, and "-" / "--" are PARIN / PAROUT.
 *
 * The scanner (Scanner.java) does not use any regex: it only asks this class
 * "from state s, reading character c, where do I go?" and "is state s final?".
 */
public class DFA {

    public static final int DEAD = -1;
    public static final int START = 0;

    /** Keyword lexemes and their tokens (Table 1). Keywords of more than one word are joined with a dash, as in the Miro DFA. */
    private static final Map<String, TokenType> KEYWORDS = new LinkedHashMap<>();

    static {
        KEYWORDS.put("main-character", TokenType.MAIN);
        KEYWORDS.put("side-quest", TokenType.FUNC);
        KEYWORDS.put("ma-fam", TokenType.CALL);
        KEYWORDS.put("ma-gang", TokenType.PARAMS);
        KEYWORDS.put("bro", TokenType.VAR);
        KEYWORDS.put("vibe-check", TokenType.IF);
        KEYWORDS.put("or-nah", TokenType.ELSE);
        KEYWORDS.put("let-him-cook", TokenType.LOOP);
        KEYWORDS.put("go-home", TokenType.RET);
        KEYWORDS.put("cap", TokenType.T);
        KEYWORDS.put("no-cap", TokenType.F);
        KEYWORDS.put("cookin", TokenType.CLAUIN);
        KEYWORDS.put("cooked", TokenType.CLAUOUT);
        KEYWORDS.put("L", TokenType.PLUS);
        KEYWORDS.put("W", TokenType.MINUS);
        KEYWORDS.put("goofy", TokenType.GREATER);
        KEYWORDS.put("goofy-ahh", TokenType.LESS);
        KEYWORDS.put("twin", TokenType.DEQ);
        KEYWORDS.put("fact", TokenType.EQ);
        KEYWORDS.put("fr", TokenType.AND);
        KEYWORDS.put("idk", TokenType.OR);
        KEYWORDS.put("lowkey", TokenType.COMMENT);
    }

    // ---- the transition table: one entry per state ----
    private final List<Map<Character, Integer>> transitions = new ArrayList<>();
    private final List<TokenType> accepts = new ArrayList<>();   // null = not a final state
    private final List<Boolean> wordState = new ArrayList<>();   // only letters/digits/_ read so far
    private final List<String> names = new ArrayList<>();        // text read to get here (for printing)

    private final int idState;
    private final int numState;
    private final int commentState;
    private final int commentStart;  // the state reached after reading "lowkey"

    /** Builds the whole transition table: START, ID, NUM, comment, dashes and one path for each keyword. */
    public DFA() {
        newState("START", null, false);
        idState = newState("ID", null, true);          // ID is accepted through wordState
        numState = newState("NUM", TokenType.NUM, false);
        commentState = newState("COMMENT", TokenType.COMMENT, false);

        int dash1 = newState("-", TokenType.PARIN, false);
        int dash2 = newState("--", TokenType.PAROUT, false);
        transitions.get(START).put('-', dash1);
        transitions.get(dash1).put('-', dash2);

        for (Map.Entry<String, TokenType> kw : KEYWORDS.entrySet()) {
            String lexeme = kw.getKey();
            TokenType type = kw.getValue();
            addKeyword(lexeme, type);
        }
        
        commentStart = follow("lowkey");
    }

    /** Creates a new state and returns its number. */
    private int newState(String name, TokenType accept, boolean isWord) {
        transitions.add(new LinkedHashMap<>());
        accepts.add(accept);
        wordState.add(isWord);
        names.add(name);
        return transitions.size() - 1;
    }

    /** Adds the path of one keyword, reusing the states it shares with keywords already added. */
    private void addKeyword(String lexeme, TokenType type) {
        int state = START;

        for (char c : lexeme.toCharArray()) {
            Integer next = transitions.get(state).get(c);

            if (next == null) {
                
                boolean isWord;
                if (state == START) {
                    isWord = isIdStart(c);
                } else {
                    isWord = wordState.get(state) && isIdChar(c);
                }
                
                String name;
                if (names.get(state).equals("START")) {
                    name = String.valueOf(c);
                } else {
                    name = names.get(state) + c;
                }
                
                next = newState(name, null, isWord);
                transitions.get(state).put(c, next);
            }

            state = next;
        }
        
        accepts.set(state, type);
    }

    /** Returns the state reached from START after reading 'text'. */
    private int follow(String text) {
        int state = START;
        for (char c : text.toCharArray()) {
            state = transitions.get(state).get(c);
        }
        return state;
    }

    /** One step of the automaton: from 'state', reading 'c'. Returns DEAD if there is no transition. */
    public int next(int state, char c) {
        Integer explicit = transitions.get(state).get(c);
        if (explicit != null) {
            return explicit;
        }

        if (state == commentStart) {
            if (isIdChar(c)) {
                return idState;
            }
            if (c == '\n') {
                return DEAD;
            }
            return commentState;
        }

        if (state == commentState) {
            if (c == '\n') {
                return DEAD;
            }
            return commentState;
        }

        if (state == START) {
            if (isIdStart(c)) {
                return idState;
            }
            if (isDigit(c)) {
                return numState;
            }
            return DEAD;
        }

        if (state == numState) {
            if (isDigit(c)) {
                return numState;
            }
            return DEAD;
        }

        if (wordState.get(state) && isIdChar(c)) {
            return idState;
        }

        return DEAD;
    }

    /**
     * Token accepted in 'state', given the character that comes right after it ('\0' at the end).
     * A keyword only counts if it is not glued to more letters: "bro" is VAR, but "brother" is an ID.
     */
    public TokenType acceptAt(int state, char nextChar) {
        TokenType t = accepts.get(state);

        if (t != null && isKeyword(t) && isIdChar(nextChar)) {
            t = null;
        }
        
        if (t == null && wordState.get(state)) {
            t = TokenType.ID;
        }

        return t;
    }

    /** True for the token types that come from a keyword or operator, the ones that can't be glued to more letters. */
    private static boolean isKeyword(TokenType t) {
        return t != TokenType.ID
            && t != TokenType.NUM
            && t != TokenType.COMMENT
            && t != TokenType.PARIN
            && t != TokenType.PAROUT;
    }

    /** A letter or _ can start an ID. */
    static boolean isIdStart(char c) { 
        return Character.isLetter(c) || c == '_';
    }

    /** A letter, a digit or _ can continue an ID. */
    static boolean isIdChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    /** Only 0-9, used for NUM. */
    static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    public int size() {
        return transitions.size();
    }

    /** Prints the transition table (useful for the report and for debugging). */
    public void printTable() {

        for (int s = 0; s < transitions.size(); s++) {

            TokenType acc = accepts.get(s);
            if (acc == null && wordState.get(s)) {
                acc = TokenType.ID;
            }

            String name = "\"" + names.get(s) + "\"";
            String accText;
            if (acc == null) {
                accText = "-";
            } else {
                accText = acc.toString();
            }

            StringBuilder row = new StringBuilder(String.format("%3d %-16s %-8s", s, name, accText));

            
            for (Map.Entry<Character, Integer> e : transitions.get(s).entrySet()) {
                char c = e.getKey();
                String symbol;
                if (c == ' ') {
                    symbol = "space";
                } else {
                    symbol = String.valueOf(c);
                }
                row.append(String.format("  '%s'->%d", symbol, e.getValue()));
            }

            System.out.println(row);
        }

        System.out.println("(any state that has only read letters/digits/_ goes to ID on another letter/digit/_)");
    }
}
