package darktorch.client.relic;

import com.mojang.blaze3d.platform.InputConstants;
import darktorch.DarkTorchMod;
import darktorch.relic.RelicItem;
import darktorch.relic.RelicNet;
import darktorch.relic.Relics;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** The three relic keys, and the relics they work shown beside the hotbar. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class RelicKeys {
    private RelicKeys() {}

    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(DarkTorchMod.id("relics"));
    static final KeyMapping[] KEYS = {key(1, InputConstants.KEY_Z), key(2, InputConstants.KEY_X), key(3, InputConstants.KEY_C)};

    private static KeyMapping key(int n, int code) {
        return new KeyMapping("key.darktorch.relic_" + n, code, CATEGORY);
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        for (KeyMapping k : KEYS) event.register(k);
    }

    /** The relics the keys work, in the order they're worn. */
    static List<ItemStack> powers(List<ItemStack> worn) {
        return worn.stream().filter(s -> s.getItem() instanceof RelicItem.Power).limit(3).toList();
    }

    /** How long each key has been held, in ticks. Held for two seconds, it's a second kind of use (Ariadne's Thread rides back). */
    private static final int[] HELD = new int[3];

    private static boolean jumpWasDown;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        // The Winged Sandals: a fresh jump press in mid-air is a step of air.
        var mc = Minecraft.getInstance();
        boolean jump = mc.options.keyJump.isDown();
        if (jump && !jumpWasDown && mc.player != null && !mc.player.onGround() && !mc.player.getAbilities().flying
                && Relics.isWorn(mc.player, Relics.WINGED_SANDALS.get()))
            ClientPacketDistributor.sendToServer(new RelicNet.Use(darktorch.relic.HodArms.AIR_STEP));
        jumpWasDown = jump;
        for (int i = 0; i < KEYS.length; i++) {
            while (KEYS[i].consumeClick())
                if (Minecraft.getInstance().player != null) ClientPacketDistributor.sendToServer(new RelicNet.Use(i));
            HELD[i] = KEYS[i].isDown() ? HELD[i] + 1 : 0;
            if (HELD[i] == RelicNet.HOLD && Minecraft.getInstance().player != null) ClientPacketDistributor.sendToServer(new RelicNet.Use(i + KEYS.length));
        }
    }

    @SubscribeEvent
    public static void layer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, DarkTorchMod.id("relic_powers"), (g, delta) -> draw(g));
    }

    private static void draw(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator()) return;
        List<ItemStack> powers = powers(Relics.worn(mc.player));
        int y = g.guiHeight() - 19;
        for (int i = 0; i < powers.size(); i++) {
            // Left of the hotbar, past where an off-hand item shows.
            int x = g.guiWidth() / 2 - 91 - 29 - 20 * (powers.size() - i);
            g.fill(x - 1, y - 1, x + 17, y + 17, 0x70000000);
            g.item(powers.get(i), x, y);
            g.itemDecorations(mc.font, powers.get(i), x, y);
            Component name = KEYS[i].getTranslatedKeyMessage();
            g.centeredText(mc.font, name, x + 8, y - 11, 0xFFE8DCC0);
        }
    }
}
