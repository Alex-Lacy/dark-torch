package darktorch.client.relic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.relic.RelicShow;
import darktorch.relic.Relics;
import darktorch.relic.WholeArmour;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Whole Armour, alight. The Sword goes up; after a silence each of the five pieces catches on its own beat, from the shoes to the helmet,
 * as a harness of white fire in place of everything worn; then the wings open. They half fold at rest, and open at a blow or in the air.
 * At the end it goes out from the head down. What it does to the ground about them is in {@link RelicShows}.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ArchangelLook {
    private ArchangelLook() {}

    /** When each piece catches, in ticks: shoes, belt, breastplate, shield, helmet. Then the wings. */
    static final int[] BEATS = WholeArmour.BEATS;
    public static final int WINGS = 78;
    /** What the last number of a WHOLE_ARMOUR show means: it's lit; it goes out; it goes out in one last blow, along the line it's given. */
    public static final int LIT = 0, OUT = 1, LAST_BLOW = 2;
    /** In the last blow, when the Sword comes down, and when the armour starts to go out after it. */
    public static final int FALLS = 14, DARKENS = 24;
    private static final List<String> PIECES = List.of("shoes_of_peace", "belt_of_truth", "pectoral_of_righteousness", "shield_of_faith", "helmet_of_salvation");

    /** {@code age}: ticks since it was lit. {@code out}: ticks since it began to go out, less than 0 before. {@code blow}: ticks into the last blow, or less than 0. {@code wings}: how far the wings are open. */
    public record Lit(float age, float out, float blow, float wings) {}

    public static final ContextKey<Lit> LOOK = new ContextKey<>(DarkTorchMod.id("archangel"));

    /** Michael's Sword burns in its bearer's hand for as long as the armour does, from the first piece that catches. */
    public record Alight() implements ConditionalItemModelProperty {
        static final MapCodec<Alight> CODEC = MapCodec.unit(new Alight());

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
            float[] now = owner == null ? null : RelicShows.armour(owner.getId());
            return now != null && (now[1] == LIT ? now[0] >= BEATS[0] : now[1] == LAST_BLOW && now[0] < DARKENS);
        }

        @Override
        public MapCodec<Alight> type() {
            return CODEC;
        }
    }

    /** It leaves the hand while it wheels about them; but once the armour burns it does both. */
    public record Away() implements ConditionalItemModelProperty {
        static final MapCodec<Away> CODEC = MapCodec.unit(new Away());

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
            return owner != null && RelicShows.playing(owner, RelicShow.Kind.TURNING) && RelicShows.armour(owner.getId()) == null;
        }

        @Override
        public MapCodec<Away> type() {
            return CODEC;
        }
    }

    @SubscribeEvent
    public static void readings(RegisterConditionalItemModelPropertyEvent event) {
        event.register(DarkTorchMod.id("michaels_sword_alight"), Alight.CODEC);
        event.register(DarkTorchMod.id("michaels_sword_away"), Away.CODEC);
    }

    private static final class Spread {
        float at, open;
    }

    private static final Map<Player, Spread> SPREAD = new WeakHashMap<>();

    /** Whether the armour hides whatever else they wear. */
    static boolean covers(Lit lit) {
        return lit.age >= WINGS && lit.out < 0;
    }

    static void state(Player p, AvatarRenderState state, List<String> worn) {
        float[] now = RelicShows.armour(p.getId());
        if (now == null) {
            SPREAD.remove(p);
            resting(p, worn);
            return;
        }
        float age = now[1] == LIT ? now[0] : 10000, blow = now[1] == LAST_BLOW ? now[0] : -1;
        float out = now[1] == OUT ? now[0] : now[1] == LAST_BLOW ? now[0] - DARKENS : -1;
        Spread s = SPREAD.computeIfAbsent(p, q -> new Spread());
        float t = p.tickCount + state.partialTick, went = Mth.clamp(t - s.at, 0, 4);
        s.at = t;
        boolean wide = age < WINGS + 46 || state.currentSwing != null || !p.onGround() || blow >= 0;
        float to = age < WINGS || out > 0 ? 0 : wide ? 1 : 0.42f;
        s.open += (to - s.open) * (1 - (float) Math.exp(-went * (to > s.open ? 0.26f : 0.11f)));
        Lit lit = new Lit(age, out, blow, s.open);
        state.setRenderData(LOOK, lit);
        for (int i = 0; i < PIECES.size(); i++) {
            if (grown(lit, i) <= 0) continue;
            worn.remove(PIECES.get(i));
            switch (i) {
                case 0 -> state.feetEquipment = ItemStack.EMPTY;
                case 1 -> state.legsEquipment = ItemStack.EMPTY;
                case 2 -> state.chestEquipment = ItemStack.EMPTY;
                case 4 -> state.headEquipment = ItemStack.EMPTY;
                default -> {}
            }
        }
        if (covers(lit)) worn.clear();
    }

    /** Before it's lit they shine together when they're ready; afterwards they're ash grey until they can burn again. */
    private static void resting(Player p, List<String> worn) {
        long now = p.level().getGameTime();
        for (ItemStack stack : Relics.worn(p)) {
            if (!WholeArmour.pieces().contains(stack.getItem())) continue;
            int at = worn.indexOf(WornShapes.name(stack, p));
            if (at < 0) continue;
            if (now < stack.getOrDefault(Relics.COLD_UNTIL.get(), 0L)) worn.set(at, worn.get(at) + WornShapes.COLD);
            else if (stack.getOrDefault(Relics.READY.get(), false) && now >= stack.getOrDefault(Relics.SET_COLD_UNTIL.get(), 0L)) worn.set(at, worn.get(at) + WornShapes.READY);
        }
    }

    /** How much of a piece there is: it flares past its size as it catches, and goes out from the head down. */
    private static float grown(Lit lit, int piece) {
        float since = lit.age - BEATS[piece];
        if (since < 0) return 0;
        float in = since > 7 ? 1 : since < 3 ? 0.55f + 0.2f * since : 1.15f - 0.15f * (since - 3) / 4;
        if (lit.out < 0) return in;
        float gone = (lit.out - (PIECES.size() - 1 - piece) * 2.5f) / 4;
        return gone >= 1 ? 0 : in * (1 - 0.3f * Math.max(0, gone));
    }

    /** The Sword goes up to light it and for the last blow, and then comes down. */
    public static void pose(HumanoidModel<?> model, HumanoidRenderState state) {
        Lit lit = state.getRenderData(LOOK);
        if (lit == null) return;
        float up = Mth.clamp(lit.age / 12, 0, 1) * Mth.clamp((WINGS + 14 - lit.age) / 10, 0, 1), down = 0;
        if (lit.blow >= 0) {
            up = Mth.clamp(lit.blow / 9, 0, 1) * Mth.clamp((44 - lit.blow) / 10, 0, 1);
            down = Mth.clamp((lit.blow - FALLS + 2) / 3, 0, 1);
        }
        if (up <= 0) return;
        up = up * up * (3 - 2 * up);
        model.rightArm.xRot = Mth.lerp(up, model.rightArm.xRot, Mth.lerp(down, lit.blow >= 0 ? -3.35f : -3.0f, -0.55f));
        model.rightArm.yRot = Mth.lerp(up, model.rightArm.yRot, down * -0.25f);
        model.rightArm.zRot = Mth.lerp(up, model.rightArm.zRot, 0.06f);
        if (lit.blow >= 0) {
            model.leftArm.xRot = Mth.lerp(up * 0.8f, model.leftArm.xRot, 0.5f);
            model.leftArm.zRot = Mth.lerp(up * 0.8f, model.leftArm.zRot, -0.5f);
        }
    }

    static void submit(PoseStack pose, SubmitNodeCollector out, HumanoidModel<?> wearer, HumanoidRenderState s, boolean slim) {
        Lit lit = s.getRenderData(LOOK);
        if (lit == null) return;
        for (int i = 0; i < PIECES.size(); i++) {
            float grown = grown(lit, i);
            if (grown > 0) WornShapes.submit(pose, out, wearer, s, "archangel_" + (i + 1), slim, LightCoordsUtil.FULL_BRIGHT, grown);
        }
        float came = Mth.clamp((lit.age - WINGS + 3) / 6, 0, 1) * (lit.out < 0 ? 1 : Mth.clamp(1 - (lit.out - 8) / 5, 0, 1));
        // They breathe, a little.
        if (came > 0) WornShapes.between(pose, out, wearer, s, "archangel_wings", "archangel_wings_open", lit.wings * (0.96f + 0.04f * Mth.sin(s.ageInTicks * 0.11f)), LightCoordsUtil.FULL_BRIGHT, came);
    }
}
