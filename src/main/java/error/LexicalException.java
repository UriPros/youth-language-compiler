package error;

/** Error found by the scanner. */
public class LexicalException extends CompilerException{

    /** Creates a lexical error at the given position. */
    public LexicalException(int line, int column, String message) {
        super(line, column, message);
    }

    @Override
    public String getType() {
        return "Lexical";
    }
}
