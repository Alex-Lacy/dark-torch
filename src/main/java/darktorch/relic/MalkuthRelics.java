package darktorch.relic;

import darktorch.DarkTorchMod;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Four of Malkuth's relics (relics/build-entries/11-malkuth.md): Bare Feet, the Fig Leaf, the Backblast and the Four
 * Rivers. Provisional, for AL's review.
 */
public final class MalkuthRelics {
    private MalkuthRelics() {}

    // ---- Bare Feet ----

    /** A heart every 6 seconds on natural ground (the council's fix), and half again as much harm off it. */
    public static final int MENDS_EVERY = 6 * 20;
    static final float OFF_THE_GROUND = 1.5f;
    private static final Identifier BARE = DarkTorchMod.id("bare_feet");

    /** Earth, sand, gravel, clay, stone as it lies: not planks, glass or brick. */
    public static boolean natural(BlockState s) {
        return s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.BASE_STONE_NETHER) || s.is(BlockTags.TERRACOTTA)
                || s.is(net.minecraft.world.level.block.Blocks.GRAVEL) || s.is(net.minecraft.world.level.block.Blocks.CLAY) || s.is(net.minecraft.world.level.block.Blocks.SNOW_BLOCK)
                || s.is(BlockTags.NYLIUM) || s.is(net.minecraft.world.level.block.Blocks.MUD) || s.is(net.minecraft.world.level.block.Blocks.MOSS_BLOCK);
    }

    public static boolean onEarth(Player p) {
        return p.onGround() && natural(p.level().getBlockState(p.getOnPos()));
    }

    /** Every tick: nothing moves you on the earth, and every 6 seconds it mends a heart (as natural healing, so what stops that stops this). */
    static void bareFeet(ServerPlayer p) {
        boolean on = Relics.isWorn(p, Relics.BARE_FEET.get()) && onEarth(p);
        Rings.set(p, Attributes.KNOCKBACK_RESISTANCE, BARE, on ? 1 : 0, AttributeModifier.Operation.ADD_VALUE);
        if (on && p.tickCount % MENDS_EVERY == 0 && p.getHealth() < p.getMaxHealth()) p.heal(2);
    }

    static void offTheGround(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player p && Relics.isWorn(p, Relics.BARE_FEET.get()) && !p.onGround()) event.setAmount(event.getAmount() * OFF_THE_GROUND);
    }

    // ---- The Fig Leaf ----

    /** Plain netherite, piece by piece: helmet, chestplate, leggings (the leaf), boots. */
    static final double ARMOUR = 3 + 8 + 6 + 3, TOUGHNESS = 3 * 4, KNOCKBACK = 0.1 * 4, QUICKER = 0.2;
    private static final Identifier LEAF = DarkTorchMod.id("fig_leaf");

    public static boolean leafAlone(Player p) {
        return p.getItemBySlot(EquipmentSlot.LEGS).is(Relics.FIG_LEAF.get()) && p.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
                && p.getItemBySlot(EquipmentSlot.CHEST).isEmpty() && p.getItemBySlot(EquipmentSlot.FEET).isEmpty();
    }

    /** Every 10 ticks: wear nothing else and it is as good as netherite, and you are quicker; wear anything else and it is a leaf. */
    static void figLeaf(ServerPlayer p) {
        boolean alone = leafAlone(p);
        Rings.set(p, Attributes.ARMOR, LEAF, alone ? ARMOUR : 0, AttributeModifier.Operation.ADD_VALUE);
        Rings.set(p, Attributes.ARMOR_TOUGHNESS, LEAF, alone ? TOUGHNESS : 0, AttributeModifier.Operation.ADD_VALUE);
        Rings.set(p, Attributes.KNOCKBACK_RESISTANCE, LEAF, alone ? KNOCKBACK : 0, AttributeModifier.Operation.ADD_VALUE);
        Rings.set(p, Attributes.MOVEMENT_SPEED, LEAF, alone ? QUICKER : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    // ---- The Backblast ----

    public static final int BLAST_EVERY = 25 * 20;
    public static final double CONE = 10, CONE_COS = Math.cos(Math.toRadians(30)), RECOIL = 3.2;
    static final float NEAR = 24, FAR = 8;
    private static final String BLAST_READY = "darktorch_backblast_ready";

    public static final class Backblast extends RelicItem implements RelicItem.Power {
        public Backblast(Properties properties) {
            super(properties, Grade.BRIAH, true);
        }

        @Override
        public boolean power(ServerPlayer p, ItemStack stack) {
            return blast(p) >= 0;
        }
    }

    /** A blast in a cone in front of you, and you go the other way. Returns how many it hit, or -1 if it wasn't ready. */
    public static int blast(ServerPlayer p) {
        ServerLevel level = p.level();
        long now = level.getGameTime();
        if (now < p.getPersistentData().getLongOr(BLAST_READY, 0)) return -1;
        p.getPersistentData().putLong(BLAST_READY, now + BLAST_EVERY);
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1);
        int hit = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(CONE), e -> e != p && e.isAlive())) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
            double d = to.length();
            if (d > CONE || d < 1e-3 || to.normalize().dot(look) < CONE_COS) continue;
            float harm = (float) (NEAR - (NEAR - FAR) * d / CONE);
            e.hurtServer(level, p.damageSources().explosion(p, p), harm);
            Vec3 away = to.normalize().scale(1.6 * (1.2 - d / CONE));
            e.push(away.x, away.y + 0.5, away.z);
            e.needsSync = true;
            hit++;
        }
        RelicShow.at(level, RelicShow.Kind.BLAST, eye.add(0, -0.3, 0), look, 50);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION, eye.x + look.x * 2, eye.y + look.y * 2, eye.z + look.z * 2, 3, 0.8, 0.8, 0.8, 0);
        level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1f, 1.3f);
        // The recoil: straight backwards, about 25 blocks. Aim down and it is a jump.
        Vec3 back = look.scale(-RECOIL);
        p.setDeltaMovement(back.x, back.y + 0.35, back.z);
        p.needsSync = true;
        return hit;
    }

    // ---- The Four Rivers ----

    public enum River { EARTH, FIRE, WATER, AIR }
    public static final int TURNS_EVERY = 8 * 20;
    private static final String TURNED = "darktorch_four_rivers_turned";
    private static final Identifier RIVERS = DarkTorchMod.id("four_rivers");

    public static final class FourRivers extends RelicItem implements RelicItem.Power {
        public FourRivers(Properties properties) {
            super(properties, Grade.BRIAH, true);
        }

        @Override
        public boolean power(ServerPlayer p, ItemStack stack) {
            return turn(p, stack);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<net.minecraft.network.chat.Component> out, net.minecraft.world.item.TooltipFlag flag) {
            super.appendHoverText(stack, context, display, out, flag);
            out.accept(net.minecraft.network.chat.Component.translatable("item.darktorch.four_rivers.now", net.minecraft.network.chat.Component.translatable("item.darktorch.four_rivers." + river(stack).name().toLowerCase(java.util.Locale.ROOT))).withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }

    public static River river(ItemStack stack) {
        return River.values()[Math.floorMod(stack.getOrDefault(Relics.RIVER.get(), 0), 4)];
    }

    /** To the next river, always in the same order, at most once every 8 seconds. */
    public static boolean turn(ServerPlayer p, ItemStack stack) {
        long now = p.level().getGameTime();
        if (now < p.getPersistentData().getLongOr(TURNED, Long.MIN_VALUE / 2) + TURNS_EVERY) return false;
        p.getPersistentData().putLong(TURNED, now);
        stack.set(Relics.RIVER.get(), (river(stack).ordinal() + 1) % 4);
        p.level().playSound(null, p.blockPosition(), SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.6f, 0.8f + 0.2f * river(stack).ordinal());
        rivers(p);
        RelicShow.on(p, RelicShow.Kind.RIVER, 40, river(stack).ordinal());
        return true;
    }

    /** The river you're in, or null without the cords. */
    public static River in(Player p) {
        for (ItemStack s : Relics.worn(p)) if (s.is(Relics.FOUR_RIVERS.get())) return river(s);
        return null;
    }

    /** Every 10 ticks: what the river gives and takes that the attributes can carry. */
    static void rivers(ServerPlayer p) {
        River r = in(p);
        Rings.set(p, Attributes.KNOCKBACK_RESISTANCE, RIVERS, r == River.EARTH ? 1 : 0, AttributeModifier.Operation.ADD_VALUE);
        Rings.set(p, Attributes.BLOCK_BREAK_SPEED, RIVERS, r == River.EARTH ? 1 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        Rings.set(p, Attributes.JUMP_STRENGTH, RIVERS, r == River.EARTH ? -1 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        Rings.set(p, Attributes.MOVEMENT_SPEED, RIVERS, r == River.AIR ? 1 / 3.0 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        Rings.set(p, Attributes.FALL_DAMAGE_MULTIPLIER, RIVERS, r == River.AIR ? -1 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        Rings.set(p, Attributes.ARMOR, RIVERS, r == River.AIR ? -0.5 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        Rings.set(p, Attributes.ATTACK_DAMAGE, RIVERS, r == River.WATER ? -1 / 3.0 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    /** Fire: your blows burn, and fire does half again as much to you. */
    static void riverHarm(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Player by && by == event.getSource().getDirectEntity() && in(by) == River.FIRE) event.getEntity().igniteForSeconds(4);
        if (event.getEntity() instanceof Player p && in(p) == River.FIRE && event.getSource().is(DamageTypeTags.IS_FIRE)) event.setAmount(event.getAmount() * 1.5f);
    }

    /** Water: healing on you is doubled. */
    static void riverHeal(net.neoforged.neoforge.event.entity.living.LivingHealEvent event) {
        if (event.getEntity() instanceof Player p && in(p) == River.WATER) event.setAmount(event.getAmount() * 2);
    }
}
