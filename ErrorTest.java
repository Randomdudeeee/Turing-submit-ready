import java.nio.file.Files;
import java.nio.file.Paths;

public class ErrorTest {
    static void check(String name, String content, String expected) throws Exception {
        Files.write(Paths.get("tmp_test.txt"), content.getBytes());
        Reader r = new Reader();
        String actual;
        try {
            r.readFile("tmp_test.txt");
            actual = "no error";
        } catch (ProgramException e) {
            actual = e.getMessage();
        }
        String result = actual.equals(expected) ? "PASS" : "FAIL";
        System.out.println(result + " | " + name + " | expected: " + expected + " | actual: " + actual);
    }

    public static void main(String[] args) throws Exception {
        check("unknown command", "FLY", "Line 1: unknown command 'FLY'");
        check("lowercase command", "right", "Line 1: unknown command 'right'");
        check("comment rejected", "# note", "Line 1: unknown command '#'");
        check("WRITE no symbol", "WRITE", "Line 1: WRITE needs exactly one symbol");
        check("WRITE too many", "WRITE 1 2", "Line 1: WRITE needs exactly one symbol");
        check("RIGHT extra", "RIGHT 5", "Line 1: RIGHT takes no arguments");
        check("LEFT extra", "LEFT 5", "Line 1: LEFT takes no arguments");
        check("HALT extra", "HALT now", "Line 1: HALT takes no arguments");
        check("GOTO no label", "GOTO", "Line 1: GOTO needs exactly one target");
        check("IF too short", "IF 1", "Line 1: IF GOTO needs 4 tokens and GOTO");
        check("IF wrong word", "IF 1 JUMP end", "Line 1: IF GOTO needs 4 tokens and GOTO");
        check("WRITE long symbol", "WRITE ab", "Line 1: symbol must be exactly one character, got 'ab'");
        check("IF long symbol", "IF ab GOTO end", "Line 1: symbol must be exactly one character, got 'ab'");
        check("bad label start", "1abc: RIGHT", "Line 1: malformed label '1abc'");
        check("bad label char", "my-label: RIGHT", "Line 1: malformed label 'my-label'");
        check("duplicate label", "a: RIGHT\na: LEFT", "Line 2: duplicate label 'a'");
        check("label only", "scan:", "Line 1: label 'scan' has no instruction");
        check("undefined label", "GOTO nowhere", "Line 1: undefined label 'nowhere'");
        check("undefined IF label", "RIGHT\nIF 1 GOTO nowhere", "Line 2: undefined label 'nowhere'");
        check("empty file", "", "Line 1: program is empty");
        check("only blank lines", "\n\n", "Line 1: program is empty");
        check("line number skips blanks", "RIGHT\n\nFLY", "Line 3: unknown command 'FLY'");

        check("valid: underscore symbol", "WRITE _", "no error");
        check("valid: colon symbol", "WRITE :", "no error");
        check("valid: IF colon symbol", "IF : GOTO a\na: HALT", "no error");
        check("valid: label", "scan: RIGHT", "no error");
        check("valid: forward jump", "GOTO end\nend: HALT", "no error");
    }
}