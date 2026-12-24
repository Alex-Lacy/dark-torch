package darktorch.companion.script;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * Runs one script, a few steps at a time and never on a thread of its own. It can reach nothing but plain sums and
 * words, and the abilities it is given: when it uses one it waits, for as many ticks as that takes, and is then handed
 * what really happened. What it may use of time, memory and depth is counted, and going over stops it.
 */
public final class Vm {
    /** Steps it may take between one ability and the next, and how much it may keep. */
    static final int MOST_STEPS = 3_000_000, MOST_KEPT = 50_000, LONGEST_STRING = 10_000, DEEPEST = 80, MOST_STACK = 5_000;

    /** Something built in that answers at once. */
    interface Native {
        Object[] call(Vm vm, Object[] args);
    }

    /** Something it does in the world. */
    public interface Ability {
        /** Asked each tick until it answers. Null means not yet. */
        Object @Nullable [] poll();
    }

    /** What starts an ability. May throw a {@link ScriptError} for a call that makes no sense. */
    public interface Hands {
        Ability begin(String ability, Object[] args);
    }

    public enum State { GOING, DONE, FAILED }

    private record Asked(String name) {}

    static final class Cell {
        Object v;

        Cell(Object v) {
            this.v = v;
        }
    }

    record Closure(Program program, Cell[] ups) {}

    private static final class Frame {
        final Closure f;
        final Cell[] slots;
        /** Where its own part of the stack begins, how many marks were set when it began, and how many values are wanted of it. */
        final int base, marks, want;
        int pc;

        Frame(Closure f, int base, int marks, int want) {
            this.f = f;
            this.base = base;
            this.marks = marks;
            this.want = want;
            slots = new Cell[f.program.slots];
        }
    }

    private final Table globals = new Table();
    private final Hands hands;
    private final List<Object> stack = new ArrayList<>();
    private final List<Integer> marks = new ArrayList<>();
    private final List<Frame> frames = new ArrayList<>();
    private @Nullable Ability waiting;
    private String doing = "";
    private int waitingWants, steps, kept, uses;
    private State state = State.GOING;
    private String error = "";
    private Object[] result = {};
    private final int mostUses;

    /** Throws a {@link ScriptError} if the script can't be read, or has no function run. */
    public Vm(String source, java.util.Collection<String> abilities, Hands hands, Map<String, Object> settings, int mostUses) {
        this.hands = hands;
        this.mostUses = mostUses;
        Library.into(globals);
        for (String a : abilities) globals.set(a, new Asked(a));
        finish(Library.PRELUDE);
        ((Table) globals.get("table")).set("sort", globals.get("sort_list"));
        finish(Compiler.compile(source));
        if (!(globals.get("run") instanceof Closure run)) throw new ScriptError("the script has no function run(args)");
        Table args = new Table();
        settings.forEach(args::set);
        steps = 0;
        marks.add(0);
        stack.add(run);
        stack.add(args);
        call(-1);
    }

    /** Runs the outer part of a script, which only defines functions and may not touch the world. */
    private void finish(Program p) {
        frames.add(new Frame(new Closure(p, new Cell[0]), 0, 0, 0));
        while (!frames.isEmpty()) {
            if (++steps > 20_000) throw new ScriptError("the part outside run() goes on too long; only define functions there");
            step();
            if (waiting != null) throw new ScriptError("'" + doing + "' was used outside run(); put all the work inside run(args)");
        }
        stack.clear();
        marks.clear();
    }

    public State state() { return state; }
    public String error() { return error; }
    /** What it is in the middle of, or nothing. */
    public String doing() { return waiting == null ? "" : doing; }
    public int uses() { return uses; }

    /** What run() gave back, as words. */
    public String result() {
        return result.length == 0 || result[0] == null ? "" : Library.text(result[0]);
    }

    /** One tick's worth: at most this many steps, stopping sooner if it has to wait. */
    public State run(int most) {
        if (state != State.GOING) return state;
        int line = 0;
        try {
            for (int i = 0; i < most; i++) {
                if (waiting != null) {
                    line = line();
                    Object[] out = waiting.poll();
                    if (out == null) return state;
                    waiting = null;
                    steps = 0;
                    give(out, waitingWants);
                }
                if (frames.isEmpty()) {
                    result = stack.toArray();
                    return state = State.DONE;
                }
                line = line();
                if (++steps > MOST_STEPS) throw new ScriptError("stopped: it looped too long without doing anything; go through fewer things, or compare each with only a sample of the others");
                step();
            }
        } catch (ScriptError e) {
            error = e.getMessage().startsWith("line ") || line == 0 ? e.getMessage() : "line " + line + ": " + e.getMessage();
            return state = State.FAILED;
        }
        return state;
    }

    private int line() {
        for (int i = frames.size() - 1; i >= 0; i--) {
            Frame f = frames.get(i);
            if (f.pc < f.f.program.length) return f.f.program.line(f.pc);
        }
        return 0;
    }

