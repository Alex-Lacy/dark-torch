package io.github.alexlacy.darktorch.client;

import io.github.alexlacy.darktorch.DarkTorchMod;
import io.github.alexlacy.darktorch.armor.DarkArmor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * A check run only by the CI client job (-Ddarktorch.selftest=true): once the title screen opens, logs
 * which item definitions the darkened armor resolves to, then quits. Does nothing in normal play.
 */
final class SelfTest {
    private SelfTest() {}

    static final boolean ON = Boolean.getBoolean("darktorch.selftest");
    private static boolean done;

    static void titleScreen(ScreenEvent.Init.Post event) {
        if (!ON || done || !(event.getScreen() instanceof TitleScreen)) return;
        done = true;
        Minecraft mc = Minecraft.getInstance();
        try {
            for (var item : new net.minecraft.world.item.Item[] {Items.IRON_HELMET, Items.NETHERITE_CHESTPLATE, Items.LEATHER_BOOTS}) {
                Identifier id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
                Object model = itemModel(mc, id);
                log("item definition " + id + " -> " + describe(model, 0));
                for (int tier = 0; tier <= 2; tier++) {
                    ItemStack stack = new ItemStack(item);
                    if (tier > 0) stack = DarkArmor.darkened(stack, tier);
                    log("  tier " + tier + ": component=" + stack.get(DarkArmor.TIER.get()) + " picks " + pick(model, stack));
                }
            }
        } catch (Throwable t) {
            DarkTorchMod.LOGGER.error("[selftest] failed", t);
        }
        log("done");
        mc.stop();
    }

    private static void log(String s) {
        DarkTorchMod.LOGGER.info("[selftest] {}", s);
    }

    private static Object itemModel(Minecraft mc, Identifier id) throws Exception {
        Object manager = mc.getModelManager();
        for (Method m : manager.getClass().getMethods()) {
            if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == Identifier.class && m.getReturnType().getSimpleName().endsWith("ItemModel"))
                return m.invoke(manager, id);
        }
        throw new IllegalStateException("no item model lookup on " + manager.getClass());
    }

    /** For a select model: the property's value for the stack and which case it lands on. */
    private static String pick(Object model, ItemStack stack) throws Exception {
        if (!model.getClass().getSimpleName().equals("SelectItemModel")) return "(not a select: " + model.getClass().getSimpleName() + ")";
        Object property = field(model, "property"), selector = field(model, "models");
        Method get = null;
        for (Method m : property.getClass().getMethods()) if (m.getName().equals("get") && m.getParameterCount() == 5) get = m;
        Object value = get.invoke(property, stack, null, null, 0, ItemDisplayContext.GUI);
        Method choose = null;
        for (Method m : selector.getClass().getMethods()) if (m.getName().equals("get") && m.getParameterCount() == 2) choose = m;
        choose.setAccessible(true);
        Object chosen = choose.invoke(selector, value, null);
        return "value=" + value + " (" + (value == null ? "null" : value.getClass().getSimpleName()) + ") -> " + describe(chosen, 0);
    }

    private static Object field(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    private static String describe(Object model, int depth) throws Exception {
        if (model == null) return "null";
        String s = model.getClass().getSimpleName();
        if (s.equals("SelectItemModel")) return s + "[" + field(model, "property") + "]";
        for (String name : new String[] {"quads", "model", "textures"}) {
            try {
                Object v = field(model, name);
                String t = String.valueOf(v);
                return s + "[" + name + "=" + (t.length() > 300 ? t.substring(0, 300) : t) + "]";
            } catch (NoSuchFieldException ignored) {
            }
        }
        return s + " " + model;
    }
}
