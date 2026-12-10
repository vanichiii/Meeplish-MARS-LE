package mars.mips.instructions.customlangs;

import mars.mips.instructions.BasicInstruction;
import mars.mips.instructions.BasicInstructionFormat;
import mars.mips.instructions.CustomAssembly;
import mars.mips.instructions.SimulationCode;
import mars.mips.hardware.RegisterFile;
import mars.simulator.ProgramStatement;
import mars.simulator.exceptions.ProcessingException;

public class Meeplish extends mars.mips.instructions.CustomAssembly {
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
                "Add the values in registers $t2 and $t3 and store the result in register $t1",
                BasicInstructionFormat.R_FORMAT,
                "000000 sssss ttttt ddddd 00000 100000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        int sum = RegisterFile.getValue(operands[1]) + RegisterFile.getValue(operands[2]);
                        RegisterFile.updateRegister(operands[0], sum);
                    }
                }
        ));

        instructionList.add(new BasicInstruction("SUB $t1, $t2, $t3",
                "Subtract the value in register $t3 from the value in register $t2 and store the result in register $t1",
                BasicInstructionFormat.R_FORMAT,
                "000000 sssss ttttt ddddd 00000 100010",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        int difference = RegisterFile.getValue(operands[1]) - RegisterFile.getValue(operands[2]);
                        RegisterFile.updateRegister(operands[0], difference);
                    }
                }
        ));

        instructionList.add(new BasicInstruction("ADD IMMEDIATE $t1, $t2, immediate",
                "Add the value in register $t2 and a 16-bit immediate value and store the result in register $t1",
                BasicInstructionFormat.I_FORMAT,
                "001000 sssss ttttt iiiiiiiiiiiiiiii",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] operands = statement.getOperands();
                        int immediateValue = statement.getImmediate();
                        int sum = RegisterFile.getValue(operands[1]) + immediateValue;
                        RegisterFile.updateRegister(operands[0], sum);
                    }
                }
        ));

        instructionList.add(new BasicInstruction("MULTI $t1, $t2, $t3",
            "Multiply the value in registers $t2 and $t3, and store their product in $t1",
            BasicInstructionFormat.I_FORMAT,
            "000000 sssss ttttt ddddd 00000 100000",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int product = RegisterFile.getValue(operands[1]) * RegisterFile.getValue(operands[2]);
                    RegisterFile.updateRegister(operands[0], product);
                }
            }

        ));

        instructionList.add(new BasicInstruction("DIVIDE $t1, $t2, $t3",
            "Divide the value in register $t2 by the value in register $t3 and store the quotient in register $t1",
            BasicInstructionFormat.I_FORMAT,
            "000000 sssss ttttt ddddd 00000 100010",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int quotient = RegisterFile.getValue(operands[1]) / RegisterFile.getValue(operands[2]);
                    RegisterFile.updateRegister(operands[0], quotient);
                }
            }
        ));

        //DATA TRANSFERRING
        instructionList.add(new BasicInstruction("LOAD $t1, address",
            "Load the value from the specified memory address into register $t1",
            BasicInstructionFormat.I_FORMAT,
            "100011 sssss ttttt aaaaaaaaaaaaaaaa",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int address = statement.getImmediate();
                    int value = Memory.getValue(address);
                    RegisterFile.updateRegister(operands[0], value);
                }
            }
        ));

        instructionList.add(new BasicInstruction("STORE, $t1, address",
            "Stores the value from a memory address to register $t1",
            BasicInstructionFormat.I_FORMAT,
            "101011 sssss ttttt aaaaaaaaaaaaaaaa",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                   int[] operands = statement.getOperands();
                    int address = statement.getImmediate();
                    int value = Memory.getValue(address);
                    RegisterFile.updateRegister(operands[0], value);
                }

            }
        ));

        instructionList.add(new BasicInstruction("LOAD BYTE, $t1, address",
            "Loads a byte from a specific address to register $t1",
            BasicInstructionFormat.I_FORMAT,
            "100000 sssss ttttt aaaaaaaaaaaaaaaa",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int address = statement.getImmediate();
                    int value = Memory.getByte(address);
                    RegisterFile.updateRegister(operands[0], value);
                }
            }

        ));

        instructionList.add(new BasicInstruction("STORE BYTE, $t1, address",
            "Stores a byte from register $t1 to a specific address",
            BasicInstructionFormat.I_FORMAT,
            "101000 sssss ttttt aaaaaaaaaaaaaaaa",
            new SimulationCode() {
                public void simulate(ProgramStatement statement) throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int address = statement.getImmediate();
                    int value = RegisterFile.getValue(operands[0]);
                    Memory.setByte(address, value);
                }
            }
        ));
        
    }
    
}
