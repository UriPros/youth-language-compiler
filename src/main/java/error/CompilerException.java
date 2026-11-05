package error;

public abstract class CompilerException extends RuntimeException {

    private final int line;
    private final int column;

    protected  CompilerException(int line, int column, String message) {
        super(message);
        this.line = line;
        this.column = column;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    public abstract String getType();

    public String toString() {
        return getType() + " error: Line " +  line + ", Column " + column + ": " + getMessage();
    }

}
