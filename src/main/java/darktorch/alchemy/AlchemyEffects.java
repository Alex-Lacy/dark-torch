package darktorch.alchemy;

import darktorch.DarkTorchMod;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.InstantaneousMobEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** The gifts and hurts that the game has no effect of its own for (alchemy-spec.md section 3.4). A hurt often leans on one of the game's: that one is put on with it, unseen. */
public final class AlchemyEffects {
    private AlchemyEffects() {}

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, DarkTorchMod.MODID);

    // Gifts.
    public static final DeferredHolder<MobEffect, MobEffect> SHINING = plain("shining", MobEffectCategory.BENEFICIAL, Virtue.LIGHT), UNNOTICED = plain("unnoticed", MobEffectCategory.BENEFICIAL, Virtue.DARK),
            LIVE_COALS = plain("live_coals", MobEffectCategory.BENEFICIAL, Virtue.FIRE), KEEN_SIGHT = plain("keen_sight", MobEffectCategory.BENEFICIAL, Virtue.SIGHT);
    public static final DeferredHolder<MobEffect, MobEffect> STEADFAST = EFFECTS.register("steadfast", () -> new Plain(MobEffectCategory.BENEFICIAL, Virtue.HARDNESS.colour)
            .addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, DarkTorchMod.id("effect.steadfast"), AttributeModifier.Operation.ADD_VALUE, amp -> 0.5));
    /** Sight with blood in it. Whose is kept beside it ({@link Scent}), since an effect can't say. */
    public static final DeferredHolder<MobEffect, MobEffect> SCENT = EFFECTS.register("scent", () -> new Plain(MobEffectCategory.BENEFICIAL, 0xB4202C));

    // Hurts.
    public static final DeferredHolder<MobEffect, MobEffect> LIFTED = plain("lifted", MobEffectCategory.HARMFUL, Virtue.LIGHTNESS), BLINDED = plain("blinded", MobEffectCategory.HARMFUL, Virtue.DARK),
            ALIGHT = plain("alight", MobEffectCategory.HARMFUL, Virtue.FIRE), SEEN = plain("seen", MobEffectCategory.HARMFUL, Virtue.SIGHT);
    public static final DeferredHolder<MobEffect, MobEffect> DAYLIT = EFFECTS.register("daylit", Daylit::new);
    public static final DeferredHolder<MobEffect, MobEffect> STIFF = EFFECTS.register("stiff", () -> new Plain(MobEffectCategory.HARMFUL, Virtue.HARDNESS.colour)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, DarkTorchMod.id("effect.stiff"), -0.15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.ATTACK_SPEED, DarkTorchMod.id("effect.stiff"), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, amp -> -0.1)
            .addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, DarkTorchMod.id("effect.stiff"), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, amp -> -0.7));
    public static final DeferredHolder<MobEffect, MobEffect> MERCY = EFFECTS.register("mercy", Mercy::new);

    private static final Set<DeferredHolder<MobEffect, MobEffect>> HURTS = Set.of(LIFTED, BLINDED, ALIGHT, SEEN, DAYLIT, STIFF), BOSSES_FEEL = Set.of(ALIGHT, DAYLIT);

    /** Seconds of each hurt at I, II and III. */
    static final int[] LIFTS = {2, 3, 4}, BURNS = {6, 10, 15}, LIGHTS = {10, 20, 30}, STIFFENS = {10, 15, 20}, SHOWS = {30, 60, 120}, DAZES = {10, 15, 20};
    /** How much of a creature's time in the dark a player gets: 5, 8 and 12 seconds. */
    private static final double[] PLAYERS = {5 / 10.0, 8 / 15.0, 12 / 20.0};
    private static final double[] UNSEEN = {0.7, 0.45, 0.2};
    private static final double DAZED_SEES = 0.4;
    private static final int LIFT = 2;

    private static DeferredHolder<MobEffect, MobEffect> plain(String id, MobEffectCategory category, Virtue v) {
        return EFFECTS.register(id, () -> new Plain(category, v.colour));
    }

    private static class Plain extends MobEffect {
        Plain(MobEffectCategory category, int colour) {
            super(category, colour);
        }
    }

    /** The undead burn in it as if in the sun. */
    private static final class Daylit extends MobEffect {
        Daylit() {
            super(MobEffectCategory.HARMFUL, Virtue.LIGHT.colour);
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int left, int amplifier) {
            return left % 20 == 0;
        }

        @Override
        public boolean applyEffectTick(ServerLevel level, LivingEntity who, int amplifier) {
            if (who.typeHolder().is(EntityTypeTags.UNDEAD)) who.igniteForSeconds(2);
            return true;
        }
    }

    /** Heals the living and harms the undead by the same: 4, 8 or 12, less toward the edge of a splash, and a quarter of it on an arrow. */
    private static final class Mercy extends InstantaneousMobEffect {
        Mercy() {
            super(MobEffectCategory.BENEFICIAL, Virtue.MERCY.colour);
        }

        private static void give(ServerLevel level, @Nullable Entity source, @Nullable Entity owner, LivingEntity who, double amount) {
            if (Blood.boss(who)) return;
            if (!who.isInvertedHealAndHarm()) who.heal((float) amount);
            else who.hurtServer(level, source == null ? who.damageSources().magic() : who.damageSources().indirectMagic(source, owner), (float) amount);
        }

        /** Only an arrow puts it on somebody as if it lasted. */
        @Override
        public boolean applyEffectTick(ServerLevel level, LivingEntity who, int amplifier) {
            give(level, null, null, who, amplifier + 1);
            return true;
        }

        @Override
        public void applyInstantaneousEffect(ServerLevel level, @Nullable Entity source, @Nullable Entity owner, LivingEntity who, int amplifier, double scale) {
            give(level, source, owner, who, 4 * (amplifier + 1) * scale);
        }
    }

    static void register(IEventBus modBus, IEventBus gameBus) {
        EFFECTS.register(modBus);
        gameBus.addListener(AlchemyEffects::bosses);
        gameBus.addListener(AlchemyEffects::struck);
        gameBus.addListener(AlchemyEffects::noticed);
        gameBus.addListener(AlchemyEffects::burns);
    }

    // ---- Hurts ----

    private static boolean in(Set<DeferredHolder<MobEffect, MobEffect>> set, Holder<MobEffect> effect) {
        for (var e : set) if (effect.is(e)) return true;
        return false;
    }

    private static boolean lowering;

    /** A boss feels fire and light one strength lower, and no other hurt. */
    private static void bosses(MobEffectEvent.Applicable event) {
        MobEffectInstance is = event.getEffectInstance();
        LivingEntity who = event.getEntity();
        if (lowering || is == null || !in(HURTS, is.getEffect()) || !Blood.boss(who)) return;
        event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        int amp = is.getAmplifier();
        if (amp == 0 || amp > 2 || !in(BOSSES_FEEL, is.getEffect()) || who.level().isClientSide()) return;
        int[] secs = is.is(ALIGHT) ? BURNS : LIGHTS;
        lowering = true;
        try {
            who.addEffect(new MobEffectInstance(is.getEffect(), is.getDuration() * secs[amp - 1] / secs[amp], amp - 1), event.getEffectSource());
        } finally {
            lowering = false;
        }
    }

    private static void struck(MobEffectEvent.Added event) {
        MobEffectInstance is = event.getEffectInstance();
        LivingEntity who = event.getEntity();
        if (who.level().isClientSide() || !in(HURTS, is.getEffect())) return;
        int lasts = is.getDuration(), amp = Math.clamp(is.getAmplifier(), 0, 2);
        if (is.is(LIFTED)) with(who, MobEffects.LEVITATION, lasts, LIFT);
        else if (is.is(SEEN) || is.is(DAYLIT)) with(who, MobEffects.GLOWING, lasts, 0);
        else if (is.is(ALIGHT)) who.setRemainingFireTicks(Math.max(who.getRemainingFireTicks(), lasts));
        else if (is.is(BLINDED)) {
            if (who instanceof Player) with(who, MobEffects.BLINDNESS, (int) (lasts * PLAYERS[amp]), 0);
            else if (who instanceof Mob mob) {
                mob.setTarget(null);
                if (mob.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                mob.getNavigation().stop();
            }
        }
    }

    private static void with(LivingEntity who, Holder<MobEffect> effect, int lasts, int amp) {
        who.addEffect(new MobEffectInstance(effect, lasts, amp, false, false, false));
    }

    // ---- Noticing ----

    private static void noticed(LivingEvent.LivingVisibilityEvent event) {
        MobEffectInstance hidden = event.getEntity().getEffect(UNNOTICED);
        if (hidden != null && !(event.getLookingEntity() instanceof Player)) event.modifyVisibility(UNSEEN[Math.clamp(hidden.getAmplifier(), 0, 2)]);
        if (event.getLookingEntity() instanceof LivingEntity looks && !(looks instanceof Player) && looks.hasEffect(BLINDED)) event.modifyVisibility(DAZED_SEES);
    }

    /** Live Coals: whatever strikes you in melee catches fire, for 3 seconds or 6. */
    private static void burns(LivingDamageEvent.Post event) {
        MobEffectInstance coals = event.getEntity().getEffect(LIVE_COALS);
        if (coals != null && event.getSource().getDirectEntity() instanceof LivingEntity by && by == event.getSource().getEntity() && by != event.getEntity()) by.igniteForSeconds(coals.getAmplifier() == 0 ? 3 : 6);
    }
}
