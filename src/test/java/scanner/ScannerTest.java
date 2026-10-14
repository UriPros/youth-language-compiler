package scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Unit tests of the scanner: each test checks the token types produced for a small input. */
class ScannerTest {

    /** Scans the input and returns the token types as a string, without the final EOF. */
    private String types(String input) {
        List<Token> tokens = new Scanner(input).scanAll();
        return tokens.stream()
                .filter(t -> t.getType() != TokenType.EOF)
                .map(t -> t.getType().name())
                .collect(Collectors.joining(" "));
    }

    @Test
    void everyKeyword() {
        assertEquals("CLAUIN MAIN CLAUOUT FUNC PARAMS CALL VAR IF ELSE LOOP RET",
                types("cookin main-character cooked side-quest ma-gang ma-fam bro vibe-check or-nah let-him-cook go-home"));
        assertEquals("T F PLUS MINUS GREATER LESS DEQ EQ AND OR",
                types("cap no-cap L W goofy goofy-ahh twin fact fr idk"));
    }

    @Test
    void keywordFollowedByMoreLettersIsAnId() {
        assertEquals("ID ID ID ID ID", types("brother factor free capital main"));
        assertEquals("ID", types("aLb"));
        assertEquals("ID PLUS ID", types("a L b"));
    }

    @Test
    void longestMatchGivesBackExtraCharacters() {
        assertEquals("GREATER PARIN ID", types("goofy-a"));        // not goofy-ahh
        assertEquals("ID PARIN ID", types("no-capital"));          // not no-cap
        assertEquals("ID PAROUT", types("ma--"));                  // ma is not a keyword on its own
    }

    @Test
    void dashes() {
        assertEquals("PARIN ID PAROUT", types("-a--"));
        assertEquals("PARIN ID PAROUT PARIN ID PAROUT", types("-a---b--"));
        assertEquals("PARIN PARIN ID PAROUT PAROUT", types("- -a-- --"));
        assertEquals("T PAROUT", types("cap--"));
    }

    @Test
    void numbersAndIdentifiers() {
        assertEquals("NUM ID", types("12abc"));
        assertEquals("ID ID ID", types("x1 my_var _tmp"));
    }

    @Test
    void commentsAreSkipped() {
        assertEquals("VAR PARIN ID PAROUT", types("lowkey this is ignored -- bro\nbro -a--"));
    }

    @Test
    void unknownCharacterIsAnError() {
        assertEquals("ID ERROR ID", types("x @ y"));
    }

    @Test
    void lineAndColumn() {
        List<Token> tokens = new Scanner("cookin\n  bro -a--").scanAll();
        Token bro = tokens.get(1);
        assertEquals(TokenType.VAR, bro.getType());
        assertEquals(2, bro.getLine());
        assertEquals(3, bro.getColumn());
    }
}
