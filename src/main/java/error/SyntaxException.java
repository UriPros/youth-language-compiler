package error;

/** Error found by the parser. */
public class SyntaxException extends CompilerException {

    /** Creates a syntax error at the given position. */
    public SyntaxException(int line, int column, String message) {
        super(line, column, message);
    }

    @Override
    public String getType() {
        return "Syntax";
    }
}
