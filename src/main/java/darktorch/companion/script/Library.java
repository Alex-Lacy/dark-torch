package darktorch.companion.script;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** The plain part of the language: sums, words and lists. Nothing here can see or touch the game. */
final class Library {
    private Library() {}

    /** What is easier said in the language itself. */
    static final Program PRELUDE = Compiler.compile("""
            function sort_list(t, before)
              local n = #t
              local width = 1
              while width < n do
                local out = {}
                local i = 1
                while i <= n do
                  local a, b = i, i + width
                  local a_end, b_end = math.min(i + width, n + 1), math.min(i + 2 * width, n + 1)
                  while a < a_end or b < b_end do
                    local take_b = a >= a_end
                    if a < a_end and b < b_end then
                      if before then take_b = before(t[b], t[a]) else take_b = t[b] < t[a] end
                    end
                    if take_b then out[#out + 1] = t[b] b = b + 1 else out[#out + 1] = t[a] a = a + 1 end
                  end
                  i = i + 2 * width
                end
                for j = 1, n do t[j] = out[j] end
                width = width * 2
              end
            end
            """);

    static String kind(Object o) {
        return switch (o) {
            case null -> "nil";
            case Boolean b -> b.toString();
            case Double d -> "the number " + text(d);
            case String s -> "the string \"" + (s.length() > 40 ? s.substring(0, 40) + "..." : s) + "\"";
            case Table t -> "a table";
            default -> "a function";
        };
    }

    static String text(Object o) {
        return switch (o) {
            case null -> "nil";
            case Double d when d == Math.rint(d) && Math.abs(d) < 1e15 -> Long.toString((long) (double) d);
            case Double d -> String.format(Locale.ROOT, "%.6g", d).replaceAll("(\\.\\d*?)0+$", "$1").replaceAll("\\.$", "");
            case Table t -> {
                StringBuilder b = new StringBuilder("{");
                for (Object k : t.keys()) {
                    if (b.length() > 200) {
                        b.append(" ...");
                        break;
                    }
                    Object v = t.get(k);
                    b.append(b.length() > 1 ? ", " : "").append(k instanceof Double ? "" : k + "=").append(v instanceof Table ? "{...}" : text(v));
                }
                yield b.append("}").toString();
            }
            case String s -> s;
            case Boolean b -> b.toString();
            default -> "function";
        };
    }

    private static Object[] of(Object... o) {
        return o;
    }

    private static Object arg(Object[] a, int i) {
        return i < a.length ? a[i] : null;
    }

    private static double num(Object[] a, int i, String of) {
        return Vm.number(arg(a, i), of);
    }

    private static double num(Object[] a, int i, String of, double otherwise) {
        return arg(a, i) == null ? otherwise : num(a, i, of);
    }

    private static String str(Object[] a, int i, String of) {
        if (arg(a, i) instanceof String s) return s;
        if (arg(a, i) instanceof Double d) return text(d);
        throw new ScriptError("expected a string for " + of + ", but it was " + kind(arg(a, i)));
    }

    private static Table tab(Object[] a, int i, String of) {
        if (arg(a, i) instanceof Table t) return t;
        throw new ScriptError("expected a table for " + of + ", but it was " + kind(arg(a, i)));
    }

    private static void on(Table t, String name, Vm.Native f) {
        t.set(name, f);
    }

    private interface Sum {
        double of(double x);
    }

    private static void sum(Table t, String name, Sum s) {
        on(t, name, (vm, a) -> of(s.of(num(a, 0, "math." + name))));
    }

