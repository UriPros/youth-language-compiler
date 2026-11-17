package scanner;

/** One token: its type, the exact text it was read from, and where it starts in the source. */
public class Token {
    private final TokenType type;
    private final String lexeme;
    private final int line;
    private final int column;

    /** Creates a token with its type, lexeme and position. */
    public Token(TokenType type, String lexeme, int line, int column) {
        this.type = type;
        this.lexeme = lexeme;
        this.line = line;
        this.column = column;
    }

    public TokenType getType() { 
        return type; 
    }
    public String getLexeme() { 
        return lexeme; 
    }
    public int getLine() { 
        return line; 
    }
    public int getColumn() { 
        return column;
    }

    @Override
    public String toString() {
        return String.format("%-8s %-16s (line %d, col %d)", type, "\"" + lexeme + "\"", line, column);
    }
}
