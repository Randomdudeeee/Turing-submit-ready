# Test Record: Command Based Turing Tape Simulator

Language: Java. Tests were run by the author. Parts A and B are automated (`ErrorTest.java`, `MachineTest.java`). Part C is manual, run through the command-line interface.

In the Program column, `\n` marks a line break inside the program file. Cell contents are written without separators (for example `1011`), and `_` is a blank cell.

## Part A: Program validation (`ErrorTest.java`)

Each program is written to a file and loaded with the reader. No input tape is involved, so the Input column is n/a. Expected and actual are the reader's error message, or "no error" for a valid program.

| # | Test | Program | Input | Expected | Actual | Result |
|---|------|---------|-------|----------|--------|--------|
| A1 | Unknown command | `FLY` | n/a | Line 1: unknown command 'FLY' | Line 1: unknown command 'FLY' | PASS |
| A2 | Lowercase command | `right` | n/a | Line 1: unknown command 'right' | Line 1: unknown command 'right' | PASS |
| A3 | Comment rejected | `# note` | n/a | Line 1: unknown command '#' | Line 1: unknown command '#' | PASS |
| A4 | WRITE with no symbol | `WRITE` | n/a | Line 1: WRITE needs exactly one symbol | Line 1: WRITE needs exactly one symbol | PASS |
| A5 | WRITE with too many arguments | `WRITE 1 2` | n/a | Line 1: WRITE needs exactly one symbol | Line 1: WRITE needs exactly one symbol | PASS |
| A6 | RIGHT with an argument | `RIGHT 5` | n/a | Line 1: RIGHT takes no arguments | Line 1: RIGHT takes no arguments | PASS |
| A7 | LEFT with an argument | `LEFT 5` | n/a | Line 1: LEFT takes no arguments | Line 1: LEFT takes no arguments | PASS |
| A8 | HALT with an argument | `HALT now` | n/a | Line 1: HALT takes no arguments | Line 1: HALT takes no arguments | PASS |
| A9 | GOTO with no label | `GOTO` | n/a | Line 1: GOTO needs exactly one target | Line 1: GOTO needs exactly one target | PASS |
| A10 | IF too short | `IF 1` | n/a | Line 1: IF GOTO needs 4 tokens and GOTO | Line 1: IF GOTO needs 4 tokens and GOTO | PASS |
| A11 | IF without the word GOTO | `IF 1 JUMP end` | n/a | Line 1: IF GOTO needs 4 tokens and GOTO | Line 1: IF GOTO needs 4 tokens and GOTO | PASS |
| A12 | WRITE symbol longer than one character | `WRITE ab` | n/a | Line 1: symbol must be exactly one character, got 'ab' | Line 1: symbol must be exactly one character, got 'ab' | PASS |
| A13 | IF symbol longer than one character | `IF ab GOTO end` | n/a | Line 1: symbol must be exactly one character, got 'ab' | Line 1: symbol must be exactly one character, got 'ab' | PASS |
| A14 | Label starting with a digit | `1abc: RIGHT` | n/a | Line 1: malformed label '1abc' | Line 1: malformed label '1abc' | PASS |
| A15 | Label with an illegal character | `my-label: RIGHT` | n/a | Line 1: malformed label 'my-label' | Line 1: malformed label 'my-label' | PASS |
| A16 | Duplicate label | `a: RIGHT\na: LEFT` | n/a | Line 2: duplicate label 'a' | Line 2: duplicate label 'a' | PASS |
| A17 | Label-only line | `scan:` | n/a | Line 1: label 'scan' has no instruction | Line 1: label 'scan' has no instruction | PASS |
| A18 | Undefined GOTO target | `GOTO nowhere` | n/a | Line 1: undefined label 'nowhere' | Line 1: undefined label 'nowhere' | PASS |
| A19 | Undefined IF target | `RIGHT\nIF 1 GOTO nowhere` | n/a | Line 2: undefined label 'nowhere' | Line 2: undefined label 'nowhere' | PASS |
| A20 | Empty file | (empty file) | n/a | Line 1: program is empty | Line 1: program is empty | PASS |
| A21 | Only blank lines | `\n\n` | n/a | Line 1: program is empty | Line 1: program is empty | PASS |
| A22 | Blank lines still count in line numbers | `RIGHT\n\nFLY` | n/a | Line 3: unknown command 'FLY' | Line 3: unknown command 'FLY' | PASS |
| A23 | Valid: underscore as a symbol | `WRITE _` | n/a | no error | no error | PASS |
| A24 | Valid: colon as a symbol | `WRITE :` | n/a | no error | no error | PASS |
| A25 | Valid: colon as an IF symbol | `IF : GOTO a\na: HALT` | n/a | no error | no error | PASS |
| A26 | Valid: label before a command | `scan: RIGHT` | n/a | no error | no error | PASS |
| A27 | Valid: forward jump | `GOTO end\nend: HALT` | n/a | no error | no error | PASS |

