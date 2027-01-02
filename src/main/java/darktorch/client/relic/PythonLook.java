package darktorch.client.relic;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.relic.HodArms;
import darktorch.relic.Relics;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * The Python works in the hand: it kicks, the hammer falls and is cocked again as the cylinder turns, and a reload swings the
 * cylinder out, tips the empties away and puts six in, one at a time.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class PythonLook {
    private PythonLook() {}

    private static final String[] PARTS = {"frame", "cylinder", "hammer", "trigger", "round", "case"};
    private static final int FRAME = 0, CYLINDER = 1, HAMMER = 2, TRIGGER = 3, ROUND = 4, CASE = 5;

    /** What each holder's gun was last seen to hold, and when it last went off. */
    private static final Map<LivingEntity, Seen> SEEN = new WeakHashMap<>();

    private static final class Seen {
        int rounds = -1;
        double fired = -1000;
    }

    private record Part(ItemQuads quads, Supplier<Vector3fc[]> extents) {}

    private record Gun(List<Part> parts, ModelRenderProperties held, Matrix4fc base) implements ItemModel {
        @Override
        public void update(ItemStackRenderState out, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext context, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            out.appendModelIdentityElement(this);
            out.setAnimated();
            LivingEntity holder = owner == null ? null : owner.asLivingEntity();
            int rounds = HodArms.rounds(stack);
            double now = level == null ? 0 : level.getGameTime() + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false), age = 1000, loading = -1;
            if (holder != null) {
                Seen seen = SEEN.computeIfAbsent(holder, h -> new Seen());
                if (rounds < seen.rounds) seen.fired = now;
                seen.rounds = rounds;
                age = now - seen.fired;
                double left = stack.getOrDefault(Relics.RESTS_UNTIL.get(), 0L) - now;
                if (left > 0 && left <= HodArms.RELOAD) loading = 1 - left / HodArms.RELOAD;
            }
            boolean mine = context.firstPerson();
            // The kick: up at once, and down slower than it came.
            float kick = (float) (age < 1.2 ? age / 1.2 : Math.max(0, 1 - (age - 1.2) / 7));
            kick *= kick;
            Matrix4f gun = new Matrix4f(base);
            turn(gun, 8, 4.5f, 11, kick * (mine ? 24 : 14), 1, 0, 0);
            gun.translate(0, 0, kick * 0.09f);
            float swing = 0;
            if (loading >= 0) {
                swing = step(loading, 0.02, 0.1) * (1 - step(loading, 0.88, 0.95));
                // Up on its heel to empty it, then over and down to fill it.
                float up = step(loading, 0.04, 0.12) * (1 - step(loading, 0.2, 0.28)), over = step(loading, 0.2, 0.3) * (1 - step(loading, 0.86, 0.95));
                turn(gun, 8, 6, 9, up * 48 - over * 16, 1, 0, 0);
                turn(gun, 8, 8, 6, (up + over) * (mine ? -14 : -6), 0, 0, 1);
                if (mine) gun.translate(-0.1f * (up + over), 0.1f * (up + over), 0);
            }
            put(out, context, FRAME, gun);

            // It's cocked between shots, and the cylinder turns as the hammer comes back.
            float cocks = rounds > 0 && loading < 0 ? step(age, 4.5, 8.5) : loading > 0.95 ? step(loading, 0.95, 1) : 0;
            put(out, context, HAMMER, turn(new Matrix4f(gun), 8, 9.46f, 9.35f, 34 * cocks, 1, 0, 0));
            put(out, context, TRIGGER, turn(new Matrix4f(gun), 8, 7.2f, 6.81f, -18 * (float) Math.max(0, 1 - age / 4), 1, 0, 0));

            Matrix4f crane = turn(new Matrix4f(gun), 7.57f, 6.97f, 4.72f, 112 * swing, 0, 0, 1);
            float turned = loading >= 0 ? 0 : -60 * (HodArms.ROUNDS - rounds - 1 + cocks);
            turn(crane, 8, 9, 6.005f, turned, 0, 0, 1);
            put(out, context, CYLINDER, crane);
            if (loading < 0) return;
            for (int i = 0; i < HodArms.ROUNDS; i++) {
                Matrix4f one = turn(new Matrix4f(crane), 8, 9, 6.005f, -60 * i, 0, 0, 1);
                // The empties slide out together and drop away.
                double gone = (loading - 0.12 - 0.004 * i) / 0.1;
                if (i >= rounds && gone < 1) {
                    float k = (float) Math.max(0, gone);
                    put(out, context, CASE, one.translate(0, 0, k * 0.5f));
                    continue;
                }
                double in = i < rounds ? 1 : (loading - 0.28 - 0.09 * (i - rounds)) / 0.07;
                if (in > 0) {
                    float k = (float) Mth.smoothstep((float) Math.min(1, in));
                    put(out, context, ROUND, one.translate(0, 0, (1 - k) * 0.3f));
                }
            }
        }

        private void put(ItemStackRenderState out, ItemDisplayContext context, int part, Matrix4f at) {
            ItemStackRenderState.LayerRenderState layer = out.newLayer();
            layer.setExtents(parts.get(part).extents);
            layer.setLocalTransform(at);
            held.applyToLayer(layer, context);
            layer.setQuads(parts.get(part).quads);
        }
    }

    private static float step(double t, double from, double to) {
        return (float) Mth.smoothstep((float) Math.clamp((t - from) / (to - from), 0, 1));
    }

    /** Turns what follows about a point given in the model's own sixteenths. */
    private static Matrix4f turn(Matrix4f m, float x, float y, float z, float degrees, float ax, float ay, float az) {
        return m.translate(x / 16, y / 16, z / 16).rotate(degrees * Mth.DEG_TO_RAD, ax, ay, az).translate(-x / 16, -y / 16, -z / 16);
    }

    public record Unbaked() implements ItemModel.Unbaked {
        static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        private static Identifier at(String part) {
            return DarkTorchMod.id("item/relic/colt_python/" + part);
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
            resolver.markDependency(at("held"));
            for (String part : PARTS) resolver.markDependency(at(part));
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
            var baker = context.blockModelBaker();
            List<Part> parts = new ArrayList<>();
            for (String part : PARTS) {
                var model = baker.getModel(at(part));
                var quads = model.bakeTopGeometry(model.getTopTextureSlots(), baker, BlockModelRotation.IDENTITY).getAll();
                parts.add(new Part(ItemQuads.split(quads), Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(quads))));
            }
            var held = baker.getModel(at("held"));
            return new Gun(parts, ModelRenderProperties.fromResolvedModel(baker, held, held.getTopTextureSlots()), new Matrix4f(transformation));
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }

    /** How long ago someone's went off, as far as has been seen here. */
    private static double since(@Nullable LivingEntity holder) {
        Seen seen = holder == null || holder.level() == null ? null : SEEN.get(holder);
        return seen == null ? 1000 : holder.level().getGameTime() - seen.fired;
    }

    private static final class Hands implements IClientItemExtensions {
        /** Held out at arm's length for a while after a shot, and down at the side otherwise. */
        @Override
        public HumanoidModel.@Nullable ArmPose getArmPose(LivingEntity holder, InteractionHand hand, ItemStack stack) {
            return since(holder) < 30 ? HumanoidModel.ArmPose.BOW_AND_ARROW : null;
        }

        private int drawnFrom = -1;
        private boolean up;

        /** The game drops whatever you've just used out of sight and brings it back. Once it's drawn, this one stays up until you put it away. */
        @Override
        public boolean applyForgeHandTransform(PoseStack pose, PlayerRenderState state, HumanoidArm arm, ItemStack stack, float partial, float lowered, float swing) {
            var player = Minecraft.getInstance().player;
            int slot = player == null ? -1 : player.getInventory().getSelectedSlot();
            if (slot != drawnFrom) {
                drawnFrom = slot;
                up = false;
            }
            if (lowered < 0.01f) up = true;
            if (!up) return false;
            pose.translate(arm == HumanoidArm.RIGHT ? 0.56f : -0.56f, -0.52f, -0.72f);
            return true;
        }
    }

    @SubscribeEvent
    public static void hands(RegisterClientExtensionsEvent event) {
        event.registerItem(new Hands(), Relics.SIDEARM.get());
    }

    @SubscribeEvent
    public static void models(RegisterItemModelsEvent event) {
        event.register(DarkTorchMod.id("python"), Unbaked.CODEC);
    }
}
