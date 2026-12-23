package darktorch.companion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import darktorch.companion.script.Table;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;

/** A skill the Eleventh has written for itself: what it's called, what it does, its settings and the script. */
final class Learned {
    /** How many it can keep, and how often one may go wrong before it's time to write it again. */
    static final int MOST = 24, BAD = 3;

    final String name, what, code;
    /** Each setting as it is left if nobody says otherwise. */
    final Map<String, Object> settings;
    int used, liking, failed;
    /** How it went the last time, in a few words. */
    String last = "";

    Learned(String name, String what, String code, Map<String, Object> settings) {
        this.name = name;
        this.what = what;
        this.code = code;
        this.settings = new LinkedHashMap<>(settings);
    }

    /** As told to its owner: "bring acacia" for bring_acacia. */
    String title() {
        return name.replace('_', ' ');
    }

    /** Whether it's a way of fighting. */
    boolean fights() {
        return code.contains("shoot(") || code.contains("hit(");
    }

    /** These, with whatever was said laid over them. What it has no such setting for is left out. */
    Map<String, Object> with(Map<String, Object> said) {
        Map<String, Object> out = new LinkedHashMap<>(settings);
        said.forEach((k, v) -> {
            if (out.containsKey(k)) out.put(k, v);
        });
        return out;
    }

    /** A name of small letters and underscores, or nothing if there's no making one of it. */
    static String plain(String name) {
        String n = name.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
        return n.length() > 28 ? n.substring(0, 28).replaceAll("_+$", "") : n;
    }

    /** Settings come as a list of names and values, all in words; a number or a yes is turned into one. */
    static Map<String, Object> settings(JsonArray from) {
        Map<String, Object> out = new LinkedHashMap<>();
        for (JsonElement e : from) {
            JsonObject o = e.getAsJsonObject();
            if (out.size() < 8) out.put(o.get("name").getAsString(), value(o.get("value").getAsString()));
        }
        return out;
    }

    static Object value(String s) {
        if (s.equals("true") || s.equals("false")) return s.equals("true");
        return s.matches("-?\\d{1,6}(\\.\\d{1,4})?") ? (Object) Double.parseDouble(s) : s.length() > 60 ? s.substring(0, 60) : s;
    }

    static String text(Object o) {
        return Table.text(o);
    }

    JsonObject describe() {
        JsonObject o = new JsonObject();
        o.addProperty("name", name);
        o.addProperty("does", what);
        JsonObject s = new JsonObject();
        settings.forEach((k, v) -> s.addProperty(k, text(v)));
        o.add("settings", s);
        if (!last.isEmpty()) o.addProperty("last_time", last);
        if (failed >= BAD) o.addProperty("note", "keeps going wrong; maybe learn a better one");
        if (liking != 0) o.addProperty("owner_seems_to", liking > 0 ? "like it" : "dislike it");
        return o;
    }

    CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putString("name", name);
        t.putString("what", what);
        t.putString("code", code);
        CompoundTag s = new CompoundTag();
        settings.forEach((k, v) -> s.putString(k, text(v)));
        t.put("settings", s);
        t.putInt("used", used);
        t.putInt("liking", liking);
        t.putInt("failed", failed);
        t.putString("last", last);
        return t;
    }

    static Learned load(CompoundTag t) {
        Map<String, Object> settings = new LinkedHashMap<>();
        CompoundTag s = t.getCompoundOrEmpty("settings");
        for (String k : s.keySet()) settings.put(k, value(s.getStringOr(k, "")));
        Learned l = new Learned(t.getStringOr("name", ""), t.getStringOr("what", ""), t.getStringOr("code", ""), settings);
        l.used = t.getIntOr("used", 0);
        l.liking = t.getIntOr("liking", 0);
        l.failed = t.getIntOr("failed", 0);
        l.last = t.getStringOr("last", "");
        return l;
    }
}
