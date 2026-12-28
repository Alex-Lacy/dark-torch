package darktorch.abyss;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Direction;

/**
 * Small finds that are written down in a file each, in {@code data/darktorch/finds}, instead of in Java. A file has a list called "do", whose steps
 * are {@link Kit}'s own words with what they take: {@code ["box", -1, 1, 0, 1, 1, 0, "crownstone_bricks"]}.
 */
final class DrawnFinds {
    private DrawnFinds() {}

    /** The builder in the file of that name, or in the one that every floor shares, in that floor's dress. Null if there's neither. */
    static Consumer<Kit> of(String name) {
        int cut = name.indexOf('_');
        JsonObject own = read(name), all = own != null ? own : read("shared" + name.substring(cut));
        if (all == null) return null;
        JsonObject dress = all.has("dress") ? all.getAsJsonObject("dress").getAsJsonObject(name.substring(0, cut)) : null;
        if (own == null && dress == null) return null;
        List<JsonArray> steps = new ArrayList<>();
        for (JsonElement e : all.getAsJsonArray("do")) steps.add(dress == null ? e.getAsJsonArray() : dressed(e.getAsJsonArray(), dress));
        return k -> steps.forEach(step -> build(k, step));
    }

    private static JsonObject read(String name) {
        try (InputStream in = DrawnFinds.class.getResourceAsStream("/data/darktorch/finds/" + name + ".json")) {
            if (in == null) return null;
            try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(r).getAsJsonObject();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Can't read the find " + name, e);
        }
    }

    /** A step with every "$stone" in it changed for what that floor has for stone. The longest names go first, so one may begin with another. */
    private static JsonArray dressed(JsonArray step, JsonObject dress) {
        List<String> names = dress.keySet().stream().sorted(Comparator.comparingInt(String::length).reversed()).toList();
        JsonArray out = new JsonArray();
        for (JsonElement e : step) {
            if (e.getAsJsonPrimitive().isString()) {
                String of = e.getAsString();
                for (String n : names) of = of.replace("$" + n, dress.get(n).getAsString());
                out.add(of);
            } else out.add(e);
        }
        return out;
    }

    private static void build(Kit k, JsonArray a) {
        switch (a.get(0).getAsString()) {
            case "set" -> k.set(n(a, 1), n(a, 2), n(a, 3), s(a, 4));
            case "box" -> k.box(n(a, 1), n(a, 2), n(a, 3), n(a, 4), n(a, 5), n(a, 6), s(a, 7));
            case "col" -> k.col(n(a, 1), n(a, 2), n(a, 3), n(a, 4), s(a, 5));
            case "ring" -> k.ring(d(a, 1), d(a, 2), d(a, 3), d(a, 4), n(a, 5), s(a, 6));
            case "disc" -> k.disc(d(a, 1), d(a, 2), d(a, 3), n(a, 4), s(a, 5));
            case "patch" -> k.patch(d(a, 1), d(a, 2), d(a, 3), n(a, 4), s(a, 5));
            case "ball" -> k.ball(d(a, 1), d(a, 2), d(a, 3), d(a, 4), d(a, 5), d(a, 6), s(a, 7));
            case "bar" -> k.bar(d(a, 1), d(a, 2), d(a, 3), d(a, 4), d(a, 5), d(a, 6), d(a, 7), s(a, 8));
            case "strew" -> k.strew(d(a, 1), d(a, 2), s(a, 3));
            case "loose" -> k.loose(d(a, 1), d(a, 2), d(a, 3), s(a, 4), d(a, 5), d(a, 6), d(a, 7), d(a, 8), d(a, 9), d(a, 10));
            case "show" -> k.show(d(a, 1), d(a, 2), d(a, 3), s(a, 4), d(a, 5), d(a, 6), d(a, 7), d(a, 8));
            case "stand" -> {
                String[] worn = new String[a.size() - 6];
                for (int j = 0; j < worn.length; j++) worn[j] = s(a, j + 6);
                k.stand(d(a, 1), d(a, 2), d(a, 3), d(a, 4), a.get(5).getAsBoolean(), worn);
            }
            case "chest" -> k.chest(n(a, 1), n(a, 2), n(a, 3), Direction.byName(s(a, 4)));
            case "barrel" -> k.barrel(n(a, 1), n(a, 2), n(a, 3));
            case "sign" -> k.sign(n(a, 1), n(a, 2), n(a, 3), s(a, 4), s(a, 5), n(a, 6));
            default -> throw new IllegalArgumentException("No such step as " + a);
        }
    }

    private static int n(JsonArray a, int at) {
        return a.get(at).getAsInt();
    }

    private static double d(JsonArray a, int at) {
        return a.get(at).getAsDouble();
    }

    private static String s(JsonArray a, int at) {
        return a.get(at).getAsString();
    }
}
