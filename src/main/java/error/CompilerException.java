package error;

/** Base class of every compiler error, with the line and column where it was found. */
public abstract class CompilerException extends RuntimeException {

    private final int line;
    private final int column;

    /** Creates an error with its position and message. */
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

    /** Text shown to the user, for example "Semantic error: Line 3, Column 8: ...". */
    public String toString() {
        return getType() + " error: Line " +  line + ", Column " + column + ": " + getMessage();
    }

}
