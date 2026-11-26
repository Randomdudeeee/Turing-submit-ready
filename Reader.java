import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


public class Reader {
    ArrayList<Instruction> program = new ArrayList<>();
    HashMap<String, Integer> labels = new HashMap<>();
    ArrayList<Integer> sourceLines = new ArrayList<>();

    public void readFile(String filename) throws Exception {
        List<String> lines = Files.readAllLines(Paths.get(filename));

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;                    
            }

            // 1. split off an optional label
            String first = line.split("\\s+")[0];
            int colon = first.indexOf(':');
            if (colon != -1) {
            String label = line.substring(0, colon).trim();
            if (!label.matches("[A-Za-z][A-Za-z0-9_]*")) {
                throw new ProgramException(i + 1, "malformed label '" + label + "'");
                }
            if (labels.containsKey(label)) {
                throw new ProgramException(i + 1, "duplicate label '" + label + "'");
                }
            labels.put(label, program.size());
            line = line.substring(colon + 1).trim();
            if (line.isEmpty()) {
                throw new ProgramException(i + 1, "label '" + label + "' has no instruction");
                }
            }

            // 2. split the rest into tokens
            String[] tokens = line.split("\\s+");

            // 3. build the instruction
            Command cmd;
            try {
                cmd = Command.valueOf(tokens[0]);
            } catch (IllegalArgumentException e) {
                throw new ProgramException(i + 1, "unknown command '" + tokens[0] + "'");
            }
            switch (cmd) {
                case LEFT:
                case RIGHT:
                case HALT:
                    if (tokens.length != 1) {
                        throw new ProgramException(i + 1, cmd + " takes no arguments");
                    }
                    program.add(new Instruction(cmd, ' ', null));
                    break;
                case WRITE:
                    if (tokens.length != 2) {
                        throw new ProgramException(i + 1, "WRITE needs exactly one symbol");
                    }
                    program.add(new Instruction(cmd, parseSymbol(tokens[1], i + 1), null));
                    break;
                case GOTO:
                    if (tokens.length != 2) {
                        throw new ProgramException(i + 1, "GOTO needs exactly one target");
                    }
                    program.add(new Instruction(cmd, ' ', tokens[1]));
                    break;
                case IF:
                    if (tokens.length != 4 || !tokens[2].equals("GOTO")) {
                        throw new ProgramException(i + 1, "IF GOTO needs 4 tokens and GOTO");
                    }
                    program.add(new Instruction(cmd, parseSymbol(tokens[1], i + 1), tokens[3]));
                    break;
            } sourceLines.add(i + 1);
        }
        if (program.isEmpty()) {
            throw new ProgramException(1, "program is empty");
            }
        for (int k = 0; k < program.size(); k++) {
            Instruction ins = program.get(k);
            boolean jumps = ins.command == Command.GOTO || ins.command == Command.IF;
            if (jumps && !labels.containsKey(ins.target)) {
                throw new ProgramException(sourceLines.get(k), "undefined label '" + ins.target + "'");
            }
        }
    }
    private char parseSymbol(String token, int lineNumber) throws ProgramException {
    if (token.length() != 1) {
        throw new ProgramException(lineNumber,
            "symbol must be exactly one character, got '" + token + "'");
    }
    return token.charAt(0);
    }  
}