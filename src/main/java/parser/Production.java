package parser;

import java.util.List;
import scanner.TokenType;

/** The 38 productions of the Youth Language grammar, numbered as in the report. Terminals are written with their token names (clauin is cookin). */
public enum Production {

    //<PROGRAM>	::= <MAIN> <FUNCS>
    PROGRAM(1, NonTerminal.PROGRAM,
            NonTerminal.MAIN, NonTerminal.FUNCS),

    //<MAIN>	::= clauin main <DECLS> <STMTS> clauout
    MAIN(2, NonTerminal.MAIN,
            new Terminal(TokenType.CLAUIN), new Terminal(TokenType.MAIN),
            NonTerminal.DECLS, NonTerminal.STMTS, new Terminal(TokenType.CLAUOUT)),

    //<DECLS>	::= var parin id parout <DECLS>
    DECLS_1(3, NonTerminal.DECLS,
            new Terminal(TokenType.VAR),  new Terminal(TokenType.PARIN),
            new Terminal(TokenType.ID), new Terminal(TokenType.PAROUT),
            NonTerminal.DECLS),

    //<DECLS>	::= ε
    DECLS_2(4, NonTerminal.DECLS),

    //<FUNCS>	::= <FUNC> <FUNCS>
    FUNCS_1(5, NonTerminal.FUNCS, NonTerminal.FUNC, NonTerminal.FUNCS),

    //<FUNCS>	::= ε
    FUNCS_2(6, NonTerminal.FUNCS),

    //<FUNC>	::= clauin func <PARAMS> <DECLS> <STMTS> clauout
    FUNC(7,  NonTerminal.FUNC,
            new Terminal(TokenType.CLAUIN), new Terminal(TokenType.FUNC),
            NonTerminal.PARAMS, NonTerminal.DECLS, NonTerminal.STMTS,
            new Terminal(TokenType.CLAUOUT)),

    //<PARAMS>	::= params parin <IDS> parout
    PARAMS(8, NonTerminal.PARAMS, new Terminal(TokenType.PARAMS),
            new Terminal(TokenType.PARIN), NonTerminal.IDS, new Terminal(TokenType.PAROUT)),

    //<CALL>	::= call parin <IDS> parout
    CALL(9, NonTerminal.CALL, new Terminal(TokenType.CALL),
            new Terminal(TokenType.PARIN), NonTerminal.IDS, new Terminal(TokenType.PAROUT)),

    //<IDS> 	::= parin id parout <IDS>
    IDS_1(10, NonTerminal.IDS, new Terminal(TokenType.PARIN),
            new Terminal(TokenType.ID), new Terminal(TokenType.PAROUT), NonTerminal.IDS),

    //<IDS> 	::= ε
    IDS_2(11, NonTerminal.IDS),

    //<STMTS>	::= <STMT> <STMTS>
    STMTS_1(12, NonTerminal.STMTS, NonTerminal.STMT, NonTerminal.STMTS),

    //<STMTS>	::= ε
    STMTS_2(13, NonTerminal.STMTS),

    //<STMT>	::= id eq <EXPR>
    STMT_1(14, NonTerminal.STMT, new Terminal(TokenType.ID),
            new Terminal(TokenType.EQ), NonTerminal.EXPR),

    //<STMT>	::= <CALL>
    STMT_2(15, NonTerminal.STMT, NonTerminal.CALL),

    //<STMT>	::= ret
    STMT_3(16, NonTerminal.STMT, new Terminal(TokenType.RET)),

    //<STMT>	::= parin <CONTROL> parout
    STMT_4(17, NonTerminal.STMT, new Terminal(TokenType.PARIN),
            NonTerminal.CONTROL, new Terminal(TokenType.PAROUT)),

    //<CONTROL>	::= <IF>
    CONTROL_1(18, NonTerminal.CONTROL, NonTerminal.IF),

    //<CONTROL>	::= <LOOP>
    CONTROL_2(19, NonTerminal.CONTROL, NonTerminal.LOOP),

    //<IF>		::= if parin <EXPR> parout <STMTS> <ELSE>
    IF(20, NonTerminal.IF, new Terminal(TokenType.IF),
            new Terminal(TokenType.PARIN),  NonTerminal.EXPR, new Terminal(TokenType.PAROUT),
            NonTerminal.STMTS, NonTerminal.ELSE),

    //<ELSE> 	::= else <STMTS>
    ELSE_1(21, NonTerminal.ELSE, new Terminal(TokenType.ELSE),
            NonTerminal.STMTS),

    //<ELSE> 	::= ε
    ELSE_2(22, NonTerminal.ELSE),

    //<LOOP>	::= loop parin <EXPR> parout <STMTS>
    LOOP(23, NonTerminal.LOOP, new Terminal(TokenType.LOOP),
            new Terminal(TokenType.PARIN), NonTerminal.EXPR, new Terminal(TokenType.PAROUT),
            NonTerminal.STMTS),

    //<EXPR>	::= <VALUE> <MORE>
    EXPR(24, NonTerminal.EXPR, NonTerminal.VALUE, NonTerminal.MORE),

    //<MORE>	::= <OPERATOR> <VALUE> <MORE>
    MORE_1(25, NonTerminal.MORE, NonTerminal.OPERATOR,
            NonTerminal.VALUE, NonTerminal.MORE),

    //<MORE>	::= ε
    MORE_2(26, NonTerminal.MORE),

    //<OPERATOR>	::= plus
    OPERATOR_1(27, NonTerminal.OPERATOR, new Terminal(TokenType.PLUS)),

    //<OPERATOR>	::= minus
    OPERATOR_2(28, NonTerminal.OPERATOR, new Terminal(TokenType.MINUS)),

    //<OPERATOR>	::= greater
    OPERATOR_3(29, NonTerminal.OPERATOR, new Terminal(TokenType.GREATER)),

    //<OPERATOR>	::= less
    OPERATOR_4(30, NonTerminal.OPERATOR, new Terminal(TokenType.LESS)),

    //<OPERATOR>	::= deq
    OPERATOR_5(31, NonTerminal.OPERATOR, new Terminal(TokenType.DEQ)),

    //<OPERATOR>	::= and
    OPERATOR_6(32, NonTerminal.OPERATOR, new Terminal(TokenType.AND)),

    //<OPERATOR>	::= or
    OPERATOR_7(33, NonTerminal.OPERATOR, new Terminal(TokenType.OR)),

    //<VALUE>	::= id
    VALUE_1(34, NonTerminal.VALUE, new Terminal(TokenType.ID)),

    //<VALUE>	::= num
    VALUE_2(35, NonTerminal.VALUE, new Terminal(TokenType.NUM)),

    //<VALUE>	::= t
    VALUE_3(36, NonTerminal.VALUE, new Terminal(TokenType.T)),

    //<VALUE>	::= f
    VALUE_4(37, NonTerminal.VALUE, new Terminal(TokenType.F)),

    //<VALUE>	::= parin <EXPR> parout
    VALUE_5(38, NonTerminal.VALUE, new Terminal(TokenType.PARIN),
            NonTerminal.EXPR, new Terminal(TokenType.PAROUT));

    private final int number;
    private final NonTerminal left;
    private final List<Symbol> right;

    Production(int number, NonTerminal left, Symbol... right) {
        this.number = number;
        this.left = left;
        this.right = List.of(right);
    }

    /** Left side of the production. */
    public NonTerminal getLeft() {
        return left;
    }

    /** Right side of the production, empty for ε. */
    public List<Symbol> getRight() {
        return right;
    }

    /** Number of the production. */
    public int getNumber() {
        return number;
    }

}
