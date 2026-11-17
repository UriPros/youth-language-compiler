package parser;

/** The non-terminal symbols of the grammar. */
public enum NonTerminal implements Symbol {

    PROGRAM,
    MAIN,
    DECLS,
    FUNCS,
    FUNC,
    PARAMS,
    CALL,
    IDS,
    STMTS,
    STMT,
    CONTROL,
    IF,
    ELSE,
    LOOP,
    EXPR,
    MORE,
    OPERATOR,
    VALUE;
}
