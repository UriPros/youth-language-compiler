package scanner;

/**
 * All the token types of Youth Language (Table 1 of the report).
 * COMMENT is recognised by the scanner but never returned to the parser.
 * ERROR is used for characters that don't start any token, and EOF marks the end of the input.
 */
public enum TokenType {
    MAIN, FUNC, CALL, PARAMS, VAR, IF, ELSE, LOOP, RET,
    T, F,
    PARIN, PAROUT, CLAUIN, CLAUOUT,
    PLUS, MINUS, GREATER, LESS, DEQ, EQ, AND, OR,
    COMMENT, ID, NUM,
    ERROR, EOF
}
