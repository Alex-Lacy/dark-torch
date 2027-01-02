package darktorch.relic;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Michael's Sword (abyss-relics.md 19.3, build-entries/07-tiferet.md) and the Whole Armour it lights (build-entries/13-crafted-and-sets.md,
 * relics/round-2027-01-02-d.md section 10). AL: "your armor igniting, like you gain full Michael armor."
 *
 * <p>The Sword: 10 damage at sword speed, fireproof, hard-wearing, mended with gold. What it hits burns; the undead take half again. A
 * full-strength swing strikes everything within 3.5 blocks at three quarters. Used, it wheels about you for 6 seconds, burning what comes
 * within 3 blocks each second and destroying arrows, and you can't swing it meanwhile; once a minute. What dies by it or its fire leaves
 * only ash and experience (a boss keeps its drops).
 *
 * <p>The set: the Belt of Truth, the Shoes of Peace, the Shield of Faith, the Helmet of Salvation and the Pectoral of Righteousness worn
 * together for 10 minutes, and the Sword in hand: sneak and use. A second and a half of silence, a rush of wind 10 blocks out, the pieces
 * catch one by one; then until 90 seconds from the lighting: the best armour (netherite with Protection IV), the Turning the whole time
 * with the Sword still swinging, nothing moves, slows or lifts you, the undead within 12 blocks burn, and every hostile thing within 96
 * comes. None of the pieces comes off. Then all six go cold: each piece's own powers come back after 20 minutes (the Sword is a plain
 * sword till then), the set after an hour. The cold is on each piece. Dying while it burns puts it out, and the pieces drop cold.
 *
 * <p>Built without wings and without a final swing (both open with AL). The look is the visuals thread's: it draws from the
 * WHOLE_ARMOUR show (with 0 at lighting for BURN ticks, 1 when it goes out) and from each stack's READY, COLD_UNTIL and SET_COLD_UNTIL.
 * Numbers provisional, for Balance.
 */
public final class WholeArmour {
    private WholeArmour() {}

    // ---- The Sword ----

