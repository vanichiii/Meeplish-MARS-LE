package mars.mips.instructions.customlangs;
import mars.simulator.*;
import mars.mips.hardware.*;
import mars.*;
import mars.util.*;
import mars.mips.instructions.*;
public class Meeplish extends CustomAssembly {
    @Override
    public String getName() {
        return "Meeplish";
    }

    @Override
    public String getDescription() {
        return "A custom assembly language for MIPS, designed for simplify MIPS for easy understanding and learning.";
    }

    @Override
    protected void populate() {
        // Add custom instructions to the instructionList here
        // Example: instructionList.add(new CustomInstruction());

        //ARITHMETIC BASED INSTRUCTIONS
        instructionList.add(new BasicInstruction("ADD $t1, $t2, $t3",
                "Meeplish syntax: ADD $t2 + $t3 -> $t1\n"
                + "Adds $t2 and $t3 and stores the result in $t1.",
                BasicInstructionFormat.R_FORMAT,
                "000000 sssss ttttt fffff 00000 100000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException
                  {
                     int[] operands = statement.getOperands();
                     int add1 = RegisterFile.getValue(operands[1]);
                     int add2 = RegisterFile.getValue(operands[2]);
                     int sum = add1 + add2;
                  // overflow on A+B detected when A and B have same sign and A+B has other sign.
                     if ((add1 >= 0 && add2 >= 0 && sum < 0)
                        || (add1 < 0 && add2 < 0 && sum >= 0))
                     {
                        throw new ProcessingException(statement,
                            "arithmetic overflow",Exceptions.ARITHMETIC_OVERFLOW_EXCEPTION);
                     }
                     RegisterFile.updateRegister(operands[0], sum);
                  }
                }
        ));