## Part B: Execution (`MachineTest.java`)

Each program is loaded, run to a stop, and the final state is written as: status, steps, final tape, head position. `EXAMPLE` is the spec's example program:

```
scan: IF _ GOTO append
RIGHT
GOTO scan
append: WRITE 1
HALT
```

The default step limit is 10000 unless a row says otherwise. The Actual column matches the console output of `java MachineTest`, compiled with `javac --release 8` and run on Java 1.8. Row B11 has no separate line in the test output: the backward jump is the `GOTO scan` in the spec example, which runs three times in B1.

| # | Test | Program | Input | Expected | Actual | Result |
|---|------|---------|-------|----------|--------|--------|
| B1 | Spec example | `EXAMPLE` | `101` | HALTED 12 1011 head 3 | HALTED 12 1011 head 3 | PASS |
| B2 | Spec example, empty input | `EXAMPLE` | (empty) | HALTED 3 1 head 0 | HALTED 3 1 head 0 | PASS |
| B3 | Immediate HALT | `HALT` | `101` | HALTED 1 101 head 0 | HALTED 1 101 head 0 | PASS |
| B4 | RIGHT | `RIGHT\nHALT` | `101` | HALTED 2 101 head 1 | HALTED 2 101 head 1 | PASS |
| B5 | LEFT at position 0 stays and counts a step | `LEFT\nHALT` | `101` | HALTED 2 101 head 0 | HALTED 2 101 head 0 | PASS |
| B6 | RIGHT then LEFT | `RIGHT\nLEFT\nHALT` | `101` | HALTED 3 101 head 0 | HALTED 3 101 head 0 | PASS |
| B7 | WRITE replaces a symbol | `WRITE 0\nHALT` | `101` | HALTED 2 001 head 0 | HALTED 2 001 head 0 | PASS |
| B8 | WRITE _ erases without shifting | `RIGHT\nWRITE _\nHALT` | `101` | HALTED 3 1_1 head 1 | HALTED 3 1_1 head 1 | PASS |
| B9 | IF true, forward jump | `IF 1 GOTO end\nWRITE 0\nend: HALT` | `1` | HALTED 2 1 head 0 | HALTED 2 1 head 0 | PASS |
| B10 | IF false | `IF 1 GOTO end\nWRITE 0\nend: HALT` | `2` | HALTED 3 0 head 0 | HALTED 3 0 head 0 | PASS |
| B11 | Backward jump (loop in the spec example) | `EXAMPLE` | `101` | see B1 (GOTO scan jumps back 3 times) | see B1 | PASS |
| B12 | Movement beyond the input; untouched cell reads as blank | `RIGHT\nRIGHT\nRIGHT\nIF _ GOTO end\nWRITE X\nend: HALT` | `101` | HALTED 5 101_ head 3 | HALTED 5 101_ head 3 | PASS |
| B13 | Non-binary symbol | `WRITE #\nHALT` | (empty) | HALTED 2 # head 0 | HALTED 2 # head 0 | PASS |
| B14 | Case-sensitive IF: A is not a | `IF a GOTO end\nWRITE X\nend: HALT` | `A` | HALTED 3 X head 0 | HALTED 3 X head 0 | PASS |
| B15 | Case-sensitive IF: a matches a | `IF a GOTO end\nWRITE X\nend: HALT` | `a` | HALTED 2 a head 0 | HALTED 2 a head 0 | PASS |
| B16 | Falling past the end is an error | `RIGHT` | `101` | ERROR 1 101 head 1 | ERROR 1 101 head 1 | PASS |
| B17 | Looping program reaches the limit (limit 5) | `loop: GOTO loop` | `101` | LIMIT_REACHED 5 101 head 0 | LIMIT_REACHED 5 101 head 0 | PASS |
| B18 | HALT on exactly the last permitted step (limit 3) | `EXAMPLE` | (empty) | HALTED 3 1 head 0 | HALTED 3 1 head 0 | PASS |
| B19 | Error on the last permitted step (limit 1) | `RIGHT` | `101` | ERROR 1 101 head 1 | ERROR 1 101 head 1 | PASS |
| B20 | Limit reached while still running (limit 2) | `EXAMPLE` | (empty) | LIMIT_REACHED 2 1 head 0 | LIMIT_REACHED 2 1 head 0 | PASS |
| B21 | Step and Run give the same final configuration | `EXAMPLE` | `101` | HALTED 12 1011 head 3 (same for both) | HALTED 12 1011 head 3 (same for both) | PASS |
| B22 | Reset restores the start | `EXAMPLE`, run, then reset | `101` | RUNNING 0 101 head 0 | RUNNING 0 101 head 0 | PASS |
| B23 | Run after Reset repeats the first run | `EXAMPLE`, run, reset, run | `101` | HALTED 12 1011 head 3 | HALTED 12 1011 head 3 | PASS |