    public static final ToolMaterial MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 4062, 9, 4, 15, ItemTags.GOLD_TOOL_MATERIALS);
    /** 1 + 5 + the material's 4: 10. */
    public static final float BASELINE = 5;
    public static final float UNDEAD = 1.5f, ROUND = 3.5f, ROUND_SHARE = 0.75f;
    /** How long what it hits burns, in seconds; the Turning's reach, harm a second and length; how often it may be used. */
    public static final int BURNS = 5, TURNING = 20 * 6, TURN_EVERY = 20 * 60;
    public static final float TURN_REACH = 3, TURN_HARM = 4;

    // ---- The set ----

    /** Worn together this long before it can be lit. */
    public static final int TOGETHER = 20 * 60 * 10;
    /** From the lighting: the silence, then the wind; the pieces catch on these beats (shoes, belt, breastplate, shield, helmet); it burns until BURN. */
    public static final int SILENCE = 30;
    public static final int[] BEATS = {30, 38, 46, 54, 62};
    public static final int BURN = 20 * 90;
    public static final float WIND = 10, UNDEAD_REACH = 12, CALLS = 96;
    public static final int PIECE_COLD = 20 * 60 * 20, SET_COLD = 20 * 60 * 60;
    /** Netherite's numbers, four pieces; Protection IV on all four takes 64% off what protection can. */
    public static final double ARMOUR = 20, TOUGHNESS = 12;
    public static final float PROTECTED = 0.36f;

    static final String TOGETHER_FOR = "darktorch_whole_together", LIT = "darktorch_whole_lit", TURNS_UNTIL = "darktorch_michael_turns", BURNT = "darktorch_michael_burnt";
    private static final Identifier ID = darktorch.DarkTorchMod.id("whole_armour");

    public static List<Item> pieces() {
        return List.of(Relics.SHOES_OF_PEACE.get(), Relics.BELT_OF_TRUTH.get(), Relics.PECTORAL_OF_RIGHTEOUSNESS.get(), Relics.SHIELD_OF_FAITH.get(), Relics.HELMET_OF_SALVATION.get());
    }

    public static boolean piece(ItemStack s) {
        return !s.isEmpty() && (pieces().contains(s.getItem()) || s.is(Relics.MICHAELS_SWORD.get()));
    }

    /** Its own powers are gone for now. */
    public static boolean cold(ItemStack s, long now) {
        return now < s.getOrDefault(Relics.COLD_UNTIL.get(), 0L);
    }

    /** It can't be part of a lighting yet. */
    static boolean setCold(ItemStack s, long now) {
        return now < s.getOrDefault(Relics.SET_COLD_UNTIL.get(), 0L);
    }

    /** How many of the five are on (and not cold). */
    public static int worn(Player p) {
        int n = 0;
        for (Item i : pieces()) if (Relics.isWorn(p, i)) n++;
        return n;
    }

    static long lit(Player p) {
        return p.getPersistentData().getLongOr(LIT, 0L);
    }

    /** From the lighting until it goes out: nothing comes off. */
    public static boolean locked(Player p) {
        return lit(p) > 0;
    }

    /** From the wind until it goes out. */
    public static boolean burning(Player p) {
        long lit = lit(p), age = p.level().getGameTime() - lit;
        return lit > 0 && age >= SILENCE && age < BURN;
    }

    static boolean ready(ServerPlayer p) {
        if (worn(p) < 5 || p.getPersistentData().getIntOr(TOGETHER_FOR, 0) < TOGETHER) return false;
        long now = p.level().getGameTime();
        for (ItemStack s : Relics.worn(p)) if (piece(s) && setCold(s, now)) return false;
        return true;
    }

    public static final class Sword extends RelicItem {
        public Sword(Properties properties) {
            super(properties, Grade.BRIAH, true);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (hand != InteractionHand.MAIN_HAND || cold(stack, level.getGameTime())) return InteractionResult.PASS;
            if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
            if (p.isShiftKeyDown() && !locked(p) && !setCold(stack, level.getGameTime()) && ready(p)) {
                light(p);
                return InteractionResult.SUCCESS_SERVER;
            }
            if (locked(p)) return InteractionResult.PASS;
            turn(p, stack);
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    /** The Turning: it leaves your hand and wheels about you. */
    static void turn(ServerPlayer p, ItemStack stack) {
        p.getPersistentData().putLong(TURNS_UNTIL, p.level().getGameTime() + TURNING);
        p.getCooldowns().addCooldown(stack, TURN_EVERY);
        RelicShow.on(p, RelicShow.Kind.TURNING, TURNING);
        p.level().playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.7f, 0.6f);
    }

    static boolean turning(Player p) {
        return p.level().getGameTime() < p.getPersistentData().getLongOr(TURNS_UNTIL, 0L);
    }

    static boolean holds(Player p) {
        ItemStack s = p.getMainHandItem();
        return s.is(Relics.MICHAELS_SWORD.get()) && !cold(s, p.level().getGameTime());
    }

    public static void light(ServerPlayer p) {
        p.getPersistentData().putLong(LIT, p.level().getGameTime());
        p.removeEffect(MobEffects.SLOWNESS);
        p.removeEffect(MobEffects.LEVITATION);
        RelicShow.on(p, RelicShow.Kind.WHOLE_ARMOUR, BURN, 0);
    }

    /** Every tick. */
    static void tick(ServerPlayer p) {
        tick(p, p.level().getGameTime());
    }

    /** For tests, at a time of their own. */
    public static void tick(ServerPlayer p, long now) {
        // Worn together, the pieces count up to being ready, and glow together when they are.
        int together = worn(p) == 5 ? Math.min(TOGETHER, p.getPersistentData().getIntOr(TOGETHER_FOR, 0) + 1) : 0;
        if (p.getPersistentData().getIntOr(TOGETHER_FOR, 0) != together) p.getPersistentData().putInt(TOGETHER_FOR, together);
        if (now % 20 == 0) mark(p, together >= TOGETHER);
        long lit = lit(p);
        if (lit > 0) {
            long age = now - lit;
            if (age == SILENCE) wind(p);
            if (age >= BURN || age < 0) out(p, now);
            else if (age >= SILENCE) burn(p, age);
        } else if (p.getPersistentData().contains(LIT)) p.getPersistentData().remove(LIT);
        if (turning(p) || burning(p)) wheel(p, now);
        else unarm(p);
    }

    /** The pieces worn together: whether they're ready, kept on each stack so the look can show it. */
    private static void mark(ServerPlayer p, boolean ready) {
        if (!Relics.ours()) return;
        List<ItemStack> places = Relics.places(p);
        for (int i = 0; i < places.size(); i++) {
            ItemStack s = places.get(i);
            if (!piece(s) || s.getOrDefault(Relics.READY.get(), false) == ready) continue;
            ItemStack now = s.copy();
            if (ready) now.set(Relics.READY.get(), true);
            else now.remove(Relics.READY.get());
            Relics.put(p, i, now);
        }
    }

    /** The rush of wind: everything that can be fought within 10 blocks is thrown back. Blocks and those who can't be fought aren't moved. */
    private static void wind(ServerPlayer p) {
        ServerLevel level = p.level();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(WIND), e -> e != p && e.isAlive() && e.distanceTo(p) <= WIND)) {
            if (!fair(p, e)) continue;
            Vec3 away = e.position().subtract(p.position()).multiply(1, 0, 1);
            if (away.lengthSqr() < 1e-4) away = new Vec3(1, 0, 0);
            away = away.normalize().scale(1.6 * (1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)));
            e.push(away.x, 0.45, away.z);
            e.needsSync = true;
        }
        level.playSound(null, p.blockPosition(), SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 1.5f, 0.6f);
    }

    /** Whether it may touch someone: not yourself, your own pets or those you're allied with, nor a player you couldn't fight. */
    private static boolean fair(ServerPlayer p, Entity e) {
        if (e == p || e.isAlliedTo(p) || e instanceof OwnableEntity o && p.getUUID().equals(o.getOwnerReference() == null ? null : o.getOwnerReference().getUUID())) return false;
        return !(e instanceof Player other) || p.canHarmPlayer(other);
    }

    private static void burn(ServerPlayer p, long age) {
        arm(p);
        ServerLevel level = p.level();
        if (age % 20 == 0)
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(UNDEAD_REACH), e -> e.is(EntityTypeTags.UNDEAD) && e.distanceTo(p) <= UNDEAD_REACH))
                if (fair(p, e)) {
                    e.igniteForSeconds(3);
                    e.getPersistentData().putLong(BURNT, level.getGameTime() + 200);
                }
        // Every hostile thing within 96 blocks sees it and comes.
        if (age % 40 == 0)
            for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(CALLS), m -> m instanceof Enemy && m.isAlive() && m.distanceTo(p) <= CALLS))
                if (m.getTarget() == null && m.canAttack(p)) m.setTarget(p);
    }

    /** The best armour in the game, in place of their own, and nothing moves them. */
    private static void arm(ServerPlayer p) {
        instead(p, Attributes.ARMOR, ARMOUR);
        instead(p, Attributes.ARMOR_TOUGHNESS, TOUGHNESS);
        instead(p, Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    private static void instead(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double to) {
        AttributeInstance a = p.getAttribute(attribute);
        if (a == null) return;
        AttributeModifier ours = a.getModifier(ID);
        double without = a.getValue() - (ours == null ? 0 : ours.amount());
        Rings.set(p, attribute, ID, to - without, AttributeModifier.Operation.ADD_VALUE);
    }

    private static void unarm(ServerPlayer p) {
        for (var a : List.of(Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS, Attributes.KNOCKBACK_RESISTANCE)) Rings.set(p, a, ID, 0, AttributeModifier.Operation.ADD_VALUE);
    }

    /** The Sword wheeling: what comes within 3 blocks burns each second, and arrows that come in are destroyed. */
    private static void wheel(ServerPlayer p, long now) {
        ServerLevel level = p.level();
        AABB round = p.getBoundingBox().inflate(TURN_REACH);
        for (Projectile shot : level.getEntitiesOfClass(Projectile.class, round, s -> s.getOwner() != p && s.distanceTo(p) <= TURN_REACH + 0.5)) {
            level.sendParticles(ParticleTypes.FLAME, shot.getX(), shot.getY(), shot.getZ(), 4, 0.1, 0.1, 0.1, 0.01);
            shot.discard();
        }
        if (now % 20 != 0) return;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, round, e -> e.isAlive() && e.distanceTo(p) <= TURN_REACH))
            if (fair(p, e)) {
                e.igniteForSeconds(BURNS);
                e.hurtServer(level, p.damageSources().playerAttack(p), TURN_HARM);
            }
    }

    /** Going out: the flames drop, and all six go cold, each for itself. */
    static void out(ServerPlayer p, long now) {
        p.getPersistentData().remove(LIT);
        p.getPersistentData().putInt(TOGETHER_FOR, 0);
        unarm(p);
        if (Relics.ours()) {
            List<ItemStack> places = Relics.places(p);
            for (int i = 0; i < places.size(); i++) if (piece(places.get(i))) Relics.put(p, i, chill(places.get(i).copy(), now));
        }
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(Relics.MICHAELS_SWORD.get())) inv.setItem(i, chill(inv.getItem(i).copy(), now));
        RelicShow.on(p, RelicShow.Kind.WHOLE_ARMOUR, 20, 1);
    }

    private static ItemStack chill(ItemStack s, long now) {
        s.set(Relics.COLD_UNTIL.get(), now + PIECE_COLD);
        s.set(Relics.SET_COLD_UNTIL.get(), now + SET_COLD);
        s.remove(Relics.READY.get());
        return s;
    }

    // ---- Events ----

    /** What it hits burns, and the undead take half again. */
    static void struck(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        LivingEntity e = event.getEntity();
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || event.getSource().getDirectEntity() != p || !holds(p)) return;
        e.igniteForSeconds(BURNS);
        e.getPersistentData().putLong(BURNT, p.level().getGameTime() + 200);
        if (e.is(EntityTypeTags.UNDEAD)) event.setAmount(event.getAmount() * UNDEAD);
    }

    /**
     * Lit, the armour's enchantment is Protection IV on all four, in place of their own: what their own enchantments took off is put
     * back, and Protection IV's share taken instead. (Armour and effects have already had their turn; enchantments come last.)
     */
    static void protected_(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !burning(p) || event.getSource().is(DamageTypeTags.BYPASSES_ENCHANTMENTS)) return;
        float before = event.getNewDamage() + event.getContainer().getReduction(net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction.ENCHANTMENTS);
        event.setNewDamage(before * PROTECTED);
    }

    /** A full swing strikes all round; while it wheels on its own it can't be swung. */
    static void swing(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !holds(p)) return;
        if (turning(p) && !burning(p)) {
            event.setCanceled(true);
            return;
        }
        if (p.getAttackStrengthScale(0.5f) < 0.9f) return;
        round(p, event.getTarget());
    }

    /** Everything within 3.5 blocks but the one aimed at, at three quarters. */
    public static void round(ServerPlayer p, Entity aimed) {
        float harm = (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE) * ROUND_SHARE;
        ServerLevel level = p.level();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(ROUND), e -> e != aimed && e.isAlive() && e.distanceTo(p) <= ROUND && !(e instanceof net.minecraft.world.entity.decoration.ArmorStand)))
            if (fair(p, e)) e.hurtServer(level, p.damageSources().playerAttack(p), harm);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.getX(), p.getY(0.6), p.getZ(), 1, 0, 0, 0, 0);
    }

    /** What dies by the blade or its fire leaves only ash and experience. A boss keeps its drops. */
    static void ash(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        LivingEntity e = event.getEntity();
        if (ClarentItem.great(e) || e instanceof Player) return;
        var source = event.getSource();
        boolean blade = source.getEntity() instanceof ServerPlayer p && source.getDirectEntity() == p && holds(p);
        boolean fire = source.is(DamageTypeTags.IS_FIRE) && e.level().getGameTime() < e.getPersistentData().getLongOr(BURNT, 0L);
        if (!blade && !fire) return;
        event.setCanceled(true);
        if (e.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.WHITE_ASH, e.getX(), e.getY(0.5), e.getZ(), 40, 0.4, 0.5, 0.4, 0.02);
    }

    /** You stand: nothing throws you back, slows you or lifts you. */
    static void stand(net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent event) {
        if (event.getEntity() instanceof Player p && burning(p)) event.setCanceled(true);
    }

    static void unmoved(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable event) {
        var effect = event.getEffectInstance().getEffect();
        if (event.getEntity() instanceof Player p && burning(p) && (effect.is(MobEffects.SLOWNESS) || effect.is(MobEffects.LEVITATION) || effect.is(MobEffects.WEAVING) || effect.is(MobEffects.OOZING)))
            event.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    /** Dying while it burns puts it out: the pieces drop as they would, cold. */
    static void died(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && locked(p)) out(p, p.level().getGameTime());
    }

    /** Each piece's line: one of six, how many are worn together, and whether it's cold. */
    static void tooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
        ItemStack s = event.getItemStack();
        if (!piece(s)) return;
        Player p = event.getEntity();
        int n = p == null ? 0 : worn(p);
        event.getToolTip().add(Component.translatable("relic.darktorch.whole_armour.one_of_six", n).withStyle(net.minecraft.ChatFormatting.GOLD));
        long now = p == null ? 0 : p.level().getGameTime();
        if (cold(s, now)) event.getToolTip().add(Component.translatable("relic.darktorch.whole_armour.cold", (s.get(Relics.COLD_UNTIL.get()) - now) / 1200 + 1).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        else if (setCold(s, now)) event.getToolTip().add(Component.translatable("relic.darktorch.whole_armour.set_cold", (s.get(Relics.SET_COLD_UNTIL.get()) - now) / 1200 + 1).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        else if (s.getOrDefault(Relics.READY.get(), false)) event.getToolTip().add(Component.translatable("relic.darktorch.whole_armour.ready").withStyle(net.minecraft.ChatFormatting.YELLOW));
    }
}
