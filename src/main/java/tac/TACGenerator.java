package tac;

import parser.ParserNode;
import scanner.TokenType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates the TAC of a program from its parse tree.
 * Every instruction is stored with the structure: (n) OPERATION arg1, arg2.
 * Layout: DECLs of the main, main, HALT, and then every function.
 */
public class TACGenerator {

    //all the TAC instructions of the program
    private final List<Instruction> instructions = new ArrayList<>();

    // functions have no name, so each one gets one (quest1, quest2...) found by its list of parameters
    private final Map<List<String>, String> functionNames = new HashMap<>();

    //go-home is HALT in the main and RET in a function
    private boolean inFunction = false;

    /** Generates the TAC of the whole program from the root of the parse tree. */
    public void generateTAC(ParserNode root) {

        //PROGRAM -> MAIN FUNCS
        ParserNode main = root.getChildren().get(0);

        //FUNCS -> FUNC FUNCS | ε
        List<ParserNode> functions = new ArrayList<>();
        ParserNode funcs = root.getChildren().get(1);
        while (!funcs.getChildren().isEmpty()) {
            functions.add(funcs.getChildren().get(0));
            funcs = funcs.getChildren().get(1);
        }

        //names first, because the main calls functions that are generated later
        for (int i = 0; i < functions.size(); i++) {
            functionNames.put(parametersOf(functions.get(i)), "quest" + (i + 1));
        }

        //MAIN -> clauin main DECLS STMTS clauout
        generateDeclarations(main.getChildren().get(2));
        generateStatements(main.getChildren().get(3));
        addInstruction("HALT", null, null); //main finished

        //FUNC -> clauin func PARAMS DECLS STMTS clauout
        inFunction = true;
        for (ParserNode function : functions) {
            List<String> parameters = parametersOf(function);
            String name = functionNames.get(parameters);

            addInstruction("FUNC", name, null);
            for (int i = 0; i < parameters.size(); i++) {
                addInstruction("FORMALREF", parameters.get(i), String.valueOf(i));
            }
            generateDeclarations(function.getChildren().get(3));
            generateStatements(function.getChildren().get(4));
            addInstruction("RET", null, null);
            addInstruction("ENDFUNC", name, null);
        }
    }

    /** DECLS -> var parin id parout DECLS | ε */
    private void generateDeclarations(ParserNode decls) {
        while (!decls.getChildren().isEmpty()) {
            addInstruction("DECL", decls.getChildren().get(2).getToken().getLexeme(), "int");
            decls = decls.getChildren().get(4);
        }
    }

    /** STMTS -> STMT STMTS | ε */
    private void generateStatements(ParserNode stmts) {
        while (!stmts.getChildren().isEmpty()) {
            generateStatement(stmts.getChildren().get(0));
            stmts = stmts.getChildren().get(1);
        }
    }

    /** STMT -> id eq EXPR | CALL | ret | parin CONTROL parout */
    private void generateStatement(ParserNode stmt) {

        ParserNode first = stmt.getChildren().get(0);
        TokenType type = typeOf(first);

        //CALL -> call parin IDS parout (the only STMT that starts with a non-terminal)
        if (type == null) {
            List<String> arguments = namesOf(first.getChildren().get(2));
            for (String argument : arguments) {
                addInstruction("PARAMREF", argument, null);
            }
            addInstruction("CALL", functionNames.get(arguments), String.valueOf(arguments.size()));
        }

        else if (type == TokenType.ID) {
            addInstruction("MOV", first.getToken().getLexeme(), generateExpression(stmt.getChildren().get(2)));
        }

        else if (type == TokenType.RET) {
            if (inFunction) {
                addInstruction("RET", null, null);
            }
            else {
                addInstruction("HALT", null, null);
            }
        }

        //CONTROL -> IF | LOOP
        else {
            ParserNode control = stmt.getChildren().get(1).getChildren().get(0);
            if (typeOf(control.getChildren().get(0)) == TokenType.IF) {
                generateIf(control);
            }
            else {
                generateLoop(control);
            }
        }
    }

