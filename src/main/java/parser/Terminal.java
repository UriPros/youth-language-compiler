package parser;

import scanner.TokenType;

/** A terminal symbol of the grammar, which is one token type. */
public record Terminal(TokenType type) implements Symbol {


}
