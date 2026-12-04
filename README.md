Turing machine simulator

Language: Java<br>
java version "1.8.0_513"<br>
Java(TM) SE Runtime Environment (build 1.8.0_513-b04)<br>
Java HotSpot(TM) 64-Bit Server VM (build 25.513-b04, mixed mode)<br>
Tested on Windows 11 using Visual Studio Code<br>

Set up:<br>
Nothing needed as long as JDK is present, using only standard java library<br>
offline dependencies: none<br>

Start the project by opening a terminal in the project folder and compile everything:   <br>

javac CLI.java<br>

javac --release 8 Command.java Status.java Tape.java Instruction.java ProgramException.java Reader.java Interpreter.java CLI.java
java CLI<br>
This is an alternative compile method.<br>
If "javac" is not recognized, install a JDK (a runtime alone has no compiler) or call javac by its full path.<br>
If javac reports "invalid flag: --release", you are on JDK 8; remove "--release 8" and run: javac Command.java Status.java Tape.java Instruction.java ProgramException.java Reader.java Interpreter.java CLI.java<br>
If you see an UnsupportedClassVersionError, delete all .class files and compile again with the command above.<br>
Compiled with --release 8, so it also runs on newer Java versions<br>

Run: java CLI<br>
Program files are found relative to the folder you run from, so run it in this folder and type example.txt to load the sample.<br>

It will start the prompt:

(load / step / run / reset / quit) >

Controls:<br>
load - Asks for a program file, an input tape and a step limit, then builds the machine and shows <br>
its starting configuration.<br>
step - Executes one instruction and shows the configuration.<br>
run - Executes until the program halts, hits an error or reaches the step limit, then shows the <br>
configuration. <br>
reset - Restores the loaded program and original input: head at 0, first instruction next, steps 0, <br>
status running.<br>
quit - quits<br>

After the machine halts, errors or reaches the step limit, step and run are refused until you<br>
reset. step, run and reset need a loaded program. If nothing is loaded the simulator says "Load a<br>
program first."<br>

Display:<br>

Tape:  0:1 1:0 2:1 [3:1]<br>
Head:  3<br>
Last:  HALT  (HALTED)<br>
Steps: 12<br>

Tape: every stored cell as index:symbol, with the head's cell in square brackets. The display always runs at least up to the head, so no nonblank cell is ever hidden. Cells that were never visited are blank (_) and are not listed.<br>
Head: the head's index.<br>
Next / Last: the next instruction while running. After a stop it shows the instruction the program counter is on, with the status. After HALT it is labelled Last, because the program counter stays on HALT.<br>
Steps: total steps executed since the last reset.<br>

Program Commands:

LEFT	        : Move the head one cell left. At position 0 it stays put (still one step). <br>
RIGHT	        : Move the head one cell right.<br>
WRITE s	        : Replace the current cell with symbol s. WRITE _ erases it.<br>
IF s GOTO label	: If the current cell equals s, jump to label. Otherwise continue.<br>
GOTO label	    : Jump to label.<br>
HALT	        : Stop successfully.<br>

Rules:

- An optional label comes before an instruction on the same line, written name: directly attached to the name, for example scan: RIGHT. A label-only line is invalid.
- Commands must be uppercase. Labels are case-sensitive, start with a letter, may contain letters, digits and underscores, and must be unique. Every jump target must exist. Forward jumps are allowed.
- A symbol is exactly one non-whitespace character, written directly with no quotes. _ is the blank. Symbols are case-sensitive.
- Tokens are separated by spaces or tabs. Blank lines and leading or trailing whitespace are ignored.
- Comments are not supported and are rejected.

Input tape: typed as text when loading. Each character goes in one cell starting at<br>
position 0, and the head starts at 0. Use _ for a blank cell inside the input.<br>
Whitespace is rejected. Pressing Enter on an empty line gives an empty input, which is valid.<br>

Step limit: a positive integer. Pressing Enter on an empty line uses the default of 10,000.<br>
The limit counts all steps since the last reset. Zero, negative numbers, decimals and text<br>
are rejected.<br>

Files:

File	                 Role <br>
Command.java	         - Enum of the six commands.<br>
Instruction.java	     - One program line as data: command, symbol, jump target.<br>
Reader.java	             - Reads and validates the program file and resolves labels.<br>
ProgramException.java	 - Validation error carrying the line number and reason.<br>
Tape.java	             - The cells and the head: read, write, left, right.<br>
Status.java	             - Enum of RUNNING, HALTED, ERROR, LIMIT_REACHED.<br>
Interpreter.java	     - Program counter, step count, limit, status; step, run, reset.<br>
CLI.java	             - The menu, input handling and the configuration display.<br>
ErrorTest.java           - Error testing file.<br>
MachineTest.java         - Machine testing file.<br>
example.txt              - Sample text provided by the spec.<br>
test_record.md           - Records of the different tests done.<br>
design_and_disclosure.md - The design of the project and ai disclosure.<br>
unaryadd.txt             - sample program
palincheck.txt           - sample program
and.txt                  - sample program
twosComplement.txt       - sample program
README                   - README<br>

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

java ErrorTest and java MachineTest print PASS or FAIL for each test.<br>
Sample programs: example.txt<br>
To run tests:<br>
javac --release 8 ErrorTest.java MachineTest.java<br>
java ErrorTest<br>
java MachineTest<br>
ErrorTest and MachineTest print PASS or FAIL for each test.<br>
Results are recorded in test_record.md.<br>
tmp_test.txt is made when testing<br>
