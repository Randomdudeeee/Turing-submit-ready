import java.util.ArrayList;
import java.util.HashMap;

public class Interpreter {
    ArrayList<Instruction> program;
    HashMap<String, Integer> labels;
    Tape tape;
    int pc;
    int steps;
    int limit = 10000;
    String input;
    Status stat = Status.RUNNING;

    public Interpreter(ArrayList<Instruction> program, HashMap<String, Integer> labels, String input) {
        this.program = program;
        this.labels = labels;
        this.input = input;
        this.tape = new Tape(input);
        this.pc = 0;
        this.steps = 0;
    }

    public void run() {
        while (stat == Status.RUNNING) {
            step();
        }
    }

    public void step() {
        if (stat != Status.RUNNING) {
            return;
        }
        Instruction ins = program.get(pc);
        switch(ins.command){
            case RIGHT:
                tape.RIGHT();
                pc++;
                break;
            case LEFT:
                tape.LEFT();
                pc++;
                break;
            case WRITE:
                tape.WRITE(ins.symbol);
                pc++;
                break;
            case IF:
                if (tape.READ() == ins.symbol) {
                    pc = labels.get(ins.target);
                } else {
                    pc++;
                }
                break;
            case GOTO:
                pc = labels.get(ins.target);
                break;
            case HALT:
                stat = Status.HALTED;
                break;
            default:
                break;
        }
        steps++;
        if (pc < 0 || pc >= program.size()) {
            stat = Status.ERROR;
        }
        if (steps >= limit && stat == Status.RUNNING) {
            stat = Status.LIMIT_REACHED;
        }
    }

    public void reset() {
        tape = new Tape(input);
        pc = 0;
        steps = 0;
        stat = Status.RUNNING;
    }

    
}


