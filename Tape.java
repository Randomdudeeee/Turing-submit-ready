import java.util.ArrayList;

public class Tape{
    int head;
    ArrayList<Character> cells;

    public Tape(String input) {
        cells = new ArrayList<>();
        head = 0;
   
        for (char c : input.toCharArray()) {
            cells.add(c);
        }
        if (cells.isEmpty()) {
            cells.add('_');
        }
    }

    public void LEFT() {
        if (head > 0) {
            head--;
        }
    }
    public void RIGHT() {
        head++;
        if (head >= cells.size()) {
            cells.add('_');
        }
    }
    public void WRITE(char c) {
        cells.set(head, c);
    }
    public char READ() {
        return cells.get(head);
    }
}