## Part C: Command-line interface (manual)

These behaviours can only be tested by typing into the menu, so they were run by hand in one `java CLI` session. Program is `example.txt` unless stated. "Enter" means pressing Enter with nothing typed.

| # | Test | Typed | Expected | Actual | Result |
|---|------|-------|----------|--------|--------|
| C1 | Whitespace in the input tape | `load`, `example.txt`, `10 1` | "Invalid, has whitespace"; nothing loaded | "Invalid, has whitespace", then straight back to the prompt without asking for a step limit | PASS |
| C2 | Empty input is accepted | `load`, `example.txt`, Enter, Enter, then `run` | Tape starts as `[0:_]`; run ends HALTED, 3 steps, `[0:1]` | Tape started as `[0:_]`; after `run`: `[0:1]`, Last: HALT (HALTED), Steps: 3 | PASS |
| C3 | Step limit that is not a number | `load`, `example.txt`, `101`, `abc` | "Invalid number"; nothing loaded | "Invalid number" | PASS |
| C4 | Step limit of zero | `load`, `example.txt`, `101`, `0` | "Invalid number; must be above zero"; nothing loaded | "Invalid number; must be above zero" | PASS |
| C5 | Negative step limit | `load`, `example.txt`, `101`, `-5` | "Invalid number; must be above zero"; nothing loaded | "Invalid number; must be above zero" | PASS |
| C6 | Decimal step limit | `load`, `example.txt`, `101`, `2.5` | "Invalid number"; nothing loaded | "Invalid number" | PASS |
| C7 | Valid small limit stops the run | `load`, `example.txt`, `101`, `5`, then `run` | Status LIMIT REACHED, Steps: 5 | Tape `0:1 1:0 [2:1]`, Head: 2, Next: GOTO scan (LIMIT REACHED), Steps: 5 | PASS |
| C8 | Missing file | `load`, `emaple.txt` (a file that does not exist) | "Could not read file: emaple.txt" | "Could not read file: emaple.txt" | PASS |
| C9 | Validation error shows line and reason | `load`, `test.txt` (file containing `FLY`) | "Error: Line 1: unknown command 'FLY'"; nothing loaded | "Error: Line 1: unknown command 'FLY'" | PASS |
| C9b | Empty program file through the CLI | `load`, `test.txt` (empty file) | "Error: Line 1: program is empty"; nothing loaded | "Error: Line 1: program is empty" | PASS |
| C10 | Run to the end on the spec example | `load`, `example.txt`, `101`, Enter, then `run` | HALTED, Steps: 12, `0:1 1:0 2:1 [3:1]`, Head: 3 | Tape `0:1 1:0 2:1 [3:1]`, Head: 3, Last: HALT (HALTED), Steps: 12 | PASS |
| C11 | Step refused after a terminal status | `step` after C10 | "Machine stopped (HALTED). Reset first." | "Machine stopped (HALTED). Reset first." | PASS |
| C12 | Run refused after a terminal status | `run` after C10 | "Machine stopped (HALTED). Reset first." | "Machine stopped (HALTED). Reset first." | PASS |
| C13 | Reset after execution | `reset` after C12 | Starting display: `[0:1] 1:0 2:1`, Steps: 0 | Tape `[0:1] 1:0 2:1`, Head: 0, Next: IF _ GOTO append, Steps: 0 | PASS |
| C14 | Run after Reset repeats the result | `run` after C13 | HALTED, Steps: 12, `0:1 1:0 2:1 [3:1]` | Tape `0:1 1:0 2:1 [3:1]`, Head: 3, Last: HALT (HALTED), Steps: 12 | PASS |
| C15 | Commands with no program loaded | `load`, `a` (nonexistent file), then `step` | "Load a program first." | "Load a program first." (a failed load leaves no machine loaded) | PASS |

## Coverage against the project's required tests

| Required test | Rows |
|---|---|
| Every command, IF true and false, forward and backward jumps, immediate HALT | B1, B3 to B11 |
| The example with `101` and with empty input, exact head and step count | B1, B2, C2, C10 |
| LEFT at position 0; movement beyond the input; untouched cells read as blank | B5, B12 |
| Replacing a symbol; erasing with WRITE _ without shifting | B7, B8 |
| Reset after execution; Step and Run give the same final configuration | B21 to B23, C13, C14 |
| Nonbinary symbols and case-sensitive comparison | B13 to B15 |
| Each validation-error category | A1 to A22, C9, C9b |
| Whitespace in the input tape; an invalid step limit | C1, C3 to C6 |
| Falling past the end; a looping program reaching the limit; HALT on exactly the last permitted step | B16 to B20 |