        instructionList.add(new BasicInstruction("SUB $t1, $t2, $t3",
                "Meeplish syntax: SUB $t2 - $t3 -> $t1\n"
                + "Subtracts $t3 from $t2 and stores the result in $t1.",
                BasicInstructionFormat.R_FORMAT,
                "000000 sssss ttttt fffff 00000 100010",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        
                        //obtains the values of the registers, found in separate indexes of the array.
                        int sub1 = RegisterFile.getValue(operands[1]);
                        int sub2 = RegisterFile.getValue(operands[2]);
                        int difference = sub1 - sub2;
                        
                        if ((sub1 >= 0 && sub2 < 0 && difference < 0)
                        || (sub1 < 0 && sub2 >= 0 && difference >= 0))
                     {
                        throw new ProcessingException(statement,
                            "arithmetic overflow",Exceptions.ARITHMETIC_OVERFLOW_EXCEPTION);
                     }
                     RegisterFile.updateRegister(operands[0], difference);
                  }
                }
        ));

        instructionList.add(new BasicInstruction("ADD_IMMEDIATE $t1, $t2, immediate",
                "Meeplish syntax: ADD_IMMEDIATE $t2 + immediate -> $t1\n"
                + "Adds an immediate value to $t2 and stores the result in $t1.",
                BasicInstructionFormat.I_FORMAT,
                "001000 sssss fffff tttttttttttttttt",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                       
                        //obtains the value of the source register (which is in index 1 of the example string)
                        int sourceValue = RegisterFile.getValue(operands[1]);
                      
                        /*obtains the immediate value (which is in index 2 of the example string)
                        and performs a sign extension to ensure it is treated as a signed 32-bit value*/
                        int immediate = operands[2] << 16 >> 16;
                        
                        int sum = sourceValue + immediate;
                        if ((sourceValue >= 0 && immediate >= 0 && sum < 0)
                        || (sourceValue < 0 && immediate < 0 && sum >= 0))
                     {
                        throw new ProcessingException(statement,
                            "arithmetic overflow",Exceptions.ARITHMETIC_OVERFLOW_EXCEPTION);
                     }
                        RegisterFile.updateRegister(operands[0], sum);
                    }
                }
        ));

        instructionList.add(new BasicInstruction("MULTI $t1, $t2",
            "Meeplish syntax: MULTI $t1 * $t2\n"
            + "Multiplies two registers and stores the result in HI and LO.",
            BasicInstructionFormat.R_FORMAT,
            "000000 fffff sssss 00000 00000 100000",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int left = RegisterFile.getValue(operands[0]);
                    int right = RegisterFile.getValue(operands[1]);
                    long product = (long) left * (long) right;

                    //Register 33 is HI.
                     RegisterFile.updateRegister(33, (int) (product >> 32));

                    // Register 34 is LO.
                    RegisterFile.updateRegister(34, (int) product);
                }
            }

        ));

        instructionList.add(new BasicInstruction("DIV $t1, $t2",
            "Meeplish syntax: DIV $t1 / $t2\n"
            + "Divides $t1 by $t2 and stores the result in HI and LO.",
            BasicInstructionFormat.R_FORMAT,
            "000000 sssss ttttt fffff 00000 100010",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int dividend = RegisterFile.getValue(operands[0]);
                    int divisor = RegisterFile.getValue(operands[1]);
                   
                    if (divisor == 0) {
                        throw new ProcessingException(statement,
                            "division by zero");
                    }

                    long quotient = (long) dividend / (long) divisor;
                    long remainder = (long) dividend % (long) divisor;
                    
                    
                    //Register 33 is HI.
                     RegisterFile.updateRegister(33, (int) (remainder >> 32));

                    // Register 34 is LO.
                    RegisterFile.updateRegister(34, (int) quotient);
                }
            }
        ));

        //DATA TRANSFERRING
        instructionList.add(new BasicInstruction("LOAD_I $t1, immediate",
            "Meeplish syntax: LOAD_I immediate -> $t1\n"
            + "Loads an immediate value into $t1.",
            BasicInstructionFormat.I_FORMAT,
            "100011 00000 ttttt tttttttttttttttt",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int immediate = operands[1] << 16 >> 16;                    
                    RegisterFile.updateRegister(operands[0], immediate);
                }
            }
        ));

        instructionList.add(new BasicInstruction("LOAD_W $t1, -100($t2)",
            "Meeplish syntax: LOAD_W address -> $t1\n"
            + "Loads a word from memory into $t1.",
            BasicInstructionFormat.I_FORMAT,
            "100011 sssss ttttt tttttttttttttttt",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    /*obtains the immediate value (which is in index 2 of the example string)
                    and performs a sign extension to ensure it is treated as a signed 32-bit value*/
                    int destination = operands[0];
                    int offset = operands[1] << 16 >> 16;
                    int baseAddress =
                    RegisterFile.getValue(operands[2]);

                    int effectiveAddress = baseAddress + offset;
                    
                    try {
                    int value =
                        Globals.memory.getWord(effectiveAddress);

                    RegisterFile.updateRegister(
                        destination,
                        value
                    );
                    } catch (AddressErrorException e) {
                    throw new ProcessingException(statement, e);
                    }
                }
            }
        ));

        instructionList.add(new BasicInstruction("LOAD_BYTE $t1, 0($t2)",
            "Meeplish syntax: LOAD_BYTE address -> $t1\n"
            + "Loads a byte from memory into $t1.",
            BasicInstructionFormat.I_FORMAT,
            "100000 sssss ttttt ssssssssssssssss",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int offset = operands[1] << 16 >> 16;
                    int baseAddress = RegisterFile.getValue(operands[2]);
                    int effectiveAddress = baseAddress + offset;

                    try {
                        int value = Globals.memory.getByte(effectiveAddress);
                        // Sign-extend 8 bits to 32 bits.
                        value = value << 24 >> 24;
                        RegisterFile.updateRegister(destination, value);
                    } catch (AddressErrorException e) {
                        throw new ProcessingException(statement, e);
                    }
                }
            }

        ));

        instructionList.add(new BasicInstruction("STORE $t1, 0($t2)",
            "Meeplish syntax: STORE $t1 -> address\n"
            + "Stores the word in $t1 into memory.",
            BasicInstructionFormat.I_FORMAT,
            "101011 sssss ttttt ssssssssssssssss",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                   int[] operands = statement.getOperands();
                   int value = RegisterFile.getValue(operands[0]);
                   int offset = operands[1] << 16 >> 16;
                   int baseAddress = RegisterFile.getValue(operands[2]);
                   int effectiveAddress = baseAddress + offset;

                    try {
                        Globals.memory.setWord(effectiveAddress, value);
                    } catch (AddressErrorException e) {
                        throw new ProcessingException(statement, e);
                    }
             }

            }
        ));

        instructionList.add(new BasicInstruction("STORE_BYTE $t1, 0($t2)",
            "Meeplish syntax: STORE_BYTE $t1 -> address\n"
            + "Stores the lowest byte from $t1 into memory.",
            BasicInstructionFormat.I_FORMAT,
            "101000 sssss ttttt aaaaaaaaaaaaaaaa",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int value = RegisterFile.getValue(operands[0]);
                    int offset = operands[1] << 16 >> 16;
                    int baseAddress = RegisterFile.getValue(operands[2]);
                    int effectiveAddress = baseAddress + offset;
                    
                    try {
                        Globals.memory.setByte(effectiveAddress,value & 0xFF);
                    } catch (AddressErrorException e) {
                        throw new ProcessingException(statement, e);
                    }
                }
            }
        ));

        /**LOGICAL OPERATIONS**/
        instructionList.add(new BasicInstruction("AND $t1, $t2, $t3",
            "Meeplish syntax: AND $t2 && $t3 -> $t1\n"
            + "Performs bitwise AND.",
            BasicInstructionFormat.R_FORMAT,
            "000000 sssss ttttt fffff 00000 100100",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source1 = RegisterFile.getValue(operands[1]);
                    int source2 = RegisterFile.getValue(operands[2]);
                    int result = source1 & source2;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));
        
        instructionList.add(new BasicInstruction("OR $t1, $t2, $t3",
            "Meeplish syntax: OR $t2 || $t3 -> $t1\n"
            + "Performs bitwise OR.",
            BasicInstructionFormat.R_FORMAT,
            "000000 sssss ttttt ddddd 00000 100101",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source1 = RegisterFile.getValue(operands[1]);
                    int source2 = RegisterFile.getValue(operands[2]);
                    int result = source1 | source2;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));
        
        instructionList.add(new BasicInstruction("XOR $t1, $t2, $t3",
        "Meeplish syntax: XOR $t2 xx $t3 -> $t1\n"
        + "Performs bitwise XOR.",
            BasicInstructionFormat.R_FORMAT,
            "000000 sssss ttttt ddddd 00000 100110",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source1 = RegisterFile.getValue(operands[1]);
                    int source2 = RegisterFile.getValue(operands[2]);
                    int result = source1 ^ source2;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));
        
        instructionList.add(new BasicInstruction("NOR $t1, $t2, $t3",
            "Meeplish syntax: NOR !($t2 || $t3) -> $t1\n"
            + "Performs bitwise NOR.",
            BasicInstructionFormat.R_FORMAT,
            "000000 sssss ttttt fffff 00000 100111",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source1 = RegisterFile.getValue(operands[1]);
                    int source2 = RegisterFile.getValue(operands[2]);
                    int result = ~(source1 | source2);
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));

        instructionList.add(new BasicInstruction("ANDI $t1, $t2, immediate",
            "Meeplish syntax: ANDI $t2 && immediate -> $t1\n"
            + "Performs bitwise AND with an immediate value.",
            BasicInstructionFormat.I_FORMAT,
            "001100 sssss ttttt iiiiiiiiiiiiiiii",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source = RegisterFile.getValue(operands[1]);
                    int immediate = operands[2];
                    int result = source & immediate;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));
        
        instructionList.add(new BasicInstruction("ORI $t1, $t2, immediate",
            "Meeplish syntax: ORI $t2 || immediate -> $t1\n"
            + "Performs bitwise OR with an immediate value.",
            BasicInstructionFormat.I_FORMAT,
            "001101 sssss ttttt iiiiiiiiiiiiiiii",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source = RegisterFile.getValue(operands[1]);
                    int immediate = operands[2];
                    int result = source | immediate;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));

        instructionList.add(new BasicInstruction("XORI $t1, $t2, immediate",
            "Meeplish syntax: XORI $t2 xx immediate -> $t1\n"
            + "Performs bitwise XOR with an immediate value.",
            BasicInstructionFormat.I_FORMAT,
            "001110 sssss ttttt iiiiiiiiiiiiiiii",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source = RegisterFile.getValue(operands[1]);
                    int immediate = operands[2];
                    int result = source ^ immediate;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));

        instructionList.add(new BasicInstruction("SLTI $t1, $t2, immediate",
            "Meeplish syntax: SLTI $t2 < immediate -> $t1\n"
            + "Sets $t1 to 1 if $t2 is less than the immediate value.",
            BasicInstructionFormat.I_FORMAT,
            "001010 sssss ttttt iiiiiiiiiiiiiiii",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source = RegisterFile.getValue(operands[1]);
                    int immediate = operands[2];
                    int result = (source < immediate) ? 1 : 0;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));

        instructionList.add(new BasicInstruction("SLTIU, $t2 < imm -> $t1",
            "Sets $t1 to 1 if $t2 is less than the immediate value (unsigned comparison), otherwise sets $t1 to 0",
            BasicInstructionFormat.I_FORMAT,
            "001011 sssss ttttt iiiiiiiiiiiiiiii",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source = RegisterFile.getValue(operands[1]);
                    int immediate = operands[2];
                    int result = (Integer.compareUnsigned(source, immediate) < 0) ? 1 : 0;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));

        instructionList.add(new BasicInstruction("LEFT_SHIFT $t1, $t2, shamt",
            "Meeplish syntax: LEFT_SHIFT $t2 << shamt -> $t1\n"
            + "Performs a logical left shift.",
            BasicInstructionFormat.R_FORMAT,
            "000000 sssss ttttt fffff 00000 000000",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source = RegisterFile.getValue(operands[1]);
                    int shiftAmount = operands[2];
                    int result = source << shiftAmount;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));

        instructionList.add(new BasicInstruction("RIGHT_SHIFT $t1, $t2, shamt",
            "Meeplish syntax: RIGHT_SHIFT $t2 >> shamt -> $t1\n"
            + "Performs a logical right shift.",
            BasicInstructionFormat.R_FORMAT,
            "000000 sssss ttttt fffff 00000 000010",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source = RegisterFile.getValue(operands[1]);
                    int shiftAmount = operands[2];
                    int result = source >>> shiftAmount;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));

        instructionList.add(new BasicInstruction("ARITH_RIGHT_SHIFT $t1, $t2, shamt",
            "Meeplish syntax: ARITH_RIGHT_SHIFT $t2 >>> shamt -> $t1\n"
            + "Performs an arithmetic right shift.",
            BasicInstructionFormat.R_FORMAT,
            "000000 sssss ttttt fffff 00000 000011",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source = RegisterFile.getValue(operands[1]);
                    int shiftAmount = operands[2];
                    int result = source >> shiftAmount;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));

        //COMPARISON INSTRUCTIONS
        instructionList.add(new BasicInstruction("COMPARE $t1, $t2, $t3",
            "Meeplish syntax: COMPARE $t2 == $t3 -> $t1\n"
            + "Sets $t1 to 1 if $t2 and $t3 are equal; otherwise sets it to 0.",
            BasicInstructionFormat.R_FORMAT,
            "000000 sssss ttttt fffff 00000 000100",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source = RegisterFile.getValue(operands[1]);
                    int target = RegisterFile.getValue(operands[2]);
                    int result = (source == target) ? 1 : 0;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));

        instructionList.add(new BasicInstruction ("COMPARE_IMMEDIATE $t1, $t2, immediate",
            "Meeplish syntax: COMPARE_IMMEDIATE $t2 == immediate -> $t1\n"
            + "Compares a register with an immediate value.",
            BasicInstructionFormat.I_FORMAT,
            "000000 sssss ttttt iiiiiiii iiiiiiii",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int destination = operands[0];
                    int source = RegisterFile.getValue(operands[1]);
                    int immediate = operands[2];
                    int result = (source == immediate) ? 1 : 0;
                    RegisterFile.updateRegister(destination, result);
                }
            }
        ));

        //CONDITIONAL BRANCHES
        instructionList.add(new BasicInstruction("BRANCH_IF_EQUAL $t1, $t2, offset",
            "Meeplish syntax: BRANCH_IF_EQUAL $t1 == $t2 -> label\n"
            + "Branches when the two registers are equal.",
            BasicInstructionFormat.I_BRANCH_FORMAT,
            "000000 sssss ttttt oooooooo oooooooo",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int source = RegisterFile.getValue(operands[0]);
                    int target = RegisterFile.getValue(operands[1]);
                    int offset = operands[2];
                    if (source == target) {
                        Globals.instructionSet.processBranch(offset);
                    }
                }
            }
        ));

        instructionList.add(new BasicInstruction("BRANCH_IF_NOT_EQUAL $t1, $t2, offset",
            "Meeplish syntax: BRANCH_IF_NOT_EQUAL $t1 != $t2 -> label\n"
            + "Branches when the two registers are different.",
            BasicInstructionFormat.I_BRANCH_FORMAT,
            "000000 sssss ttttt oooooooo oooooooo",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int source = RegisterFile.getValue(operands[0]);
                    int target = RegisterFile.getValue(operands[1]);
                    int offset = operands[2];
                    if (source != target) {
                        Globals.instructionSet.processBranch(offset);
                    }
                }
            }
        ));

        /**Jump and Link */
        instructionList.add(new BasicInstruction("JUMP_AND_LINK address",
            "Meeplish syntax: JUMP_AND_LINK address\n"
            + "Jumps to an address and saves the return address in $ra.",
            BasicInstructionFormat.J_FORMAT,
            "000011 ffffffffffffffffffffffffff",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int address = RegisterFile.getValue(operands[0]);
                    //saves into $ra (num 31)
                    RegisterFile.updateRegister(31, operands[0] + 4);
                    Globals.instructionSet.processJump(address);
                }
            }
        ));

        instructionList.add(new BasicInstruction("JUMP address",
            "Meeplish syntax: JUMP address\n"
            + "Jumps to the specified address.",
            BasicInstructionFormat.J_FORMAT,
            "000011 aaaaaaaaaaaaaaaaaaaaaaaa",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int address = operands[0];
                    Globals.instructionSet.processJump(address);
                }
            }
        ));

            instructionList.add(new BasicInstruction("JUMP_REGISTER $t1",
            "Meeplish syntax: JUMP_REGISTER $t1\n"
            + "Jumps to the address stored in $t1.",
            BasicInstructionFormat.R_FORMAT,
            "000000 sssss 00000 00000 00000 001000",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int address = RegisterFile.getValue(operands[0]);
                    Globals.instructionSet.processJump(address);
                }
            }
        ));
        


    }
    
}
