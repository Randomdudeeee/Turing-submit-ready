public class ProgramException extends Exception{
    public ProgramException(int line, String reason) {
        super("Line " + line + ": " + reason);
    }
}
