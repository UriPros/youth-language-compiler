package scanner;

import java.util.ArrayList;
import java.util.List;
import error.ErrorHandler;

/**
 * Lexical analyser of Youth Language.
 *
 * It reads the source code character by character and simulates the DFA to find each token.
 * Two rules decide where a token ends:
 *  - Longest match: it keeps reading while the DFA has a transition and remembers the last
 *    final state it went through. When the DFA gets stuck, it returns the token of that last
 *    final state and gives back the extra characters (for example "goofy-a" -> GREATER, and
 *    "-a" is read again).
 *  - Keyword priority: a keyword like "bro" also matches the ID pattern, but the DFA marks
 *    that state as VAR, so the keyword wins.
 * Spaces, tabs and new lines separate tokens. Comments ("lowkey ...") are skipped.
 */
public class Scanner {

    private final String source;
    private final ErrorHandler errorHandler;
    private final DFA dfa = new DFA();

    private int pos = 0;
    private int line = 1;
    private int column = 1;

    /** Creates a scanner for a source text that reports its errors to the given ErrorHandler. */
    public Scanner(String source, ErrorHandler errorHandler) {
        this.source = source;
        this.errorHandler = errorHandler;
    }

    /** Scans the whole input and returns all the valid tokens, ends with EOF and ERROR tokens are sent to the ErrorHandler. */
    public List<Token> scanAll() {
        List<Token> tokens = new ArrayList<>();
        Token token;

        do {
            token = nextToken();

            if (token.getType() == TokenType.ERROR) {
                errorHandler.invalidCharacter(token.getLine(), token.getColumn(), token.getLexeme());
            }
            else {
                tokens.add(token);
            }
        } while (token.getType() != TokenType.EOF);

        return tokens;
    }

    /** Returns the next token of the input. */
    private Token nextToken() {

        while (true) {
            skipWhitespace();

            if (pos >= source.length()) {
                return new Token(TokenType.EOF, "", line, column);
            }

            int startLine = line;
            int startColumn = column;

            int state = DFA.START;
            int i = pos;
            TokenType lastAccept = null;
            int lastAcceptEnd = -1;

            // run the DFA as far as it can go
            while (i < source.length()) {

                char c = source.charAt(i);
                state = dfa.next(state, c);
                if (state == DFA.DEAD) { 
                    break;
                }
                i++;
                
                char nextChar;
                if (i < source.length()) {
                    nextChar = source.charAt(i);
                } else {
                    nextChar = '\0';
                }

                TokenType accepted = dfa.acceptAt(state, nextChar);
                if (accepted != null) {
                    lastAccept = accepted;
                    lastAcceptEnd = i;
                }
            }

            if (lastAccept == null) {
                // no token starts with this character the whole word is one ERROR ("@abc")
                int end = pos + 1;
                while (end < source.length() && !Character.isWhitespace(source.charAt(end)) && source.charAt(end) != '-') {
                    end++;
                }

                String bad = source.substring(pos, end);
                moveTo(end);

                return new Token(TokenType.ERROR, bad, startLine, startColumn);
            }

            if (lastAccept != TokenType.PARIN && lastAccept != TokenType.PAROUT && lastAccept != TokenType.COMMENT) {
                Token bad = badInput(lastAcceptEnd, startLine, startColumn);
                if (bad != null) {
                    return bad;
                }
            }

            String lexeme = source.substring(pos, lastAcceptEnd);
            moveTo(lastAcceptEnd);   // everything after lastAcceptEnd is read again next time

            if (lastAccept == TokenType.COMMENT) {
                continue;
            }
            
            return new Token(lastAccept, lexeme, startLine, startColumn);
        }
    }

    /** A word (ID, number or keyword) can only be followed by a space, a dash or the end of the input. Returns null if the token is fine.*/
    private Token badInput(int end, int startLine, int startColumn) {

        if (end >= source.length()) {
            return null;
        }

        char next = source.charAt(end);
        if (Character.isWhitespace(next) || next == '-') {
            return null;
        }

        while (end < source.length()
                && !Character.isWhitespace(source.charAt(end))
                && source.charAt(end) != '-') {
            end++;
        }

        String bad = source.substring(pos, end);
        moveTo(end);

        return new Token(TokenType.ERROR, bad, startLine, startColumn);
    }

    /** Skips spaces, tabs and new lines. */
    private void skipWhitespace() {
        while (pos < source.length()) {
            
            char c = source.charAt(pos);

            if (!Character.isWhitespace(c)) {
                break;
            }
            moveTo(pos + 1);
        }
    }

    /** Moves the reading position forward, keeping track of the line and column.*/
    private void moveTo(int newPos) {
        while (pos < newPos) {
            if (source.charAt(pos) == '\n') {
                line++;
                column = 1;
            } else {
                column++;
            }
            pos++;
        }
    }
}