    // ---- the stack ----

    void keep(int n) {
        if ((kept += n) > MOST_KEPT) throw new ScriptError("stopped: it keeps too much in its tables");
    }

    private void push(Object o) {
        if (stack.size() >= MOST_STACK) throw new ScriptError("stopped: too much going on at once");
        stack.add(o);
    }

    private Object pop() {
        return stack.removeLast();
    }

    /** Leaves exactly this many values above a point, or all of them for -1. */
    private void adjust(int from, int want) {
        if (want < 0) return;
        while (stack.size() > from + want) stack.removeLast();
        while (stack.size() < from + want) push(null);
    }

    private void give(Object[] values, int want) {
        int from = stack.size();
        for (Object v : values) push(v);
        adjust(from, want);
    }

    private void call(int want) {
        int from = marks.removeLast();
        Object f = stack.get(from);
        Object[] args = stack.subList(from + 1, stack.size()).toArray();
        while (stack.size() > from) stack.removeLast();
        switch (f) {
            case Closure c -> {
                if (frames.size() >= DEEPEST) throw new ScriptError("stopped: functions calling each other too deeply");
                Frame frame = new Frame(c, from, marks.size(), want);
                for (int i = 0; i < c.program.params; i++) frame.slots[i] = new Cell(i < args.length ? args[i] : null);
                frames.add(frame);
            }
            case Native n -> give(n.call(this, args), want);
            case Asked a -> {
                if (++uses > mostUses) throw new ScriptError("stopped: it used its abilities more than " + mostUses + " times");
                doing = a.name;
                waitingWants = want;
                waiting = hands.begin(a.name, args);
            }
            case null -> throw new ScriptError("tried to call something that is nil");
            default -> throw new ScriptError("tried to call " + Library.kind(f) + ", which isn't a function");
        }
    }

    // ---- one instruction ----

    private void step() {
        Frame f = frames.getLast();
        Program p = f.f.program;
        int pc = f.pc++, a = p.a(pc), b = p.b(pc);
        switch (p.op(pc)) {
            case Program.CONST -> push(p.constants.get(a));
            case Program.NIL -> push(null);
            case Program.TRUE -> push(true);
            case Program.FALSE -> push(false);
            case Program.POP -> pop();
            case Program.GET_LOCAL -> push(f.slots[a].v);
            case Program.SET_LOCAL -> f.slots[a].v = pop();
            case Program.NEW_LOCAL -> f.slots[a] = new Cell(pop());
            case Program.GET_UP -> push(f.f.ups[a].v);
            case Program.SET_UP -> f.f.ups[a].v = pop();
            case Program.GET_GLOBAL -> {
                Object name = p.constants.get(a), v = globals.get(name);
                if (v == null) throw new ScriptError("there is nothing called '" + name + "' here; use only the listed abilities, plain Lua, and names you have given a value");
                push(v);
            }
            case Program.SET_GLOBAL -> {
                Object v = pop();
                keep(1);
                // A name set to nil is still a name: false stands in for it, and tests the same.
                globals.set(p.constants.get(a), v == null ? false : v);
            }
            case Program.INDEX -> {
                Object key = pop();
                push(index(pop(), key));
            }
            case Program.SET_INDEX -> {
                Object v = pop();
                int at = stack.size() - a - 2;
                Object t = stack.get(at), key = stack.get(at + 1);
                stack.subList(at, at + 2).clear();
                if (!(t instanceof Table table)) throw new ScriptError("tried to set a field of " + Library.kind(t));
                if (table.library != null) throw new ScriptError("'" + table.library + "' can't be changed");
                put(table, key, v);
            }
            case Program.SELF -> {
                Object self = pop(), name = p.constants.get(a);
                push(index(self instanceof String ? globals.get("string") : self, name));
                push(self);
            }
            case Program.JUMP -> f.pc = a;
            case Program.JUMP_IF_NOT -> {
                if (!truth(pop())) f.pc = a;
            }
            case Program.AND -> {
                if (truth(stack.getLast())) pop();
                else f.pc = a;
            }
            case Program.OR -> {
                if (truth(stack.getLast())) f.pc = a;
                else pop();
            }
            case Program.CLOSURE -> {
                Program inner = p.inner.get(a);
                Cell[] ups = new Cell[inner.borrowed.size()];
                for (int i = 0; i < ups.length; i++) {
                    int from = inner.borrowed.get(i);
                    ups[i] = from >= 0 ? f.slots[from] : f.f.ups[-1 - from];
                }
                push(new Closure(inner, ups));
            }
            // A call's mark goes under the function, which is already there.
            case Program.MARK -> marks.add(stack.size() - a);
            case Program.CALL -> call(a);
            case Program.RETURN -> {
                int from = marks.removeLast();
                List<Object> out = new ArrayList<>(stack.subList(from, stack.size()));
                while (stack.size() > f.base) stack.removeLast();
                while (marks.size() > f.marks) marks.removeLast();
                frames.removeLast();
                give(out.toArray(), f.want);
            }
            case Program.ADJUST -> adjust(marks.removeLast(), a);
            case Program.NEW_TABLE -> {
                keep(1);
                push(new Table());
            }
            case Program.APPEND -> {
                int from = marks.removeLast();
                Table t = (Table) stack.get(from - 1);
                int place = a;
                for (Object v : stack.subList(from, stack.size()).toArray()) put(t, (double) place++, v);
                while (stack.size() > from) stack.removeLast();
            }
            case Program.FIELD -> {
                Object v = pop(), key = pop();
                put((Table) stack.getLast(), key, v);
            }
            case Program.FOR_CHECK -> {
                double i = number(f.slots[b].v, "'for' to start at"), last = number(f.slots[b + 1].v, "'for' to end at"), by = number(f.slots[b + 2].v, "'for' to step by");
                if (by == 0) throw new ScriptError("'for' can't step by 0");
                if (by > 0 ? i > last : i < last) f.pc = a;
                else f.slots[b + 3] = new Cell(i);
            }
            case Program.FOR_STEP -> {
                f.slots[b].v = (double) f.slots[b].v + (double) f.slots[b + 2].v;
                f.pc = a;
            }
            case Program.FOR_EACH -> {
                Object first = f.slots[b + 3].v;
                if (first == null) f.pc = a;
                else f.slots[b + 2].v = first;
            }
            case Program.NOT -> push(!truth(pop()));
            case Program.MINUS -> push(-number(pop(), "'-' to be used on"));
            case Program.LENGTH -> {
                Object o = pop();
                push(switch (o) {
                    case Table t -> (double) t.length();
                    case String s -> (double) s.length();
                    case null, default -> throw new ScriptError("tried to take the length of " + Library.kind(o));
                });
            }
            default -> {
                Object right = pop(), left = pop();
                push(sum(p.op(pc), left, right));
            }
        }
    }

