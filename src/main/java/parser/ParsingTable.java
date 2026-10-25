package parser;

import java.util.Map;
import java.util.EnumMap;
import scanner.TokenType;

public class ParsingTable {

    private final Map<NonTerminal, Map<TokenType, Production>> table =
            new EnumMap<>(NonTerminal.class);

    public ParsingTable() {

        putProduction(NonTerminal.PROGRAM, Production.PROGRAM, TokenType.CLAUIN);

        putProduction(NonTerminal.MAIN, Production.MAIN, TokenType.CLAUIN);

        putProduction(NonTerminal.DECLS, Production.DECLS_1, TokenType.VAR);
        putProduction(NonTerminal.DECLS, Production.DECLS_2, TokenType.ID,
                TokenType.CALL, TokenType.RET, TokenType.PARIN, TokenType.CLAUOUT);

        putProduction(NonTerminal.FUNCS, Production.FUNCS_1, TokenType.CLAUIN);
        putProduction(NonTerminal.FUNCS, Production.FUNCS_2, TokenType.EOF);

        putProduction(NonTerminal.FUNC, Production.FUNC, TokenType.CLAUIN);

        putProduction(NonTerminal.PARAMS, Production.PARAMS, TokenType.PARAMS);

        putProduction(NonTerminal.CALL, Production.CALL, TokenType.CALL);

        putProduction(NonTerminal.IDS, Production.IDS_1, TokenType.PARIN);
        putProduction(NonTerminal.IDS, Production.IDS_2, TokenType.PAROUT);

        putProduction(NonTerminal.STMTS, Production.STMTS_1,
                TokenType.ID, TokenType.CALL, TokenType.RET, TokenType.PARIN);
        putProduction(NonTerminal.STMTS, Production.STMTS_2,
                TokenType.PAROUT, TokenType.ELSE, TokenType.CLAUOUT);

        putProduction(NonTerminal.STMT, Production.STMT_1, TokenType.ID);
        putProduction(NonTerminal.STMT, Production.STMT_2, TokenType.CALL);
        putProduction(NonTerminal.STMT, Production.STMT_3, TokenType.RET);
        putProduction(NonTerminal.STMT, Production.STMT_4, TokenType.PARIN);

        putProduction(NonTerminal.CONTROL, Production.CONTROL_1, TokenType.IF);
        putProduction(NonTerminal.CONTROL, Production.CONTROL_2, TokenType.LOOP);

        putProduction(NonTerminal.IF, Production.IF, TokenType.IF);

        putProduction(NonTerminal.ELSE, Production.ELSE_1, TokenType.ELSE);
        putProduction(NonTerminal.ELSE, Production.ELSE_2, TokenType.PAROUT);

        putProduction(NonTerminal.LOOP, Production.LOOP, TokenType.LOOP);

        putProduction(NonTerminal.EXPR, Production.EXPR,
                TokenType.ID, TokenType.NUM, TokenType.T, TokenType.F, TokenType.PARIN);

        putProduction(NonTerminal.MORE, Production.MORE_1,
                TokenType.PLUS, TokenType.MINUS, TokenType.GREATER, TokenType.LESS,
                TokenType.DEQ, TokenType.AND, TokenType.OR);
        putProduction(NonTerminal.MORE, Production.MORE_2,
                TokenType.ID, TokenType.CALL, TokenType.RET, TokenType.PARIN,
                TokenType.PAROUT, TokenType.ELSE, TokenType.CLAUOUT);

        putProduction(NonTerminal.OPERATOR, Production.OPERATOR_1, TokenType.PLUS);
        putProduction(NonTerminal.OPERATOR, Production.OPERATOR_2, TokenType.MINUS);
        putProduction(NonTerminal.OPERATOR, Production.OPERATOR_3, TokenType.GREATER);
        putProduction(NonTerminal.OPERATOR, Production.OPERATOR_4, TokenType.LESS);
        putProduction(NonTerminal.OPERATOR, Production.OPERATOR_5, TokenType.DEQ);
        putProduction(NonTerminal.OPERATOR, Production.OPERATOR_6, TokenType.AND);
        putProduction(NonTerminal.OPERATOR, Production.OPERATOR_7, TokenType.OR);

        putProduction(NonTerminal.VALUE, Production.VALUE_1, TokenType.ID);
        putProduction(NonTerminal.VALUE, Production.VALUE_2, TokenType.NUM);
        putProduction(NonTerminal.VALUE, Production.VALUE_3, TokenType.T);
        putProduction(NonTerminal.VALUE, Production.VALUE_4, TokenType.F);
        putProduction(NonTerminal.VALUE, Production.VALUE_5, TokenType.PARIN);
    }

    public Production getProduction(NonTerminal nt, TokenType token) {

        Map<TokenType, Production> row = table.get(nt);

        if (row == null) {
            return null;
        }

        else  {
            return row.get(token);
        }
    }

    private void putProduction(NonTerminal nt, Production p, TokenType... tokens) {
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
