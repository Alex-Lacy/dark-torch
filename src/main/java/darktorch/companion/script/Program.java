package darktorch.companion.script;

import java.util.ArrayList;
import java.util.List;

/** One compiled function: instructions of three numbers each (what, and two operands), and what they refer to. */
final class Program {
    static final int CONST = 0, NIL = 1, TRUE = 2, FALSE = 3, POP = 4, GET_LOCAL = 5, SET_LOCAL = 6, NEW_LOCAL = 7, GET_UP = 8, SET_UP = 9, GET_GLOBAL = 10, SET_GLOBAL = 11,
            INDEX = 12, SET_INDEX = 13, SELF = 14, JUMP = 15, JUMP_IF_NOT = 16, AND = 17, OR = 18, CLOSURE = 19, MARK = 20, CALL = 21, RETURN = 22, ADJUST = 23, NEW_TABLE = 24, APPEND = 25,
            FIELD = 26, FOR_CHECK = 27, FOR_STEP = 28, FOR_EACH = 29, NOT = 30, MINUS = 31, LENGTH = 32,
            ADD = 40, SUB = 41, MUL = 42, DIV = 43, MOD = 44, POW = 45, IDIV = 46, CONCAT = 47, EQ = 48, NE = 49, LT = 50, LE = 51, GT = 52, GE = 53;

    final String name;
    final List<Object> constants = new ArrayList<>();
    final List<Program> inner = new ArrayList<>();
    /** Where each variable it borrows from outside comes from: a slot of the function round it, or (as -1 - n) one of that one's own borrowed ones. */
    final List<Integer> borrowed = new ArrayList<>();
    int params, slots;
    private int[] code = new int[48];
    private int[] lines = new int[16];
    int length;

    Program(String name) {
        this.name = name;
    }

    int emit(int op, int a, int b, int line) {
        if (length * 3 + 3 > code.length) code = java.util.Arrays.copyOf(code, code.length * 2);
        if (length >= lines.length) lines = java.util.Arrays.copyOf(lines, lines.length * 2);
        code[length * 3] = op;
        code[length * 3 + 1] = a;
        code[length * 3 + 2] = b;
        lines[length] = line;
        return length++;
    }

    void aim(int at, int target) {
        code[at * 3 + 1] = target;
    }

    void aimSecond(int at, int target) {
        code[at * 3 + 2] = target;
    }

    int op(int pc) { return code[pc * 3]; }
    int a(int pc) { return code[pc * 3 + 1]; }
    int b(int pc) { return code[pc * 3 + 2]; }
    int line(int pc) { return lines[pc]; }

    int constant(Object o) {
        int i = constants.indexOf(o);
        if (i >= 0) return i;
        constants.add(o);
        return constants.size() - 1;
    }
}
