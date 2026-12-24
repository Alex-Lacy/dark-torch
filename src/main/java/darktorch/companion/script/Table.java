package darktorch.companion.script;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A Lua table: a list from 1, and anything else by key, in the order it was put in. */
public final class Table {
    final List<Object> list = new ArrayList<>();
    private final Map<Object, Object> map = new LinkedHashMap<>();
    /** Set on the built-in libraries, so that asking one for what it hasn't got can be answered helpfully. */
    String library;

    /** The place in the list a key stands for, or -1. */
    private static int place(Object key) {
        return key instanceof Double d && d >= 1 && d <= 1e6 && d == Math.rint(d) ? (int) (double) d : -1;
    }

    public Object get(Object key) {
        int i = place(key);
        return i > 0 && i <= list.size() ? list.get(i - 1) : map.get(key);
    }

    public Table set(Object key, Object value) {
        if (key == null || key instanceof Double d && d.isNaN()) throw new ScriptError("a table key can't be nil");
        int i = place(key);
        if (i > 0 && i <= list.size()) {
            list.set(i - 1, value);
            while (!list.isEmpty() && list.getLast() == null) list.removeLast();
        } else if (i == list.size() + 1 && value != null) {
            map.remove(key);
            list.add(value);
            // What was waiting further on may now join up.
            for (Object next; (next = map.remove((double) list.size() + 1)) != null; ) list.add(next);
        } else if (value == null) map.remove(key);
        else map.put(key, value);
        return this;
    }

    /** Any value of the language, as words. */
    public static String text(Object o) {
        return Library.text(o);
    }

    public int length() {
        return list.size();
    }

    int size() {
        return list.size() + map.size();
    }

    List<Object> keys() {
        List<Object> out = new ArrayList<>();
        for (int i = 1; i <= list.size(); i++) if (list.get(i - 1) != null) out.add((double) i);
        out.addAll(map.keySet());
        return out;
    }
}
