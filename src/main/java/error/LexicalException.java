package error;

public class LexicalException extends CompilerException{

    public LexicalException(int line, int column, String message) {
        super(line, column, message);
    }

    @Override
    public String getType() {
        return "Lexical";
    }
}
