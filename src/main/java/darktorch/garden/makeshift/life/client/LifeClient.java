package darktorch.garden.makeshift.life.client;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.MakeshiftParticles;
import darktorch.garden.makeshift.client.pose.TripPoses;
import darktorch.garden.makeshift.life.Life;
import darktorch.garden.makeshift.life.LifeActs;
import darktorch.garden.makeshift.life.PageMessage;
import java.util.List;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.jspecify.annotations.Nullable;

/** The client's side of living with makeshifts: the page, its two settings and where they can be set, the dots shaking in the hand, and the sounds that go with each thing they are seen doing. */
@Mod(value = DarkTorchMod.MODID, dist = Dist.CLIENT)
public final class LifeClient {
    /** How much is left of a sound with the quiet setting on. */
    private static final float SOFT = 0.3f;

    public LifeClient(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, LifeConfig.SPEC, "darktorch-makeshifts-client.toml");
        // The mod's own list of settings, off its button in the list of mods, so that these two can be set before any world is opened.
        if (container.getCustomExtension(IConfigScreenFactory.class).isEmpty()) container.registerExtensionPoint(IConfigScreenFactory.class, (mod, before) -> new ConfigurationScreen(mod, before));
        PageMessage.opens = found -> Minecraft.getInstance().gui.setScreen(new PageScreen(found));
    }

    /** One sound, this far into an act, or none for some. */
    private record Cue(int act, float at, Function<Makeshift, @Nullable SoundEvent> sound, float loud, float high) {}

    private static Function<Makeshift, @Nullable SoundEvent> of(int place, Function<SoundType, SoundEvent> which) {
        return m -> {
            BlockState b = m.block(place);
            return which.apply(b == null ? SoundType.WOOL : b.getSoundType(m.level(), m.blockPosition(), m));
        };
    }

    private static Function<Makeshift, @Nullable SoundEvent> falls(int place, Function<SoundType, SoundEvent> which) {
        return m -> m.family(BELLY) == Family.STAR || m.family(BELLY) == Family.NIGHT || m.family(BELLY) == Family.DREAM ? null : of(place, which).apply(m);
    }

    private static final int FEET = Makeshift.FEET, BELLY = Makeshift.BELLY, HEAD = Makeshift.HEAD;

    /** The waking is half as loud as the rest, as it may be the first anyone hears of one. */
    private static final List<Cue> CUES = List.of(
            new Cue(LifeActs.WAKE, 11, m -> SoundEvents.CHICKEN_EGG, 0.4f, 1.1f),
            new Cue(LifeActs.WAKE, 17, of(FEET, SoundType::getStepSound), 0.4f, 1.2f), new Cue(LifeActs.WAKE, 18.4f, of(BELLY, SoundType::getStepSound), 0.4f, 1.3f), new Cue(LifeActs.WAKE, 19.8f, of(HEAD, SoundType::getStepSound), 0.4f, 1.5f),
            new Cue(LifeActs.WAKE, 36, m -> SoundEvents.WOOL_PLACE, 0.2f, 1.7f), new Cue(LifeActs.WAKE, 39.5f, m -> SoundEvents.WOOL_PLACE, 0.2f, 1.9f),
            new Cue(LifeActs.GET_UP, 6, of(FEET, SoundType::getPlaceSound), 0.6f, 1.2f), new Cue(LifeActs.GET_UP, 25, m -> SoundEvents.WOOL_PLACE, 0.3f, 1.7f), new Cue(LifeActs.GET_UP, 28.5f, m -> SoundEvents.WOOL_PLACE, 0.3f, 1.9f),
            new Cue(LifeActs.HOP_ON, 7, of(HEAD, SoundType::getPlaceSound), 0.6f, 1.3f),
            new Cue(LifeActs.SLEEP, 13, of(FEET, SoundType::getStepSound), 0.4f, 0.9f), new Cue(LifeActs.SLEEP, 14.4f, of(BELLY, SoundType::getStepSound), 0.4f, 0.9f), new Cue(LifeActs.SLEEP, 20, of(HEAD, SoundType::getPlaceSound), 0.4f, 0.8f),
            new Cue(LifeActs.ROUSE, 6, of(HEAD, SoundType::getStepSound), 0.5f, 1.4f),
            new Cue(LifeActs.SWAP + FEET, 7, of(FEET, SoundType::getPlaceSound), 0.7f, 1.2f), new Cue(LifeActs.SWAP + BELLY, 7, of(BELLY, SoundType::getPlaceSound), 0.7f, 1.2f), new Cue(LifeActs.SWAP + HEAD, 7, of(HEAD, SoundType::getPlaceSound), 0.7f, 1.2f),
            new Cue(LifeActs.SWAP + FEET, 16, of(FEET, SoundType::getStepSound), 0.5f, 1.3f), new Cue(LifeActs.SWAP + BELLY, 15, of(BELLY, SoundType::getHitSound), 0.5f, 1.4f), new Cue(LifeActs.SWAP + HEAD, 15, of(HEAD, SoundType::getHitSound), 0.6f, 1.6f),
            new Cue(LifeActs.GO_IN, 14, m -> SoundEvents.CHICKEN_EGG, 0.5f, 1.5f),
            // One goes down later than most, and one never comes to the ground at all.
            new Cue(LifeActs.TRIP, 6, falls(HEAD, SoundType::getFallSound), 0.7f, 1.1f), new Cue(LifeActs.TRIP, TripPoses.TOPPLED, m -> m.family(BELLY) == Family.NIGHT ? of(BELLY, SoundType::getFallSound).apply(m) : null, 1, 0.7f),
            new Cue(LifeActs.TRIP, 8, m -> m.family(BELLY) == Family.STAR ? SoundEvents.AMETHYST_BLOCK_CHIME : null, 0.5f, 1.6f),
            new Cue(LifeActs.SITS_DOWN, 6, of(FEET, SoundType::getPlaceSound), 0.5f, 1.1f), new Cue(LifeActs.STANDS_UP, 3, of(FEET, SoundType::getStepSound), 0.4f, 1.4f),
            new Cue(LifeActs.GREET, 6, of(FEET, SoundType::getStepSound), 0.6f, 1.4f), new Cue(LifeActs.GREET, 11, of(FEET, SoundType::getStepSound), 0.6f, 1.5f),
            new Cue(LifeActs.SEE, 7, of(FEET, SoundType::getStepSound), 0.5f, 1.4f), new Cue(LifeActs.SEE, 12, of(FEET, SoundType::getStepSound), 0.5f, 1.5f));

    @EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
    static final class Events {
        /** How far each was into which act, a tick ago. */
        private static final WeakHashMap<Makeshift, float[]> WAS = new WeakHashMap<>();

        @SubscribeEvent
        static void tick(ClientTickEvent.Post e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.isPaused()) return;
            for (var each : mc.level.entitiesForRendering()) if (each instanceof Makeshift m) listen(mc.level, m);
        }

        private static void listen(ClientLevel level, Makeshift m) {
            int act = m.act();
            float now = m.into(0);
            float[] was = WAS.computeIfAbsent(m, k -> new float[] {act, now});
            float from = was[0] == act && was[1] <= now ? was[1] : -1;
            was[0] = act;
            was[1] = now;
            // One that only now came into sight has been at it a while.
            if (act < LifeActs.STACK || act > LifeActs.STANDS_UP || now - from > 20) return;
            for (Cue c : CUES) if (c.act == act && from < c.at && c.at <= now && c.sound.apply(m) instanceof SoundEvent s) level.playLocalSound(m, s, SoundSource.NEUTRAL, c.loud, c.high);
            if (act == LifeActs.WAKE && from < 11 && now >= 11 && !LifeConfig.NO_POP.get()) for (int i = 0; i < 10; i++) {
                double a = i * Math.PI / 5;
                level.addParticle(MakeshiftParticles.SOOT_PUFF, m.getX() + Math.cos(a) * 0.6, m.getY() + 0.2 + i % 3 * 0.7, m.getZ() + Math.sin(a) * 0.6, Math.cos(a) * 0.05, 0.02, Math.sin(a) * 0.05);
            }
        }

        /** How far the dots go from side to side in the hand, and how many times, when they won't go on to what they were used on. */
        private static final float SHAKE = 0.13f, TIMES = 3;

        @SubscribeEvent
        static void held(RegisterClientExtensionsEvent e) {
            e.registerItem(new IClientItemExtensions() {
                @Override
                public boolean applyForgeHandTransform(PoseStack pose, PlayerRenderState player, HumanoidArm arm, ItemStack held, float partial, float equip, float swing) {
                    LocalPlayer p = Minecraft.getInstance().player;
                    float left = p == null ? 0 : p.getCooldowns().getCooldownPercent(held, partial);
                    if (left > 0) pose.translate(SHAKE * left * Mth.sin((1 - left) * TIMES * Mth.TWO_PI), 0, 0);
                    // And then it is held as anything is.
                    return false;
                }
            }, Life.ITEM.get());
        }

        /** Whatever sounds where a makeshift is, is taken to be its own. */
        @SubscribeEvent
        static void sound(PlaySoundEvent e) {
            SoundInstance s = e.getSound();
            ClientLevel level = Minecraft.getInstance().level;
            if (s == null || level == null || s.getSource() != SoundSource.NEUTRAL || !LifeConfig.QUIET.get() || s instanceof Softer) return;
            AABB at = AABB.ofSize(new Vec3(s.getX(), s.getY(), s.getZ()), 1, 2, 1);
            if (!s.isRelative() && !level.getEntitiesOfClass(Makeshift.class, at).isEmpty()) e.setSound(new Softer(s));
        }
    }

    /** Another sound, and less of it. */
    private record Softer(SoundInstance of) implements SoundInstance {
        @Override
        public Identifier getIdentifier() {
            return of.getIdentifier();
        }

        @Override
        public WeighedSoundEvents getOrResolve(SoundManager manager) {
            return of.getOrResolve(manager);
        }

        @Override
        public WeighedSoundEvents getSoundEvent() {
            return of.getSoundEvent();
        }

        @Override
        public Sound getSound() {
            return of.getSound();
        }

        @Override
        public SoundSource getSource() {
            return of.getSource();
        }

        @Override
        public boolean isLooping() {
            return of.isLooping();
        }

        @Override
        public boolean isRelative() {
            return of.isRelative();
        }

        @Override
        public int getDelay() {
            return of.getDelay();
        }

        @Override
        public float getVolume() {
            return of.getVolume() * SOFT;
        }

        @Override
        public float getPitch() {
            return of.getPitch();
        }

        @Override
        public double getX() {
            return of.getX();
        }

        @Override
        public double getY() {
            return of.getY();
        }

        @Override
        public double getZ() {
            return of.getZ();
        }

        @Override
        public Attenuation getAttenuation() {
            return of.getAttenuation();
        }
    }
}
