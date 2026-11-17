package error;

/** Error found by the semantic analyzer. */
public class SemanticException extends CompilerException {

    /** Creates a semantic error at the given position. */
    public SemanticException(int line, int column, String message) {
        super(line, column, message);
    }

    @Override
    public String getType() {
        return "Semantic";
    }
}