    /** IF -> if parin EXPR parout STMTS ELSE,  ELSE -> else STMTS | ε */
    private void generateIf(ParserNode ifNode) {

        //the target is filled in later (backpatching)
        int jumpIfFalse = addInstruction("JMPF", generateExpression(ifNode.getChildren().get(2)), null);

        generateStatements(ifNode.getChildren().get(4));

        ParserNode elseNode = ifNode.getChildren().get(5);

        if (elseNode.getChildren().isEmpty()) {
            instructions.get(jumpIfFalse).setArg2(resultOf(instructions.size()));
        }
        else {
            int jumpToEnd = addInstruction("JMP", null, null);

            instructions.get(jumpIfFalse).setArg2(resultOf(instructions.size()));

            generateStatements(elseNode.getChildren().get(1));

            instructions.get(jumpToEnd).setArg1(resultOf(instructions.size()));
        }
    }

    /** LOOP -> loop parin EXPR parout STMTS */
    private void generateLoop(ParserNode loop) {

        int start = instructions.size();
        int jumpIfFalse = addInstruction("JMPF", generateExpression(loop.getChildren().get(2)), null);

        generateStatements(loop.getChildren().get(4));
        addInstruction("JMP", resultOf(start), null);

        instructions.get(jumpIfFalse).setArg2(resultOf(instructions.size()));
    }

    /** EXPR -> VALUE MORE, MORE -> OPERATOR VALUE MORE | ε */
    private String generateExpression(ParserNode expr) {

        String left = generateValue(expr.getChildren().get(0));
        ParserNode more = expr.getChildren().get(1);

        while (!more.getChildren().isEmpty()) {

            TokenType type = typeOf(more.getChildren().get(0).getChildren().get(0));

            String operation;

            if (type == TokenType.PLUS) {
                operation = "ADD";
            }
            else if (type == TokenType.MINUS) {
                operation = "SUB";
            }
            else if (type == TokenType.GREATER) {
                operation = "GT";
            }
            else if (type == TokenType.LESS) {
                operation = "LT";
            }
            else if (type == TokenType.DEQ) {
                operation = "EQ";
            }
            else if (type == TokenType.AND) {
                operation = "AND";
            }
            else {
                operation = "OR";
            }

            String right = generateValue(more.getChildren().get(1));

            left = resultOf(addInstruction(operation, left, right));

            more = more.getChildren().get(2);
        }

        return left;
    }

    /** VALUE -> id | num | t | f | parin EXPR parout */
    private String generateValue(ParserNode value) {

        ParserNode first = value.getChildren().get(0);
        TokenType type = typeOf(first);

        if (type == TokenType.PARIN) {
            return generateExpression(value.getChildren().get(1));
        }
        if (type == TokenType.T) {
            return "true";
        }
        if (type == TokenType.F) {
            return "false";
        }
        return first.getToken().getLexeme();
    }



    //-----------------------------------------------------------
    // helper functions


    /** FUNC -> clauin func PARAMS ...,  PARAMS -> params parin IDS parout */
    private List<String> parametersOf(ParserNode function) {
        return namesOf(function.getChildren().get(2).getChildren().get(2));
    }

    /** IDS -> parin id parout IDS | ε */
    private List<String> namesOf(ParserNode ids) {
        List<String> names = new ArrayList<>();

        while (!ids.getChildren().isEmpty()) {
            names.add(ids.getChildren().get(1).getToken().getLexeme());
            ids = ids.getChildren().get(3);
        }
        return names;
    }

    /** terminal nodes keep their token, non-terminal nodes don't */
    private TokenType typeOf(ParserNode node)  {
        if (node.getToken() == null) {
            return null;
        }
        return node.getToken().getType();
    }

    /** Adds a new instruction at the end of the program and returns its position */
    private int addInstruction(String operation, String arg1, String arg2) {
        int position = instructions.size();
        instructions.add(new Instruction(position, operation, arg1, arg2));
        return position;
    }

    /** Text used to reference the result of an instruction, "(n)". */
    private String resultOf(int position) {
        return "(" + position + ")";
    }

    /** Prints the whole program */
    public void printTAC() {
        for (Instruction instruction : instructions) {
            System.out.println(instruction);
        }
    }
}