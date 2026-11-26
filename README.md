Turing machine simulator

Language: Java
java version "1.8.0_513"
Java(TM) SE Runtime Environment (build 1.8.0_513-b04)
Java HotSpot(TM) 64-Bit Server VM (build 25.513-b04, mixed mode)
Tested on Windows 11 using Visual Studio Code

Set up:
Nothing needed as long as JDK is present, using only standard java library
offline dependencies: none

Start the project by opening a terminal in the project folder and compile everything:   
javac --release 8 Command.java Status.java Tape.java Instruction.java ProgramException.java Reader.java Interpreter.java CLI.java
If you see an UnsupportedClassVersionError, delete all .class files and compile again with the command above.
Compiled with --release 8, so it also runs on newer Java versions
Run: java CLI
Program files are found relative to the folder you run from, so run it in this folder and type example.txt to load the sample.

It will start the prompt:

(load / step / run / reset / quit) >

Controls:
load - Asks for a program file, an input tape and a step limit, then builds the machine and shows 
its starting configuration.
step - Executes one instruction and shows the configuration.
run - Executes until the program halts, hits an error or reaches the step limit, then shows the 
configuration. 
reset - Restores the loaded program and original input: head at 0, first instruction next, steps 0, 
status running.
quit - quits

After the machine halts, errors or reaches the step limit, step and run are refused until you
reset. step, run and reset need a loaded program. If nothing is loaded the simulator says "Load a
program first."

Display:

Tape:  0:1 1:0 2:1 [3:1]
Head:  3
Last:  HALT  (HALTED)
Steps: 12

Tape: every stored cell as index:symbol, with the head's cell in square brackets. The display always runs at least up to the head, so no nonblank cell is ever hidden. Cells that were never visited are blank (_) and are not listed.
Head: the head's index.
Next / Last: the next instruction while running. After a stop it shows the instruction the program counter is on, with the status. After HALT it is labelled Last, because the program counter stays on HALT.
Steps: total steps executed since the last reset.

Program Commands:

LEFT	:Move the head one cell left. At position 0 it stays put (still one step).
RIGHT	:Move the head one cell right.
WRITE s	:Replace the current cell with symbol s. WRITE _ erases it.
IF s GOTO label	:If the current cell equals s, jump to label. Otherwise continue.
GOTO label	:Jump to label.
HALT	:Stop successfully.

Rules:

- An optional label comes before an instruction on the same line, written name: directly attached to the name, for example scan: RIGHT. A label-only line is invalid.
- Commands must be uppercase. Labels are case-sensitive, start with a letter, may contain letters, digits and underscores, and must be unique. Every jump target must exist. Forward jumps are allowed.
- A symbol is exactly one non-whitespace character, written directly with no quotes. _ is the blank. Symbols are case-sensitive.
- Tokens are separated by spaces or tabs. Blank lines and leading or trailing whitespace are ignored.
- Comments are not supported and are rejected.

Input tape: typed as text when loading. Each character goes in one cell starting at
position 0, and the head starts at 0. Use _ for a blank cell inside the input.
Whitespace is rejected. Pressing Enter on an empty line gives an empty input, which is valid.

Step limit: a positive integer. Pressing Enter on an empty line uses the default of 10,000.
The limit counts all steps since the last reset. Zero, negative numbers, decimals and text
are rejected.

Files:

File	                 Role
Command.java	         Enum of the six commands.
Instruction.java	     One program line as data: command, symbol, jump target.
Reader.java	             Reads and validates the program file and resolves labels.
ProgramException.java	 Validation error carrying the line number and reason.
Tape.java	             The cells and the head: read, write, left, right.
Status.java	             Enum of RUNNING, HALTED, ERROR, LIMIT_REACHED.
Interpreter.java	     Program counter, step count, limit, status; step, run, reset.
CLI.java	             The menu, input handling and the configuration display.
ErrorTest.java           Error testing file.
MachineTest.java         Machine testing file.
example.txt              Sample text provided by the spec.
test_record.md           Records of the different tests done.
design_and_disclosure.md The design of the project and ai disclosure.
README                   README

Limits:

- Only the first validation error is reported. Fixing it may reveal another.
- An empty program is reported as line 1, since there is no line to point to.
- A label must be attached to its colon. scan : RIGHT, with a space before the colon, is rejected as an unknown command.
- CLI commands are lowercase only. Pressing Enter on its own is reported as an unknown command.
- A failed load discards any machine that was loaded before it, so the program has to be loaded again.
- The tape display lists every stored cell, so a program that moves the head far to the right produces a very long line.
- Closing the input stream (Ctrl+Z on Windows, Ctrl+D elsewhere) ends the program with an exception.
- Program files are read as UTF-8 text. A file that cannot be read that way is reported as "Could not read file".
- There is no graphical interface, which the project does not require.

Tests:

java ErrorTest and java MachineTest print PASS or FAIL for each test.
Sample programs: example.txt
To run tests:
javac --release 8 ErrorTest.java MachineTest.java
java ErrorTest
java MachineTest
ErrorTest and MachineTest print PASS or FAIL for each test.
Results are recorded in test_record.md.
tmp_test.txt is made when testing