    private void put(Table t, Object key, Object value) {
        int before = t.size();
        t.set(key, value);
        if (t.size() > before) keep(1);
    }

    private static Object index(Object from, Object key) {
        if (from instanceof Table t) {
            Object v = t.get(key);
            if (v == null && t.library != null) throw new ScriptError("there is no " + t.library + "." + key + " here" + (t.library.equals("string") ? "; there are also starts_with(s, x), ends_with(s, x) and contains(s, x)" : ""));
            return v;
        }
        if (from instanceof String) throw new ScriptError("tried to read '" + Library.text(key) + "' of the string \"" + from + "\"");
        throw new ScriptError("tried to read '" + Library.text(key) + "' of " + Library.kind(from));
    }

    static boolean truth(Object o) {
        return o != null && !Boolean.FALSE.equals(o);
    }

    static double number(Object o, String what) {
        if (o instanceof Double d) return d;
        throw new ScriptError("expected a number for " + what + ", but it was " + Library.kind(o));
    }

    private static Object sum(int op, Object l, Object r) {
        switch (op) {
            case Program.EQ:
                return java.util.Objects.equals(l, r);
            case Program.NE:
                return !java.util.Objects.equals(l, r);
            case Program.CONCAT:
                if (!(l instanceof String || l instanceof Double) || !(r instanceof String || r instanceof Double)) throw new ScriptError("tried to join " + Library.kind(l) + " and " + Library.kind(r) + " with '..'; use tostring()");
                String s = Library.text(l) + Library.text(r);
                if (s.length() > LONGEST_STRING) throw new ScriptError("stopped: a string longer than " + LONGEST_STRING);
                return s;
            default:
        }
        if (op >= Program.LT && l instanceof String a && r instanceof String b) {
            int c = a.compareTo(b);
            return op == Program.LT ? c < 0 : op == Program.LE ? c <= 0 : op == Program.GT ? c > 0 : c >= 0;
        }
        if (!(l instanceof Double) || !(r instanceof Double)) throw new ScriptError((op >= Program.LT ? "tried to compare " : "tried to do a sum with ") + Library.kind(l) + " and " + Library.kind(r));
        double a = (double) l, b = (double) r;
        return switch (op) {
            case Program.ADD -> a + b;
            case Program.SUB -> a - b;
            case Program.MUL -> a * b;
            case Program.DIV -> a / b;
            case Program.IDIV -> Math.floor(a / b);
            case Program.MOD -> a - Math.floor(a / b) * b;
            case Program.POW -> Math.pow(a, b);
            case Program.LT -> a < b;
            case Program.LE -> a <= b;
            case Program.GT -> a > b;
            case Program.GE -> a >= b;
            default -> throw new IllegalStateException("instruction " + op);
        };
    }

    @Override
    public String toString() {
        return state + " " + error + Arrays.toString(result);
    }
}