    static void into(Table g) {
        on(g, "print", (vm, a) -> of());
        on(g, "tostring", (vm, a) -> of(text(arg(a, 0))));
        on(g, "tonumber", (vm, a) -> {
            if (arg(a, 0) instanceof Double) return of(a[0]);
            try {
                return of(arg(a, 0) instanceof String s ? Double.parseDouble(s.strip()) : null, null);
            } catch (NumberFormatException e) {
                return of((Object) null);
            }
        });
        on(g, "type", (vm, a) -> of(switch (arg(a, 0)) { case null -> "nil"; case Boolean b -> "boolean"; case Double d -> "number"; case String s -> "string"; case Table t -> "table"; default -> "function"; }));
        on(g, "error", (vm, a) -> {
            throw new ScriptError(text(arg(a, 0)));
        });
        on(g, "pairs", (vm, a) -> {
            Table t = tab(a, 0, "pairs");
            var keys = t.keys().iterator();
            return of((Vm.Native) (v, x) -> {
                while (keys.hasNext()) {
                    Object k = keys.next();
                    if (t.get(k) != null) return of(k, t.get(k));
                }
                return of((Object) null);
            }, t, null);
        });
        on(g, "ipairs", (vm, a) -> {
            Table t = tab(a, 0, "ipairs");
            return of((Vm.Native) (v, x) -> {
                double i = num(x, 1, "ipairs") + 1;
                return t.get(i) == null ? of((Object) null) : of(i, t.get(i));
            }, t, 0.0);
        });
        on(g, "starts_with", (vm, a) -> of(str(a, 0, "starts_with").startsWith(str(a, 1, "starts_with"))));
        on(g, "ends_with", (vm, a) -> of(str(a, 0, "ends_with").endsWith(str(a, 1, "ends_with"))));
        on(g, "contains", (vm, a) -> of(str(a, 0, "contains").contains(str(a, 1, "contains"))));

        Table math = new Table();
        sum(math, "floor", Math::floor);
        sum(math, "ceil", Math::ceil);
        sum(math, "abs", Math::abs);
        sum(math, "sqrt", Math::sqrt);
        sum(math, "sin", Math::sin);
        sum(math, "cos", Math::cos);
        on(math, "atan2", (vm, a) -> of(Math.atan2(num(a, 0, "math.atan2"), num(a, 1, "math.atan2"))));
        on(math, "min", (vm, a) -> of(most(a, "math.min", -1)));
        on(math, "max", (vm, a) -> of(most(a, "math.max", 1)));
        on(math, "random", (vm, a) -> {
            double r = Math.random();
            if (a.length == 0) return of(r);
            double from = a.length > 1 ? num(a, 0, "math.random") : 1, to = num(a, a.length - 1, "math.random");
            return of(from + Math.floor(r * Math.max(1, to - from + 1)));
        });
        math.set("pi", Math.PI).set("huge", Double.POSITIVE_INFINITY);
        math.library = "math";
        g.set("math", math);

        Table table = new Table();
        on(table, "insert", (vm, a) -> {
            Table t = tab(a, 0, "table.insert");
            vm.keep(1);
            if (a.length < 3) t.set((double) t.length() + 1, arg(a, 1));
            else t.list.add((int) Math.clamp(num(a, 1, "table.insert") - 1, 0, t.length()), a[2]);
            return of();
        });
        on(table, "remove", (vm, a) -> {
            Table t = tab(a, 0, "table.remove");
            int i = (int) num(a, 1, "table.remove", t.length());
            return of(i < 1 || i > t.length() ? null : t.list.remove(i - 1), null);
        });
        on(table, "concat", (vm, a) -> {
            Table t = tab(a, 0, "table.concat");
            StringBuilder b = new StringBuilder();
            for (Object o : t.list) {
                if (!b.isEmpty() && a.length > 1) b.append(str(a, 1, "table.concat"));
                b.append(text(o));
                if (b.length() > Vm.LONGEST_STRING) throw new ScriptError("stopped: a string longer than " + Vm.LONGEST_STRING);
            }
            return of(b.toString());
        });
        on(table, "unpack", (vm, a) -> tab(a, 0, "table.unpack").list.toArray());
        g.set("unpack", table.get("unpack"));
        g.set("table", table);

        Table string = new Table();
        on(string, "len", (vm, a) -> of((double) str(a, 0, "string.len").length()));
        on(string, "lower", (vm, a) -> of(str(a, 0, "string.lower").toLowerCase(Locale.ROOT)));
        on(string, "upper", (vm, a) -> of(str(a, 0, "string.upper").toUpperCase(Locale.ROOT)));
        on(string, "sub", (vm, a) -> {
            String s = str(a, 0, "string.sub");
            int from = (int) num(a, 1, "string.sub", 1), to = (int) num(a, 2, "string.sub", -1);
            if (from < 0) from = Math.max(1, s.length() + from + 1);
            if (to < 0) to = s.length() + to + 1;
            from = Math.max(1, from);
            to = Math.min(s.length(), to);
            return of(from > to ? "" : s.substring(from - 1, to));
        });
        on(string, "find", (vm, a) -> {
            String s = str(a, 0, "string.find"), what = str(a, 1, "string.find");
            if (!Vm.truth(arg(a, 3)) && what.matches(".*[\\^$%*+?\\[\\]].*")) throw new ScriptError("string.find looks for plain text only, not patterns; use starts_with, ends_with or contains");
            int i = s.indexOf(what, (int) Math.clamp(num(a, 2, "string.find", 1) - 1, 0, s.length()));
            return i < 0 ? of((Object) null) : of((double) i + 1, (double) i + what.length());
        });
        on(string, "format", (vm, a) -> of(format(a)));
        string.library = "string";
        g.set("string", string);
    }

    private static double most(Object[] a, String of, int way) {
        double best = num(a, 0, of);
        for (int i = 1; i < a.length; i++) if ((num(a, i, of) - best) * way > 0) best = (double) a[i];
        return best;
    }

    private static final List<Character> SPECS = Arrays.asList('d', 'i', 's', 'f', 'g');

    private static String format(Object[] a) {
        String f = str(a, 0, "string.format");
        StringBuilder out = new StringBuilder();
        int next = 1;
        for (int i = 0; i < f.length(); i++) {
            char c = f.charAt(i);
            if (c != '%') {
                out.append(c);
                continue;
            }
            int from = i++;
            if (i < f.length() && f.charAt(i) == '%') {
                out.append('%');
                continue;
            }
            while (i < f.length() && (Character.isDigit(f.charAt(i)) || f.charAt(i) == '.' || f.charAt(i) == '-')) i++;
            if (i >= f.length() || !SPECS.contains(f.charAt(i)) || i - from > 6) throw new ScriptError("string.format only knows %d, %s, %f and %g");
            String spec = f.substring(from, i);
            out.append(switch (f.charAt(i)) {
                case 'd', 'i' -> String.format(Locale.ROOT, spec.replaceAll("\\..*", "") + "d", (long) num(a, next, "%d in string.format"));
                case 's' -> text(arg(a, next));
                default -> String.format(Locale.ROOT, spec + "f", num(a, next, "%f in string.format"));
            });
            next++;
        }
        if (out.length() > Vm.LONGEST_STRING) throw new ScriptError("stopped: a string longer than " + Vm.LONGEST_STRING);
        return out.toString();
    }
}
