Overview:

The simulator is split into small classes so that parsing, machine state and execution can each be changed without touching the others.

Command:	        : Enum of the six commands. <br>
Instruction:	    : One program line as plain data: a command, a symbol (or a space if none), and a jump target label (or null).<br>
Reader:             : Reads the program file, validates all of it, and produces the instruction list and the label table.<br>
ProgramException	: A validation error that carries the source line number and a reason.<br>
Tape	            : The cells and the head position, with read, write, left and right. It knows nothing about instructions.<br>
Status	            : Enum: RUNNING, HALTED, ERROR, LIMIT_REACHED.<br>
Interpreter	        : The program counter, step count, step limit and status; step(), run() and reset().<br>
CLI	                : Input and output only: the menu, input checks and the configuration display.<br>
unaryadd.txt        : sample program
palincheck.txt      : sample program
and.txt             : sample program
twosComplement.txt  : sample program

Machine state:

A machine configuration is made of:<br>
- Tape contents and head position, held in Tape. The cells are an ArrayList<Character> that grows to the right. The head is an int, starting at 0.
- Program counter, step count, status and step limit, held in Interpreter.
- The instruction list, an ArrayList<Instruction> that never changes after loading.
- The label table, a HashMap<String, Integer> from label name to instruction index.
- The original input string, kept so that reset() can rebuild the tape.

The tape is unbounded to the right but stored only as far as it has been used. Reading a position past the stored cells returns _ without growing the list. Moving the head right adds one _ cell when the head lands one past the end. The constructor adds a _ cell when the input is empty. Together these keep one rule true: there is always a cell under the head. WRITE replaces a cell with set, never an insert, so nothing shifts. LEFT at position 0 leaves the head where it is.

Execution:

Interpreter.step() does the following, in this order:<br>
1. If the status is not RUNNING, return without changing anything.
2. Fetch the instruction at the program counter and run it with a switch on its command. LEFT, RIGHT and WRITE call the tape and move on to the next instruction. GOTO looks up the target label and sets the program counter. IF compares the current cell with the symbol and either jumps or moves on. HALT sets the status to HALTED and leaves the program counter on the HALT.
3. Count the step. Every executed instruction counts as one step, including IF, GOTO, HALT and LEFT at position 0.
4. If the program counter is now past the last instruction, set the status to ERROR. Falling off the end is an error, not a halt, and the tape, head and step count are kept.
5. If the step count has reached the limit and the status is still RUNNING, set the status to LIMIT_REACHED.

The order of steps 4 and 5, and the check that the status is still RUNNING, make HALT or an error on the last permitted step report as HALTED or ERROR, as the specification requires. A reached limit only means the run was cut off, not that the program never halts.

run() calls step() until the status is no longer RUNNING, so Step and Run use exactly the same code and reach the same final configuration. reset() builds a fresh Tape from the stored input string and sets the program counter to 0, the step count to 0 and the status to RUNNING. The instruction list, label table and step limit are left alone.

Parsing and validation:

The Reader checks the whole file before any Interpreter exists, so nothing runs after a validation error. It works line by line: it skips blank lines (which still count for line numbers), splits off an optional label: from the first word, splits the rest into tokens, and builds one Instruction. The command is converted with Command.valueOf, so lowercase or unknown commands fail. Each command checks its argument count, and symbols must be exactly one character. Labels must match [A-Za-z][A-Za-z0-9_]*, be unique, and be followed by an instruction.

A second pass after the loop checks that the program is not empty and that every GOTO and IF target exists. It has to be a second pass because forward jumps are allowed. Each instruction's source line is recorded in a parallel list so that an undefined label can be reported on the right line. Every error is raised as a ProgramException with the line number and reason, and the CLI prints its message.

Design Choices:<br>
- Tape as a growing list
- Labels kept by name
- Exceptions for validation errors
- Interpreter owns the input string

Where a change would go:<br>
- A new command touches the Command enum, the switch in Reader.readFile, and the switch in Interpreter.step.
- A changed execution rule (for example, how a step is counted) is in Interpreter.step.
- An extended validation rule is in Reader.readFile or its second pass.

AI assistance disclosure

Tool: Claude (Anthropic), used through the chat interface during development.<br>
Purpose: <br>
- explaining Java concepts (enums, ArrayList, HashMap, constructors, exceptions, switch)
- suggesting a class structure and build order
- giving hints and code review as I wrote each class
- suggesting code for some parts
- generating test programs
- drafts for different non-code areas

- Sample programs (unaryadd.txt, palincheck.txt, twosComplement.txt): I designed the algorithms while AI converted them to this simulator's format, fixed label typos and bugs (all-zeros case in twosComplement), and tested them. and.txt: written by me. <br>

Affected components:
- Command, Tape, Instruction, Status: written by me; AI explained concepts and reviewed my code.
- Interpreter: written by me with AI hints and review (limit/error ordering, guard check).
- Reader: I wrote the loop and command cases from an AI-given skeleton; AI supplied parseSymbol, the label-validation block, the second pass (undefined labels, empty program) and the colon-symbol fix.
- ProgramException, Instruction.toString: suggested by AI.
- CLI: AI supplied show() and the structure of load()/main(); I wrote the input and step-limit checks and the run/reset branches.
- ErrorTest, MachineTest: generated by AI; I ran them and checked the results.
- README, test_record.md, this document: first drafts by AI, edited by me.

I understand and can explain all submitted code, I ran all tests myself, and I will make the supervised modification without AI assistance.