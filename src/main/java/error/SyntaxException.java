package error;

public class SyntaxException extends CompilerException {

    public SyntaxException(int line, int column, String message) {
        super(line, column, message);
    }

    @Override
    public String getType() {
        return "Syntax";
    }
}
