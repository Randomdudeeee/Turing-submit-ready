import java.nio.file.Files;
import java.nio.file.Paths;

public class MachineTest {
    static final String EXAMPLE =
        "scan: IF _ GOTO append\nRIGHT\nGOTO scan\nappend: WRITE 1\nHALT";

    static Interpreter build(String program, String input, int limit) throws Exception {
        Files.write(Paths.get("tmp_test.txt"), program.getBytes());
        Reader r = new Reader();
        r.readFile("tmp_test.txt");
        Interpreter m = new Interpreter(r.program, r.labels, input);
        m.limit = limit;
        return m;
    }

    static String state(Interpreter m) {
        StringBuilder cells = new StringBuilder();
        for (char c : m.tape.cells) {
            cells.append(c);
        }
        return m.stat + " " + m.steps + " " + cells + " head " + m.tape.head;
    }

    static void check(String name, String actual, String expected) {
        String result = actual.equals(expected) ? "PASS" : "FAIL";
        System.out.println(result + " | " + name + " | expected: " + expected + " | actual: " + actual);
    }

    static void run(String name, String program, String input, int limit, String expected) throws Exception {
        Interpreter m = build(program, input, limit);
        m.run();
        check(name, state(m), expected);
    }

    public static void main(String[] args) throws Exception {
        // spec example
        run("example, input 101", EXAMPLE, "101", 10000, "HALTED 12 1011 head 3");
        run("example, empty input", EXAMPLE, "", 10000, "HALTED 3 1 head 0");

        // every command
        run("immediate HALT", "HALT", "101", 10000, "HALTED 1 101 head 0");
        run("RIGHT", "RIGHT\nHALT", "101", 10000, "HALTED 2 101 head 1");
        run("LEFT at position 0 stays and counts a step", "LEFT\nHALT", "101", 10000, "HALTED 2 101 head 0");
        run("RIGHT then LEFT", "RIGHT\nLEFT\nHALT", "101", 10000, "HALTED 3 101 head 0");
        run("WRITE replaces", "WRITE 0\nHALT", "101", 10000, "HALTED 2 001 head 0");
        run("WRITE _ erases without shifting", "RIGHT\nWRITE _\nHALT", "101", 10000, "HALTED 3 1_1 head 1");
        run("IF true (forward jump)", "IF 1 GOTO end\nWRITE 0\nend: HALT", "1", 10000, "HALTED 2 1 head 0");
        run("IF false", "IF 1 GOTO end\nWRITE 0\nend: HALT", "2", 10000, "HALTED 3 0 head 0");
        run("untouched cells read as blank", "RIGHT\nRIGHT\nRIGHT\nIF _ GOTO end\nWRITE X\nend: HALT", "101", 10000, "HALTED 5 101_ head 3");

        // symbols
        run("non-binary symbol", "WRITE #\nHALT", "", 10000, "HALTED 2 # head 0");
        run("case-sensitive IF, A is not a", "IF a GOTO end\nWRITE X\nend: HALT", "A", 10000, "HALTED 3 X head 0");
        run("case-sensitive IF, a matches a", "IF a GOTO end\nWRITE X\nend: HALT", "a", 10000, "HALTED 2 a head 0");

        // end of program and limits
        run("falling past the end", "RIGHT", "101", 10000, "ERROR 1 101 head 1");
        run("looping program reaches the limit", "loop: GOTO loop", "101", 5, "LIMIT_REACHED 5 101 head 0");
        run("HALT on exactly the last permitted step", EXAMPLE, "", 3, "HALTED 3 1 head 0");
        run("error on the last permitted step", "RIGHT", "101", 1, "ERROR 1 101 head 1");
        run("limit reached with machine still running", EXAMPLE, "", 2, "LIMIT_REACHED 2 1 head 0");

        // step vs run
        Interpreter a = build(EXAMPLE, "101", 10000);
        a.run();
        Interpreter b = build(EXAMPLE, "101", 10000);
        while (b.stat == Status.RUNNING) {
            b.step();
        }
        check("Step and Run give the same final configuration", state(b), state(a));

        // reset
        Interpreter c = build(EXAMPLE, "101", 10000);
        c.run();
        String first = state(c);
        c.reset();
        check("Reset restores the start", state(c), "RUNNING 0 101 head 0");
        c.run();
        check("Run after Reset repeats the first run", state(c), first);
    }
}