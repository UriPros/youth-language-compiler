package error;

public class SemanticException extends CompilerException {

    public SemanticException(int line, int column, String message) {
        super(line, column, message);
    }

    @Override
    public String getType() {
        return "Semantic";
    }
}
