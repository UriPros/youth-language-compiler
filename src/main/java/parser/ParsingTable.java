package parser;

import java.util.Map;
import java.util.EnumMap;
import scanner.TokenType;

public class ParsingTable {

    private final Map<NonTerminal, Map<TokenType, Production>> table =
            new EnumMap<>(NonTerminal.class);

    public ParsingTable() {

        putFirst(NonTerminal.PROGRAM, Production.PROGRAM, TokenType.CLAUIN);

        putFirst(NonTerminal.MAIN, Production.MAIN, TokenType.CLAUIN);

        putFirst(NonTerminal.DECLS, Production.DECLS_1, TokenType.VAR);
        putFirst(NonTerminal.DECLS, Production.DECLS_2, TokenType.ID,
                TokenType.CALL, TokenType.RET, TokenType.PARIN, TokenType.CLAUOUT);

        putFirst(NonTerminal.FUNCS, Production.FUNCS_1, TokenType.CLAUIN);
        putFirst(NonTerminal.FUNCS, Production.FUNCS_2, TokenType.EOF);

        putFirst(NonTerminal.FUNC, Production.FUNC, TokenType.CLAUIN);

        putFirst(NonTerminal.PARAMS, Production.PARAMS, TokenType.PARAMS);

        putFirst(NonTerminal.CALL, Production.CALL, TokenType.CALL);

        putFirst(NonTerminal.IDS, Production.IDS_1, TokenType.PARIN);
        putFirst(NonTerminal.IDS, Production.IDS_2, TokenType.PAROUT);

        putFirst(NonTerminal.STMTS, Production.STMTS_1,
                TokenType.ID, TokenType.CALL, TokenType.RET, TokenType.PARIN);
        putFirst(NonTerminal.STMTS, Production.STMTS_2,
                TokenType.PAROUT, TokenType.ELSE, TokenType.CLAUOUT);

        putFirst(NonTerminal.STMT, Production.STMT_1, TokenType.ID);
        putFirst(NonTerminal.STMT, Production.STMT_2, TokenType.CALL);
        putFirst(NonTerminal.STMT, Production.STMT_3, TokenType.RET);
        putFirst(NonTerminal.STMT, Production.STMT_4, TokenType.PARIN);

        putFirst(NonTerminal.CONTROL, Production.CONTROL_1, TokenType.IF);
        putFirst(NonTerminal.CONTROL, Production.CONTROL_2, TokenType.LOOP);

        putFirst(NonTerminal.IF, Production.IF, TokenType.IF);

        putFirst(NonTerminal.ELSE, Production.ELSE_1, TokenType.ELSE);
        putFirst(NonTerminal.ELSE, Production.ELSE_2, TokenType.PAROUT);

        putFirst(NonTerminal.LOOP, Production.LOOP, TokenType.LOOP);

        putFirst(NonTerminal.EXPR, Production.EXPR,
                TokenType.ID, TokenType.NUM, TokenType.T, TokenType.F, TokenType.PARIN);

        putFirst(NonTerminal.MORE, Production.MORE_1,
                TokenType.PLUS, TokenType.MINUS, TokenType.GREATER, TokenType.LESS,
                TokenType.DEQ, TokenType.AND, TokenType.OR);
        putFirst(NonTerminal.MORE, Production.MORE_2,
                TokenType.ID, TokenType.CALL, TokenType.RET, TokenType.PARIN,
                TokenType.PAROUT, TokenType.ELSE, TokenType.CLAUOUT);

        putFirst(NonTerminal.OPERATOR, Production.OPERATOR_1, TokenType.PLUS);
        putFirst(NonTerminal.OPERATOR, Production.OPERATOR_2, TokenType.MINUS);
        putFirst(NonTerminal.OPERATOR, Production.OPERATOR_3, TokenType.GREATER);
        putFirst(NonTerminal.OPERATOR, Production.OPERATOR_4, TokenType.LESS);
        putFirst(NonTerminal.OPERATOR, Production.OPERATOR_5, TokenType.DEQ);
        putFirst(NonTerminal.OPERATOR, Production.OPERATOR_6, TokenType.AND);
        putFirst(NonTerminal.OPERATOR, Production.OPERATOR_7, TokenType.OR);

        putFirst(NonTerminal.VALUE, Production.VALUE_1, TokenType.ID);
        putFirst(NonTerminal.VALUE, Production.VALUE_2, TokenType.NUM);
        putFirst(NonTerminal.VALUE, Production.VALUE_3, TokenType.T);
        putFirst(NonTerminal.VALUE, Production.VALUE_4, TokenType.F);
        putFirst(NonTerminal.VALUE, Production.VALUE_5, TokenType.PARIN);
    }

    public Production getFirst(NonTerminal nt, TokenType token) {

        Map<TokenType, Production> row = table.get(nt);

        if (row == null) {
            return null;
        }

        else  {
            return row.get(token);
        }
    }

    private void putFirst(NonTerminal nt, Production p, TokenType... tokens) {
        Map<TokenType, Production> row = table.get(nt);

        if (row == null) {
            row = new EnumMap<>(TokenType.class);
            table.put(nt, row);
        }

        for (TokenType t : tokens) {
            row.put(t, p);
        }
    }


}
