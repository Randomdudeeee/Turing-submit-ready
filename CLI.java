import java.util.Scanner;

public class CLI {

    static void show(Interpreter m) {
        // tape window
        int last = Math.max(m.tape.cells.size() - 1, m.tape.head);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i <= last; i++) {
            char c = i < m.tape.cells.size() ? m.tape.cells.get(i) : '_';
            if (i == m.tape.head) {
                sb.append("[").append(i).append(":").append(c).append("] ");
            } else {
                sb.append(i).append(":").append(c).append(" ");
            }
        }
        System.out.println("Tape:  " + sb.toString().trim());
        System.out.println("Head:  " + m.tape.head);

        // next instruction, or the status
        String status = m.stat.toString().replace('_', ' ');
        if (m.stat == Status.RUNNING) {
            System.out.println("Next:  " + m.program.get(m.pc));
        } else if (m.pc < m.program.size()) {
            String label = m.stat == Status.HALTED ? "Last:  " : "Next:  ";
            System.out.println(label + m.program.get(m.pc) + "  (" + status + ")");
        } else {
            System.out.println("Status: " + status + " (ran past the last instruction)");
        }
        System.out.println("Steps: " + m.steps);
        System.out.println();
    }

    static Interpreter load(Scanner scanner) {
        System.out.print("Program file: ");
        String filename = scanner.nextLine().trim();
        Reader r = new Reader();
        try {
            r.readFile(filename);
        } catch (ProgramException e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.out.println("Could not read file: " + filename);
            return null;
        }

        System.out.print("Input tape (blank for empty): ");
        String input = scanner.nextLine();
        if (input.matches(".*\\s.*") == true) {
            System.out.println("Invalid, has whitespace");
            return null;
        }

        System.out.print("Step limit (blank for 10000): ");
        String text = scanner.nextLine().trim();
        int limit = 10000;
        if (!text.isEmpty()) {
            try { 
                limit = Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number");
                return null;
            }
            if (limit <= 0) {
                System.out.println("Invalid number; must be above zero");
                return null;
            }
        }

        Interpreter m = new Interpreter(r.program, r.labels, input);
        m.limit = limit;
        return m;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Interpreter m = null;

        while (true) {
            System.out.print("(load / step / run / reset / quit) > ");
            String cmd = scanner.nextLine().trim();

            if (cmd.equals("quit")) {
                break;
            } else if (cmd.equals("load")) {
                m = load(scanner);
                if (m != null) show(m);
            } else if (m == null) {
                System.out.println("Load a program first.");
            } else if (cmd.equals("step")) {
                if (m.stat != Status.RUNNING) {
                    System.out.println("Machine stopped (" + m.stat + "). Reset first.");
                } else {
                    m.step();
                    show(m);
                }
            } else if (cmd.equals("run")) {
                if (m.stat != Status.RUNNING) {
                    System.out.println("Machine stopped (" + m.stat + "). Reset first.");
                } else {
                    m.run();
                    show(m);
                }
            } else if (cmd.equals("reset")) {
                m.reset();
                show(m);
            } else {
                System.out.println("Unknown command.");
            }
        }
    }
}