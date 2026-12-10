package MEEPLISH-IMPLEMENTATION;

public class Meeplish implements mars.mips.instructions.CustomAssembly {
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
        "))

        instructionList.add(new BasicInstruction(""))
    }
    
}
