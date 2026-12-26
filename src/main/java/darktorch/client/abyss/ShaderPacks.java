package darktorch.client.abyss;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Locale;

/**
 * What Iris shader packs are told about the Abyss (audits/shader-abyss-2026-12-26/findings.md). Packs ignore the mod's own light, so
 * in the Abyss their night vision is the mod's dark sight; they take the Abyss for the Overworld, with a sun and clouds, so they're
 * told it's the Nether, except BSL, whose Nether is a fixed orange; and BSL burns the sky's shapes white, so they're dimmed for it.
 * Iris isn't needed to build or run: everything of it is found by name, and without it none of this is ever asked.
 */
public final class ShaderPacks {
    private ShaderPacks() {}

    /** How much brighter BSL draws the sky's shapes than they're meant to be. */
    static final float BSL_DIM = 0.5f;

    private static Method packName;
    private static Constructor<?> namespaced;
    private static boolean looked;
    private static String pack = "";
    private static long checked;

    /** The pack Iris has on, lower case, or "" with none (or no Iris). Looked up at most once a second. */
    static String pack() {
        long now = System.nanoTime();
        if (now - checked < 1_000_000_000L) return pack;
        checked = now;
        try {
            if (!looked) {
                looked = true;
                packName = Class.forName("net.irisshaders.iris.Iris").getMethod("getCurrentPackName");
            }
            Object name = packName == null ? null : packName.invoke(null);
            pack = name == null ? "" : name.toString().toLowerCase(Locale.ROOT);
        } catch (ReflectiveOperationException | LinkageError e) {
            pack = "";
        }
        return pack;
    }

    static boolean bsl() {
        return pack().contains("bsl");
    }

    /** What the sky's colours are multiplied by, for the pack that's on. */
    static float skyDim() {
        return bsl() ? BSL_DIM : 1;
    }

    /** A pack's night vision in the Abyss: the mod's dark sight, whatever gives it, failing where it fails. Below 0 outside the Abyss. */
    public static float nightVision() {
        return AbyssSight.forPacks();
    }

    /** The dimension a pack is told it's in: the Nether for the Abyss (not for BSL), or what it was. */
    public static Object dimension(Object id) {
        if (id == null || bsl()) return id;
        try {
            Method space = id.getClass().getMethod("getNamespace");
            if (!darktorch.DarkTorchMod.MODID.equals(space.invoke(id))) return id;
            if (namespaced == null) namespaced = id.getClass().getConstructor(String.class, String.class);
            return namespaced.newInstance("minecraft", "the_nether");
        } catch (ReflectiveOperationException | LinkageError e) {
            return id;
        }
    }
}
