package darktorch.client.relic;

import darktorch.DarkTorchMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Saturnalia as it lies in a slot of the pack: a mouth in a knot of swaddling bands. Its frames are wider than the slot, so its tongue can hang out of it. */
public final class SaturnaliaMouth {
    private SaturnaliaMouth() {}

    private static final Identifier FRAMES = DarkTorchMod.id("textures/gui/saturnalia_mouth.png");
    private static final int SIZE = 32, COUNT = 36;
    private static final int SHUT = 0, BREATH = 1, AJAR = 2, HALF = 3, OPEN = 4, LICK = 5, WAG = 6, BITE = 14, LEFT = 15, GRIND = 16, RIGHT = 17, FULL = 18, GULP = 19, SINK = 23, OPEN_LEFT = 21, OPEN_RIGHT = 22, SMILE = 34, SMIRK = 35;
    /** How many ticks it chews an ordinary thing and a fitting relic, and how long the gulp that follows the relic lasts. */
    public static final int CHEW = 20, FEAST = 120, GULPS = 54;

    /** Nothing in it: shut, or with the pointer over it for so many ticks, or (below nothing) with the pointer gone for so many. hungry: something is held out to it. */
    public static void waits(GuiGraphicsExtractor g, int x, int y, float over, float time, boolean hungry) {
        int frame;
        if (over >= 0) frame = over < 1 ? AJAR : over < 2 ? HALF : over < 3 ? OPEN : over < 4.5f ? LICK : WAG + (int) ((over - 4.5f) / (hungry ? 0.9f : 1.4f)) % 8;
        else frame = over > -1 ? OPEN : over > -2 ? HALF : over > -3 ? AJAR : time % 90 > 74 ? BREATH : SHUT;
        frame(g, x, y, frame, ItemStack.EMPTY, 0, -1);
    }

    /** With something in it, so many ticks after it was fed. */
    public static void eats(GuiGraphicsExtractor g, int x, int y, float at, ItemStack meal, boolean feast) {
        int chews = feast ? FEAST : CHEW;
        float left = 1 - at / chews;
        if (at < 2) frame(g, x, y, OPEN, meal, 0.8f, -1);
        else if (at < 4) frame(g, x, y + (at < 3 ? 1 : 0), at < 3 ? HALF : BITE, meal, 0.75f, -1);
        else if (at < chews - (feast ? 0 : 4)) {
            // Shut on one side, open, shut on the other, open: enough to see what is still in there, and how much of it.
            int beat = (int) ((at - 4) / (feast ? 2.6f : 2)) % 4;
            frame(g, x, y, beat == 0 ? LEFT : beat == 1 ? OPEN_LEFT : beat == 2 ? RIGHT : OPEN_RIGHT, meal, 0.3f + 0.5f * left, -1);
        } else if (!feast) frame(g, x, y, at < chews - 2.5f ? FULL : at < chews - 1.2f ? GULP : GULP + 1, ItemStack.EMPTY, 0, -1);
        else {
            float d = at - chews;
            if (d < 5) frame(g, x + (int) (at) % 2, y, FULL, ItemStack.EMPTY, 0, -1);
            else if (d < 9) frame(g, x, y, GULP, ItemStack.EMPTY, 0, -1);
            else if (d < 14) frame(g, x, y, GULP + 1, ItemStack.EMPTY, 0, -1);
            else if (d < 16) frame(g, x, y, SHUT, ItemStack.EMPTY, 0, -1);
            else if (d < 18.5f) frame(g, x, y, SMILE, ItemStack.EMPTY, 0, -1);
            // Well pleased with itself: it sits there and smirks, with one small hitch of a laugh, and goes down smirking.
            else if (d < 31) frame(g, x, y - (d >= 22 && d < 23.5f || d >= 25 && d < 26.5f ? 1 : 0), SMIRK, ItemStack.EMPTY, 0, -1);
            else {
                frame(g, x, y, SINK + Math.min(10, (int) ((d - 31) / 2.1f)), ItemStack.EMPTY, 0, -1);
            }
        }
    }

    /** What was in it has been pulled out of its teeth, so many ticks ago: they snap shut on nothing. */
    public static boolean robbed(GuiGraphicsExtractor g, int x, int y, float at) {
        if (at >= 9) return false;
        frame(g, x + (at < 6 ? (int) at % 2 * 2 - 1 : 0), y, at < 1 ? HALF : BITE, ItemStack.EMPTY, 0, -1);
        return true;
    }

    private static void frame(GuiGraphicsExtractor g, int x, int y, int n, ItemStack held, float big, int tint) {
        g.blit(RenderPipelines.GUI_TEXTURED, FRAMES, x - 8, y - 8, n * SIZE, 0, SIZE, SIZE, SIZE * COUNT, SIZE * 2, tint);
        if (!held.isEmpty()) {
            g.pose().pushMatrix();
            g.pose().translate(x + 8, y + 10);
            g.pose().scale(big, big);
            g.item(held, -8, -8);
            g.pose().popMatrix();
        }
        g.blit(RenderPipelines.GUI_TEXTURED, FRAMES, x - 8, y - 8, n * SIZE, SIZE, SIZE, SIZE, SIZE * COUNT, SIZE * 2, tint);
    }
}
