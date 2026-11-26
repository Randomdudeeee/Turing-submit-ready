public class Instruction {
    Command command;
    char symbol;
    String target;

    public Instruction(Command command, char symbol, String target) {
        this.command = command;
        this.symbol = symbol;
        this.target = target;
    }

    @Override
    public String toString() {
        switch (command) {
            case WRITE: return "WRITE " + symbol;
            case IF:    return "IF " + symbol + " GOTO " + target;
            case GOTO:  return "GOTO " + target;
            default:    return command.toString();
    }
}
}
