package tac;

/**
 * One TAC instruction, stored: (n) OPERATION arg1, arg2.
 * The result has no name, it is referenced by the position of the instruction, (n).
 */
public class Instruction {

    private final int position;
    private final String operation;
    private String arg1;
    private String arg2;

    /** Creates an instruction. arg1 and arg2 can be null when the operation doesn't use them. */
    public Instruction(int position, String operation, String arg1, String arg2) {
        this.position = position;
        this.operation = operation;
        this.arg1 = arg1;
        this.arg2 = arg2;
    }

    /** Used for backpatching, to fill in the target of a jump once it is known. */
    public void setArg1(String arg1) {
        this.arg1 = arg1;
    }

    /** Used for backpatching, to fill in the target of a jump once it is known. */
    public void setArg2(String arg2) {
        this.arg2 = arg2;
    }

    @Override
    public String toString() {
        String text = "(" + position + ") " + operation;

        if (arg1 != null) {
            text += " " + arg1;
        }

        if (arg2 != null) {
            text += ", " + arg2;
        }

        return text;
    }

}