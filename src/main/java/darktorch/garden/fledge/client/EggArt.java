package darktorch.garden.fledge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.client.FledgeEggAnimations;
import darktorch.client.FledgeEggModel;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.jspecify.annotations.Nullable;

/** Draws an egg as its trip has made it, in a nest or in the basket. */
final class EggArt {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("garden_fledge_egg"), "main");
    /** The ticks of hatching at which each crack jumps out (spec 4.6). */
    private static final float FIRST = 62, SECOND = 72, THIRD = 78;
    /** The fallen shell shrinks away between these, so that nothing lies about the chick when its crown comes. The plate goes as it falls, or it would lie in the chick. */
    private static final float SHELL_GOES = 163, SHELL_GONE = 174, PLATE_GOES = 152, PLATE_GONE = 157;
    /** An eye looking out takes this long (ticks). */
    static final float PEEPS = 48;

    private final Egg model;

    EggArt(EntityModelSet models) {
        model = new Egg(models.bakeLayer(LAYER));
    }

    /** The pose is the model's own, with y down and the egg's foot at 24. */
    void submit(EggState s, PoseStack pose, SubmitNodeCollector to, int light) {
        if (s.hatch >= SHELL_GONE) return;
        layer(s, pose, to, 0, "", light, -1);
        if (!s.egg) return;
        EggLook look = s.look;
        if (look.fill() != null && look.filled() > 0) {
            if (look.under() != null && look.filled() < EggLook.FULL) layer(s, pose, to, 1, "_fill" + EggLook.FULL, light, Palette.of(look.under()).body());
            layer(s, pose, to, 2, "_fill" + look.filled(), light, Palette.of(look.fill()).body());
        }
        String kept = EggLook.keptSkin(s.kept);
        if (kept != null) layer(s.tip > 0 ? larger(s) : s, pose, to, 3, "_kept_" + kept, light, -1);
        // The second mark is smaller, on its side. A build without a picture for it shows only the first.
        String also = EggLook.keptSkin(s.also);
        if (also != null && drawn("garden_fledge_egg_also_" + also)) layer(s, pose, to, 3, "_also_" + also, light, -1);
        int crack = crack(s);
        if (crack > 0) layer(s, pose, to, 4, "_crack" + crack, light, -1);
    }

    /** How much larger the mark that's up is on an egg that's tipped over all the way. */
    private static final float LARGER = 0.35f;

    private static EggState larger(EggState s) {
        EggState b = new EggState();
        b.look = s.look;
        b.basket = s.basket;
        b.straps = s.straps;
        b.clock = s.clock;
        b.peep = s.peep;
        b.turn = s.turn;
        b.rock = s.rock;
        b.hatch = s.hatch;
        b.big = 1 + LARGER * s.tip;
        return b;
    }

    private static final Map<String, Boolean> DRAWN = new HashMap<>();

    private static boolean drawn(String name) {
        return DRAWN.computeIfAbsent(name, n -> Minecraft.getInstance().getResourceManager().getResource(BirdArt.skin(n)).isPresent());
    }

    static void forget() {
        DRAWN.clear();
    }

    private void layer(EggState s, PoseStack pose, SubmitNodeCollector to, int order, String name, int light, int tint) {
        to.order(order).submitModel(model, s, pose, RenderTypes.entityCutout(BirdArt.skin("garden_fledge_egg" + name)), light, OverlayTexture.NO_OVERLAY, tint, null, 0);
    }

    private static int crack(EggState s) {
        if (s.hatch >= THIRD) return 3;
        return Math.max(s.look.crack(), s.hatch >= SECOND ? 2 : s.hatch >= FIRST ? 1 : 0);
    }

    private static final class Egg extends FledgeEggModel {
        private final ModelPart egg, plate, basket, straps;
        private final BirdArt.Clip ride, askew, peep, turn, rock, hatch;
        private @Nullable Object posed;

        Egg(ModelPart root) {
            super(root);
            egg = root.getChild("egg");
            plate = egg.getChild("plate");
            basket = root.getChild("basket");
            straps = root.getChild("straps");
            ride = BirdArt.Clip.of(FledgeEggAnimations.RIDE, root);
            askew = BirdArt.Clip.of(FledgeEggAnimations.CAP_ASKEW, root);
            peep = BirdArt.Clip.of(FledgeEggAnimations.PEEP, root);
            turn = BirdArt.Clip.of(FledgeEggAnimations.TURN, root);
            rock = BirdArt.Clip.of(FledgeEggAnimations.WOBBLE_SMALL, root);
            hatch = BirdArt.Clip.of(FledgeEggAnimations.HATCH, root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            if (posed == state) return;
            posed = state;
            super.setupAnim(state);
            if (!(state instanceof EggState s)) return;
            egg.visible = s.egg;
            basket.visible = s.basket;
            straps.visible = s.basket && s.straps;
            plate.visible = crack(s) >= 2;
            if (s.big > 1) {
                ModelPart cap = egg.getChild("egg_cap");
                cap.xScale *= s.big;
                cap.zScale *= s.big;
                // Clear of the cap it's a mark on.
                cap.yScale *= 1.04f;
            }
            if (s.basket) ride.at(s.clock, 1);
            if (s.hatch >= 0) {
                hatch.at(Math.min(s.hatch, hatch.ticks()), 1);
                // An askew cap rights itself as the first tap comes.
                if (s.look.askew()) askew.at(0, 1 - BirdArt.ramp(s.hatch, FIRST, SECOND));
                float left = 1 - BirdArt.ramp(s.hatch, SHELL_GOES, SHELL_GONE);
                egg.xScale *= left;
                egg.yScale *= left;
                egg.zScale *= left;
                plate.xScale = plate.yScale = plate.zScale = 1 - BirdArt.ramp(s.hatch, PLATE_GOES, PLATE_GONE);
                return;
            }
            if (s.look.askew()) askew.at(0, 1);
            if (s.peep >= 0 && s.peep < PEEPS) peep.at(s.peep, 1);
            if (s.turn >= 0 && s.turn < turn.ticks()) turn.at(s.turn, 1);
            if (s.rock >= 0 && s.rock < rock.ticks()) rock.at(s.rock, 1);
        }
    }
}
