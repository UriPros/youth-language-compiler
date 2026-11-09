package tac;

import parser.ParserNode;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates the TAC of a program from its parse tree.
 * Every instruction is stored with the structure: (n) OPERATION arg1, arg2.
 */
public class TACGenerator {

    //all the TAC instructions of the program
    private final List<Instruction> instructions = new ArrayList<>();

    public void generate(ParserNode root) {
        addInstruction("HALT", null, null);
    }

    // Adds a new instruction at the end of the program and returns its position
    private int addInstruction(String operation, String arg1, String arg2) {
        int position = instructions.size();
        instructions.add(new Instruction(position, operation, arg1, arg2));
        return position;
    }

    private String resultOf(int position) {
        return "(" + position + ")";
    }

    public List<Instruction> getInstructions() {
        return instructions;
    }

    // Prints the whole program
    public void printTAC() {
        for (Instruction instruction : instructions) {
            System.out.println(instruction);
        }
    }
}