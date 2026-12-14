package mars.assembler;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MeeplishPreprocessor {

    private MeeplishPreprocessor() {
    }

    public static String translate(String originalLine) {
        String line = originalLine.trim();

        if (line.isEmpty() || line.startsWith("#")) {
            return originalLine;
        }

        // Preserve labels and directives
        if (line.endsWith(":") || line.startsWith(".")) {
            return originalLine;
        }

        // LOAD_I 13 -> $t1
        Pattern loadI = Pattern.compile(
            "^LOAD_I\\s+(.+?)\\s*->\\s*(\\$\\w+)$"
        );

        Matcher loadIMatcher = loadI.matcher(line);

        if (loadIMatcher.matches()) {
            String immediate = loadIMatcher.group(1);
            String destination = loadIMatcher.group(2);
            return "LOAD_I "
                + destination
                + ", $zero, "
                + immediate;
        }

        // ADD $t2 + $t3 -> $t1
        Pattern registerInstruction = Pattern.compile(
            "^(ADD|SUB|AND|OR|XOR|NOR)\\s+"
          + "(\\$\\w+)\\s*[+\\-&|x]+\\s*(\\$\\w+)"
          + "\\s*->\\s*(\\$\\w+)$"
        );

        Matcher registerMatcher = registerInstruction.matcher(line);

        if (registerMatcher.matches()) {
            String instruction = registerMatcher.group(1);
            String leftRegister = registerMatcher.group(2);
            String rightRegister = registerMatcher.group(3);
            String destination = registerMatcher.group(4);

            return instruction + " "
                + destination + ", "
                + leftRegister + ", "
                + rightRegister;
        }

        // ADD_IMMEDIATE $t2 + 13 -> $t1
        Pattern immediateInstruction = Pattern.compile(
            "^(ADD_IMMEDIATE|ANDI|ORI|XORI|SLTI|SLTIU)\\s+"
          + "(\\$\\w+)\\s*[+&|]+\\s*(-?\\w+)"
          + "\\s*->\\s*(\\$\\w+)$"
        );

        Matcher immediateMatcher = immediateInstruction.matcher(line);

        if (immediateMatcher.matches()) {
            String instruction = immediateMatcher.group(1);
            String sourceRegister = immediateMatcher.group(2);
            String immediate = immediateMatcher.group(3);
            String destination = immediateMatcher.group(4);

            if (instruction.equals("ADD_IMMEDIATE")) {
                instruction = "ADDI";
            }

            return instruction + " "
                + destination + ", "
                + sourceRegister + ", "
                + immediate;
        }

        // LOAD_W -100($t2) -> $t1
        Pattern loadWord = Pattern.compile(
            "^LOAD_W\\s+(.+?)\\s*->\\s*(\\$\\w+)$"
        );

        Matcher loadWordMatcher = loadWord.matcher(line);

        if (loadWordMatcher.matches()) {
            String address = loadWordMatcher.group(1);
            String destination = loadWordMatcher.group(2);

            return "LOAD_W " + destination + ", " + address;
        }

        // LOAD_BYTE address -> $t1
        Pattern loadByte = Pattern.compile(
            "^LOAD_BYTE\\s+(.+?)\\s*->\\s*(\\$\\w+)$"
        );

        Matcher loadByteMatcher = loadByte.matcher(line);

        if (loadByteMatcher.matches()) {
            String address = loadByteMatcher.group(1);
            String destination = loadByteMatcher.group(2);

            return "LOAD_BYTE " + destination + ", " + address;
        }

        // STORE $t1 -> address
        Pattern store = Pattern.compile(
            "^STORE\\s+(\\$\\w+)\\s*->\\s*(.+)$"
        );

        Matcher storeMatcher = store.matcher(line);

        if (storeMatcher.matches()) {
            String source = storeMatcher.group(1);
            String address = storeMatcher.group(2);

            return "STORE " + source + ", " + address;
        }

        // STORE_BYTE $t1 -> address
        Pattern storeByte = Pattern.compile(
            "^STORE_BYTE\\s+(\\$\\w+)\\s*->\\s*(.+)$"
        );

        Matcher storeByteMatcher = storeByte.matcher(line);

        if (storeByteMatcher.matches()) {
            String source = storeByteMatcher.group(1);
            String address = storeByteMatcher.group(2);

            return "STORE_BYTE " + source + ", " + address;
        }

        // BRANCH_IF_EQUAL $t1 == $t2 -> label
        Pattern branchEqual = Pattern.compile(
            "^BRANCH_IF_EQUAL\\s+"
          + "(\\$\\w+)\\s*==\\s*(\\$\\w+)"
          + "\\s*->\\s*(\\w+)$"
        );

        Matcher branchEqualMatcher = branchEqual.matcher(line);

        if (branchEqualMatcher.matches()) {
            return "BRANCH_IF_EQUAL "
                + branchEqualMatcher.group(1) + ", "
                + branchEqualMatcher.group(2) + ", "
                + branchEqualMatcher.group(3);
        }

        // BRANCH_IF_NOT_EQUAL $t1 != $t2 -> label
        Pattern branchNotEqual = Pattern.compile(
            "^BRANCH_IF_NOT_EQUAL\\s+"
          + "(\\$\\w+)\\s*!=\\s*(\\$\\w+)"
          + "\\s*->\\s*(\\w+)$"
        );

        Matcher branchNotEqualMatcher = branchNotEqual.matcher(line);

        if (branchNotEqualMatcher.matches()) {
            return "BRANCH_IF_NOT_EQUAL "
                + branchNotEqualMatcher.group(1) + ", "
                + branchNotEqualMatcher.group(2) + ", "
                + branchNotEqualMatcher.group(3);
        }

        // JUMP label
        Pattern jump = Pattern.compile("^JUMP\\s+(\\w+)$");
        Matcher jumpMatcher = jump.matcher(line);

        if (jumpMatcher.matches()) {
            return "JUMP " + jumpMatcher.group(1);
        }

        return originalLine;
    }
}
