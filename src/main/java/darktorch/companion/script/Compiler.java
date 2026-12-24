package darktorch.companion.script;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads the small language the Eleventh's skills are written in, a subset of Lua: numbers, strings, tables, local and
 * nested functions, if, while, repeat and both kinds of for. There is no goto, varargs, metatables or modules.
 */
public final class Compiler {
    /** A script longer than this isn't a skill. */
    public static final int LONGEST = 20_000;
    private static final int DEEPEST = 60;

    private enum Kind { NAME, NUMBER, STRING, SYMBOL, KEYWORD, END }

    private record Token(Kind kind, String text, Object value, int line) {}

    private static final Set<String> KEYWORDS = Set.of("and", "break", "do", "else", "elseif", "end", "false", "for", "function", "goto", "if", "in", "local", "nil", "not", "or", "repeat", "return", "then", "true", "until", "while");

    // ---- words ----

    private static List<Token> split(String s) {
        List<Token> out = new ArrayList<>();
        int i = 0, line = 1;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '\n') line++;
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (s.startsWith("--[[", i)) {
                int end = s.indexOf("]]", i);
                if (end < 0) throw at(line, "a comment that never ends");
                for (; i < end + 2; i++) if (s.charAt(i) == '\n') line++;
                continue;
            }
            if (s.startsWith("--", i)) {
                while (i < s.length() && s.charAt(i) != '\n') i++;
                continue;
            }
            int from = i;
            if (Character.isLetter(c) || c == '_') {
                while (i < s.length() && (Character.isLetterOrDigit(s.charAt(i)) || s.charAt(i) == '_')) i++;
                String w = s.substring(from, i);
                out.add(new Token(KEYWORDS.contains(w) ? Kind.KEYWORD : Kind.NAME, w, null, line));
            } else if (Character.isDigit(c) || c == '.' && i + 1 < s.length() && Character.isDigit(s.charAt(i + 1))) {
                while (i < s.length() && (Character.isLetterOrDigit(s.charAt(i)) || s.charAt(i) == '.' && !s.startsWith("..", i) || (s.charAt(i) == '-' || s.charAt(i) == '+') && Character.toLowerCase(s.charAt(i - 1)) == 'e')) i++;
                String w = s.substring(from, i);
                try {
                    out.add(new Token(Kind.NUMBER, w, w.startsWith("0x") ? (double) Long.parseLong(w.substring(2), 16) : Double.parseDouble(w), line));
                } catch (NumberFormatException e) {
                    throw at(line, "'" + w + "' isn't a number");
                }
            } else if (c == '"' || c == '\'') {
                StringBuilder b = new StringBuilder();
                for (i++; ; i++) {
                    if (i >= s.length() || s.charAt(i) == '\n') throw at(line, "a string that never ends");
                    char d = s.charAt(i);
                    if (d == c) break;
                    if (d == '\\' && i + 1 < s.length()) {
                        char e = s.charAt(++i);
                        b.append(e == 'n' ? '\n' : e == 't' ? '\t' : e);
                    } else b.append(d);
                }
                i++;
                out.add(new Token(Kind.STRING, "a string", b.toString(), line));
            } else {
                String sym = null;
                for (String t : new String[] {"...", "..", "==", "~=", "<=", ">=", "//"}) if (s.startsWith(t, i)) {
                    sym = t;
                    break;
                }
                if (sym == null) sym = String.valueOf(c);
                if (sym.length() == 1 && "+-*/%^#<>=(){}[];:,.".indexOf(c) < 0) throw at(line, "'" + c + "' doesn't belong here");
                i += sym.length();
                out.add(new Token(Kind.SYMBOL, sym, null, line));
            }
        }
        out.add(new Token(Kind.END, "the end of the script", null, line));
        return out;
    }

    private static ScriptError at(int line, String what) {
        return new ScriptError("line " + line + ": " + what);
    }

    // ---- sentences ----

    private record Local(String name, int slot) {}

    /** A function being compiled, and what is in scope in it. */
    private static final class Scope {
        final Program program;
        final Scope outer;
        final List<Local> locals = new ArrayList<>();
        final List<String> borrowed = new ArrayList<>();
        final List<List<Integer>> breaks = new ArrayList<>();
        int next;

        Scope(Program program, Scope outer) {
            this.program = program;
            this.outer = outer;
        }

        int slot() {
            program.slots = Math.max(program.slots, next + 1);
            return next++;
        }

        int local(String name) {
            for (int i = locals.size() - 1; i >= 0; i--) if (locals.get(i).name.equals(name)) return locals.get(i).slot;
            return -1;
        }

        int up(String name) {
            int i = borrowed.indexOf(name);
            if (i >= 0) return i;
            if (outer == null) return -1;
            int from = outer.local(name);
            if (from < 0) {
                int further = outer.up(name);
                if (further < 0) return -1;
                from = -1 - further;
            }
            borrowed.add(name);
            program.borrowed.add(from);
            return borrowed.size() - 1;
        }
    }

    private final List<Token> tokens;
    private int at, deep;
    private Scope scope;

    private Compiler(String source) {
        tokens = split(source);
    }

    static Program compile(String source) {
        if (source.length() > LONGEST) throw new ScriptError("the script is longer than " + LONGEST + " characters");
        Compiler c = new Compiler(source);
        c.scope = new Scope(new Program("the script"), null);
        c.block();
        if (c.peek().kind != Kind.END) throw c.unexpected("a statement");
        c.scope.program.emit(Program.MARK, 0, 0, c.line());
        c.scope.program.emit(Program.RETURN, 0, 0, c.line());
        return c.scope.program;
    }

    private Token peek() { return tokens.get(at); }
    private int line() { return peek().line; }

    private boolean is(String text) {
        return (peek().kind == Kind.SYMBOL || peek().kind == Kind.KEYWORD) && peek().text.equals(text);
    }

    private boolean take(String text) {
        if (!is(text)) return false;
        at++;
        return true;
    }

    private void expect(String text, String why) {
        if (!take(text)) throw unexpected("'" + text + "' " + why);
    }

    private ScriptError unexpected(String wanted) {
        return at(line(), "expected " + wanted + ", but found " + (peek().kind == Kind.END || peek().kind == Kind.STRING ? peek().text : "'" + peek().text + "'"));
    }

    private String name(String what) {
        if (peek().kind != Kind.NAME) throw unexpected(what);
        return tokens.get(at++).text;
    }

    private int emit(int op, int a, int b) {
        return scope.program.emit(op, a, b, tokens.get(Math.max(0, at - 1)).line);
    }

    private int emit(int op) { return emit(op, 0, 0); }
    private int here() { return scope.program.length; }

    private int declare(String name) {
        int slot = scope.slot();
        scope.locals.add(new Local(name, slot));
        return slot;
    }

    private void block() {
        if (++deep > DEEPEST) throw at(line(), "nested too deeply");
        int locals = scope.locals.size(), next = scope.next;
        while (!(peek().kind == Kind.END || is("end") || is("else") || is("elseif") || is("until"))) {
            boolean last = is("return");
            statement();
            while (take(";")) {}
            if (last) break;
        }
        close(locals, next);
        deep--;
    }

    private void close(int locals, int next) {
        while (scope.locals.size() > locals) scope.locals.removeLast();
        scope.next = next;
    }

    private void statement() {
        if (take(";")) return;
        if (take("if")) {
            List<Integer> ends = new ArrayList<>();
            while (true) {
                expression();
                expect("then", "after the condition");
                int skip = emit(Program.JUMP_IF_NOT);
                block();
                if (is("else") || is("elseif")) ends.add(emit(Program.JUMP));
                scope.program.aim(skip, here());
                if (take("elseif")) continue;
                if (take("else")) block();
                expect("end", "to close 'if'");
                break;
            }
            for (int e : ends) scope.program.aim(e, here());
        } else if (take("while")) {
            int top = here();
            expression();
            expect("do", "after the condition");
            int out = emit(Program.JUMP_IF_NOT);
            loop();
            expect("end", "to close 'while'");
            emit(Program.JUMP, top, 0);
            scope.program.aim(out, here());
            leave();
        } else if (take("repeat")) {
            int top = here(), locals = scope.locals.size(), next = scope.next;
            scope.breaks.add(new ArrayList<>());
            // The condition can see what the body declared, so the body isn't closed until after it.
            while (!is("until")) {
                if (peek().kind == Kind.END || is("end")) throw unexpected("'until' to close 'repeat'");
                statement();
            }
            expect("until", "to close 'repeat'");
            expression();
            emit(Program.JUMP_IF_NOT, top, 0);
            close(locals, next);
            leave();
        } else if (take("for")) forLoop();
        else if (take("do")) {
            block();
            expect("end", "to close 'do'");
        } else if (take("break")) {
            if (scope.breaks.isEmpty()) throw at(line(), "'break' outside a loop");
            scope.breaks.getLast().add(emit(Program.JUMP));
        } else if (take("return")) {
            emit(Program.MARK);
            if (!(peek().kind == Kind.END || is("end") || is("else") || is("elseif") || is("until") || is(";"))) list();
            emit(Program.RETURN);
        } else if (take("function")) {
            String name = name("a name for the function");
            if (is(".") || is(":")) throw at(line(), "a function's name can't have '" + peek().text + "' in it");
            function(name);
            store(name);
        } else if (take("local")) {
            if (take("function")) {
                String name = name("a name for the function");
                emit(Program.NIL);
                int slot = declare(name);
                emit(Program.NEW_LOCAL, slot, 0);
                function(name);
                emit(Program.SET_LOCAL, slot, 0);
                return;
            }
            List<String> names = new ArrayList<>();
            do names.add(name("a name")); while (take(","));
            emit(Program.MARK);
            if (take("=")) list();
            emit(Program.ADJUST, names.size(), 0);
            int first = -1;
            for (String n : names) {
                int slot = declare(n);
                if (first < 0) first = slot;
            }
            for (int i = names.size() - 1; i >= 0; i--) emit(Program.NEW_LOCAL, first + i, 0);
        } else if (is("goto")) throw at(line(), "there is no 'goto' here");
        else assignment();
    }

    private void loop() {
        scope.breaks.add(new ArrayList<>());
        block();
    }

    private void leave() {
        for (int b : scope.breaks.removeLast()) scope.program.aim(b, here());
    }

    private void forLoop() {
        int locals = scope.locals.size(), next = scope.next;
        String first = name("a name after 'for'");
        if (take("=")) {
            int slot = scope.slot();
            scope.slot();
            scope.slot();
            expression();
            expect(",", "between the first and last number");
            expression();
            if (take(",")) expression();
            else emit(Program.CONST, scope.program.constant(1.0), 0);
            for (int i = 2; i >= 0; i--) emit(Program.NEW_LOCAL, slot + i, 0);
            declare(first);
            expect("do", "after 'for'");
            int top = emit(Program.FOR_CHECK, 0, slot);
            loop();
            expect("end", "to close 'for'");
            emit(Program.FOR_STEP, top, slot);
            scope.program.aim(top, here());
            leave();
        } else {
            List<String> names = new ArrayList<>(List.of(first));
            while (take(",")) names.add(name("a name"));
            expect("in", "or '=' in 'for'");
            int slot = scope.slot();
            scope.slot();
            scope.slot();
            emit(Program.MARK);
            list();
            emit(Program.ADJUST, 3, 0);
            for (int i = 2; i >= 0; i--) emit(Program.NEW_LOCAL, slot + i, 0);
            List<Integer> vars = new ArrayList<>();
            for (String n : names) vars.add(declare(n));
            expect("do", "after 'for'");
            int top = here();
            emit(Program.MARK);
            for (int i = 0; i < 3; i++) emit(Program.GET_LOCAL, slot + i, 0);
            emit(Program.CALL, names.size(), 0);
            for (int i = names.size() - 1; i >= 0; i--) emit(Program.NEW_LOCAL, vars.get(i), 0);
            int check = emit(Program.FOR_EACH, 0, slot);
            loop();
            expect("end", "to close 'for'");
            emit(Program.JUMP, top, 0);
            scope.program.aim(check, here());
            leave();
        }
        close(locals, next);
    }

    /** Something to assign to: a name (null target means a table and key are already on the stack). */
    private record Target(String name) {}

    private void assignment() {
        int start = at;
        // Read it as an expression first, only to see whether it's a call or something assigned to.
        int before = here();
        boolean call = suffixed(true);
        if (!is("=") && !is(",")) {
            if (!call) throw at(tokens.get(start).line, "this does nothing: expected a call or an assignment");
            emit(Program.POP);
            return;
        }
        if (call) throw at(line(), "can't assign to the result of a call");
        // Again, this time as a place to put something.
        scope.program.length = before;
        at = start;
        List<Target> targets = new ArrayList<>();
        do targets.add(target()); while (take(","));
        expect("=", "in the assignment");
        emit(Program.MARK);
        list();
        emit(Program.ADJUST, targets.size(), 0);
        // Tables and keys lie under the values, last one uppermost, so each store says how many values are still in between.
        for (int i = targets.size() - 1; i >= 0; i--) {
            if (targets.get(i).name != null) store(targets.get(i).name);
            else emit(Program.SET_INDEX, i, 0);
        }
    }

    private Target target() {
        int start = at, before = here();
        Token t = peek();
        if (t.kind == Kind.NAME && !Set.of(".", "[", ":", "(").contains(tokens.get(at + 1).text)) {
            at++;
            return new Target(t.text);
        }
        suffixed(true);
        if (scope.program.op(here() - 1) != Program.INDEX || here() == before) throw at(tokens.get(start).line, "can't assign to this");
        // Keep the table and key, and leave out the look-up.
        scope.program.length--;
        return new Target(null);
    }

    private void store(String name) {
        int slot = scope.local(name);
        if (slot >= 0) {
            emit(Program.SET_LOCAL, slot, 0);
            return;
        }
        int up = scope.up(name);
        if (up >= 0) emit(Program.SET_UP, up, 0);
        else emit(Program.SET_GLOBAL, scope.program.constant(name), 0);
    }

    private void function(String name) {
        Program p = new Program(name);
        Scope outer = scope;
        scope = new Scope(p, outer);
        expect("(", "after the function's name");
        if (!is(")")) do {
            if (is("...")) throw at(line(), "a function can't take '...' here; name its settings");
            declare(name("a name"));
            p.params++;
        } while (take(","));
        expect(")", "after the function's settings");
        block();
        expect("end", "to close 'function'");
        emit(Program.MARK);
        emit(Program.RETURN);
        scope = outer;
        scope.program.inner.add(p);
        emit(Program.CLOSURE, scope.program.inner.size() - 1, 0);
    }

    /** Values one after another; a call at the end gives all of its own. */
    private void list() {
        do {
            expression(0, true);
            if (is(",")) single();
        } while (take(","));
    }

    /** Only the last call in a list gives more than one value. */
    private void single() {
        int last = here() - 1;
        if (scope.program.op(last) == Program.CALL && scope.program.a(last) == -1) scope.program.aim(last, 1);
    }

    private void expression() {
        expression(0, false);
    }

    private static final Map<String, int[]> BINARY = Map.ofEntries(Map.entry("or", new int[] {1, 2, -1}), Map.entry("and", new int[] {3, 4, -2}),
            Map.entry("<", new int[] {5, 6, Program.LT}), Map.entry(">", new int[] {5, 6, Program.GT}), Map.entry("<=", new int[] {5, 6, Program.LE}), Map.entry(">=", new int[] {5, 6, Program.GE}),
            Map.entry("~=", new int[] {5, 6, Program.NE}), Map.entry("==", new int[] {5, 6, Program.EQ}), Map.entry("..", new int[] {9, 8, Program.CONCAT}),
            Map.entry("+", new int[] {10, 11, Program.ADD}), Map.entry("-", new int[] {10, 11, Program.SUB}), Map.entry("*", new int[] {12, 13, Program.MUL}), Map.entry("/", new int[] {12, 13, Program.DIV}),
            Map.entry("//", new int[] {12, 13, Program.IDIV}), Map.entry("%", new int[] {12, 13, Program.MOD}), Map.entry("^", new int[] {17, 16, Program.POW}));
    private static final int UNARY = 14;

    /** {@code all}: a call standing alone keeps every value it returns. */
    private void expression(int least, boolean all) {
        if (++deep > DEEPEST) throw at(line(), "nested too deeply");
        int start = at;
        if (take("not")) {
            expression(UNARY, false);
            emit(Program.NOT);
        } else if (take("-")) {
            expression(UNARY, false);
            emit(Program.MINUS);
        } else if (take("#")) {
            expression(UNARY, false);
            emit(Program.LENGTH);
        } else simple();
        boolean plain = !(tokens.get(start).text.equals("not") || tokens.get(start).text.equals("-") || tokens.get(start).text.equals("#"));
        while ((peek().kind == Kind.SYMBOL || peek().kind == Kind.KEYWORD) && BINARY.get(peek().text) instanceof int[] op && op[0] > least) {
            plain = false;
            at++;
            if (op[2] < 0) {
                int skip = emit(op[2] == -1 ? Program.OR : Program.AND);
                expression(op[1], false);
                scope.program.aim(skip, here());
            } else {
                expression(op[1], false);
                emit(op[2]);
            }
        }
        // A bracketed call gives one value, as does a call that is part of something bigger.
        if (all && plain && !tokens.get(start).text.equals("(") && here() > 0 && scope.program.op(here() - 1) == Program.CALL) scope.program.aim(here() - 1, -1);
        deep--;
    }

    private void simple() {
        Token t = peek();
        switch (t.kind) {
            case NUMBER, STRING -> {
                at++;
                emit(Program.CONST, scope.program.constant(t.value), 0);
                if (is(":") && t.kind == Kind.STRING) throw at(t.line, "put the string in a variable first, or use string.format(...)");
                return;
            }
            case KEYWORD -> {
                switch (t.text) {
                    case "nil" -> emit(Program.NIL);
                    case "true" -> emit(Program.TRUE);
                    case "false" -> emit(Program.FALSE);
                    case "function" -> {
                        at++;
                        function("a function");
                        return;
                    }
                    default -> throw unexpected("a value");
                }
                at++;
                return;
            }
            default -> {}
        }
        if (is("{")) {
            table();
            return;
        }
        if (is("...")) throw at(t.line, "there is no '...' here");
        suffixed(false);
    }

    /** A name or bracket and whatever hangs off it. True if the last of it was a call. */
    private boolean suffixed(boolean statement) {
        if (take("(")) {
            expression();
            expect(")", "to close the bracket");
        } else {
            String name = name(statement ? "a statement" : "a value");
            int slot = scope.local(name), up = slot >= 0 ? -1 : scope.up(name);
            if (slot >= 0) emit(Program.GET_LOCAL, slot, 0);
            else if (up >= 0) emit(Program.GET_UP, up, 0);
            else emit(Program.GET_GLOBAL, scope.program.constant(name), 0);
        }
        boolean call = false;
        while (true) {
            if (take(".")) {
                emit(Program.CONST, scope.program.constant(name("a field's name")), 0);
                emit(Program.INDEX);
                call = false;
            } else if (take("[")) {
                expression();
                expect("]", "to close the index");
                emit(Program.INDEX);
                call = false;
            } else if (is("(") || is(":")) {
                // The function is on the stack already, so its mark is made one below.
                if (take(":")) {
                    emit(Program.SELF, scope.program.constant(name("a function's name")), 0);
                    emit(Program.MARK, 2, 0);
                } else emit(Program.MARK, 1, 0);
                expect("(", "to call it");
                if (!is(")")) list();
                expect(")", "to close the call");
                emit(Program.CALL, 1, 0);
                call = true;
            } else if (peek().kind == Kind.STRING || is("{")) {
                if (statement || call || tokens.get(at - 1).kind == Kind.NAME) throw at(line(), "put brackets round what the function is given");
                return call;
            } else return call;
        }
    }

    private void table() {
        expect("{", "to open the table");
        emit(Program.NEW_TABLE);
        int place = 1;
        while (!is("}")) {
            if (take("[")) {
                expression();
                expect("]", "to close the key");
                expect("=", "after the key");
                expression();
                emit(Program.FIELD);
            } else if (peek().kind == Kind.NAME && tokens.get(at + 1).text.equals("=") && tokens.get(at + 1).kind == Kind.SYMBOL) {
                emit(Program.CONST, scope.program.constant(name("a key")), 0);
                expect("=", "after the key");
                expression();
                emit(Program.FIELD);
            } else {
                emit(Program.MARK);
                expression(0, true);
                if (is(",")) single();
                emit(Program.APPEND, place++, 0);
            }
            if (!take(",") && !take(";")) break;
        }
        expect("}", "to close the table");
    }
}
