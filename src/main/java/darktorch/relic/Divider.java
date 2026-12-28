package darktorch.relic;

import darktorch.DarkTorchMod;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.living.MobSplitEvent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import java.util.WeakHashMap;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * The Divider (relics/build-entries/01-keter.md, with the council's fix). With an empty main hand, lay it on a mob and hold for a
 * second: a crack of light creeps down it, and the mob comes apart into two, each with half the health it had and all of its strength. The second is a fresh one of the
 * same kind with empty hands, which drops only what its kind always drops, less anything in {@code darktorch:divider_never}. Both
 * give half experience, and neither can be divided again. It rests 20 seconds (config). A villager's second is a nitwit, a cube's
 * second is its size, and the mark passes to whatever a divided mob splits or turns into (balance/floor-changes.md, Part R5).
 * Provisional, for AL's review.
 */
public final class Divider {
    private Divider() {}

    public static final TagKey<Item> NEVER = TagKey.create(Registries.ITEM, DarkTorchMod.id("divider_never"));
    public static final int HOLD = 20, LETS_GO = 8, FREEZE = 12, GROWS = 10;

    /** For everyone near: a crack that has come this many ticks of the way down a mob. */
    public record Crack(int mob, int ticks) implements CustomPacketPayload {
        static final Type<Crack> TYPE = new Type<>(DarkTorchMod.id("divider_crack"));
        static final StreamCodec<RegistryFriendlyByteBuf, Crack> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Crack::mob, ByteBufCodecs.VAR_INT, Crack::ticks, Crack::new);

        @Override
        public Type<Crack> type() {
            return TYPE;
        }
    }

    /** For everyone near: a mob has come apart. The first keeps its right half, and the second is what its left half becomes. */
    public record Halves(int first, int second) implements CustomPacketPayload {
        static final Type<Halves> TYPE = new Type<>(DarkTorchMod.id("divider_halves"));
        static final StreamCodec<RegistryFriendlyByteBuf, Halves> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Halves::first, ByteBufCodecs.VAR_INT, Halves::second, Halves::new);

        @Override
        public Type<Halves> type() {
            return TYPE;
        }
    }

    /** Set by the client. */
    public static java.util.function.Consumer<Crack> crack = c -> {};
    public static java.util.function.Consumer<Halves> halves = h -> {};

    static void payloads(PayloadRegistrar net) {
        net.playToClient(Crack.TYPE, Crack.CODEC, (m, c) -> crack.accept(m));
        net.playToClient(Halves.TYPE, Halves.CODEC, (m, c) -> halves.accept(m));
    }

    private static void show(Mob m, CustomPacketPayload payload) {
        for (ServerPlayer p : ((ServerLevel) m.level()).players()) if (p.distanceToSqr(m) < 96 * 96) RelicNet.send(p, payload);
    }

    /** Mobs held still while they come apart, until when, and which way each steps then. */
    private record Held(long until, Vec3 step) {}
    private static final Map<Mob, Held> HELD = new WeakHashMap<>();

    /** Nothing about a mob goes on while it comes apart: it neither moves nor thinks nor falls. Then the halves step apart. */
    static void held(EntityTickEvent.Pre event) {
        if (HELD.isEmpty() || !(event.getEntity() instanceof Mob m) || m.level().isClientSide()) return;
        Held h = HELD.get(m);
        if (h == null) return;
        if (m.level().getGameTime() < h.until) {
            event.setCanceled(true);
            return;
        }
        HELD.remove(m);
        m.push(h.step.x, h.step.y, h.step.z);
    }

    /** Its rest, in ticks. */
    public static int rests() {
        return darktorch.ModConfigs.DIVIDER_REST.getAsInt() * 20;
    }
    private static final String MARK = "darktorch_divided", TWIN = "darktorch_twin", RESTED = "darktorch_divider_rested";
    private record Laying(UUID on, long since, long last) {}
    private static final Map<UUID, Laying> LAYING = new HashMap<>();

    /** Refused: bosses and anything as big, the wandering trader, pets, players, copies, Kings, and anything already divided. */
    public static boolean divisible(Mob m) {
        if (ClarentItem.great(m) || ClarentItem.huge(m) || m instanceof WanderingTrader) return false;
        if (m instanceof OwnableEntity o && o.getOwnerReference() != null) return false;
        if (m instanceof darktorch.king.KingOfTithes || m.getPersistentData().contains(MARK)) return false;
        if (m instanceof darktorch.abyss.mob.RisenPlayer || m instanceof Sleepwalker) return false;
        return true;
    }

    /** Held use on a mob with an empty hand: after a second, it divides. */
    static void laid(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer p) || !(event.getTarget() instanceof Mob m)) return;
        if (!p.getMainHandItem().isEmpty() || !Relics.isWorn(p, Relics.DIVIDER.get())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS_SERVER);
        ServerLevel level = p.level();
        long now = level.getGameTime();
        if (now < p.getPersistentData().getLongOr(RESTED, Long.MIN_VALUE / 2) || !divisible(m) || !level.mayInteract(p, m.blockPosition())) return;
        Laying was = LAYING.get(p.getUUID());
        if (was == null || !was.on.equals(m.getUUID()) || now - was.last > LETS_GO) was = new Laying(m.getUUID(), now, now);
        LAYING.put(p.getUUID(), new Laying(was.on, was.since, now));
        if (now - was.since >= HOLD) {
            LAYING.remove(p.getUUID());
            divide(level, m, p);
            return;
        }
        // A crack of light creeps down it from the head, for as long as the hand stays.
        show(m, new Crack(m.getId(), (int) (now - was.since)));
        level.sendParticles(ParticleTypes.END_ROD, m.getX(), m.getY() + m.getBbHeight() * (1 - (now - was.since) / (float) HOLD), m.getZ(), 1, 0.05, 0.05, 0.05, 0);
    }

    /** It comes apart: half the health each, the second fresh and empty-handed. Returns the second. */
    public static Mob divide(ServerLevel level, Mob m, ServerPlayer by) {
        @SuppressWarnings("unchecked")
        Mob twin = (Mob) m.getType().create(level, EntitySpawnReason.MOB_SUMMONED);
        if (twin == null) return null;
        float half = Math.max(1, m.getHealth() / 2);
        twin.snapTo(m.getX(), m.getY(), m.getZ(), m.getYRot(), m.getXRot());
        twin.yBodyRot = twin.yBodyRotO = m.yBodyRot;
        twin.yHeadRot = twin.yHeadRotO = m.yHeadRot;
        twin.setBaby(m.isBaby());
        // The size first, so that the health it's given is halved from the right whole.
        if (m instanceof AbstractCubeMob cube && twin instanceof AbstractCubeMob other) other.setSize(cube.getSize(), true);
        // A villager's second is a nitwit, with no trades.
        if (m instanceof Villager v && twin instanceof Villager w)
            w.setVillagerData(v.getVillagerData().withProfession(level.registryAccess(), VillagerProfession.NITWIT));
        level.addFreshEntity(twin);
        twin.setHealth(half);
        m.setHealth(half);
        m.getPersistentData().putBoolean(MARK, true);
        twin.getPersistentData().putBoolean(MARK, true);
        twin.getPersistentData().putBoolean(TWIN, true);
        // Both are held fast while the crack opens. Then they step apart, and stand while each grows its missing side.
        Vec3 side = m.calculateViewVector(0, m.yBodyRot).cross(new Vec3(0, 1, 0)).normalize().scale(0.25);
        long until = level.getGameTime() + FREEZE;
        HELD.put(m, new Held(until, side.add(0, 0.1, 0)));
        HELD.put(twin, new Held(until, side.scale(-1).add(0, 0.1, 0)));
        for (Mob one : new Mob[] {m, twin}) {
            one.setDeltaMovement(Vec3.ZERO);
            one.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, FREEZE + GROWS, 9, false, false));
        }
        show(m, new Halves(m.getId(), twin.getId()));
        if (by != null) {
            by.getPersistentData().putLong(RESTED, level.getGameTime() + rests());
            // Its light goes out while it rests.
            var places = Relics.places(by);
            for (int i = 0; i < places.size(); i++) if (places.get(i).is(Relics.DIVIDER.get())) {
                var glove = places.get(i).copy();
                glove.set(Relics.RESTS_UNTIL.get(), level.getGameTime() + rests());
                Relics.put(by, i, glove);
            }
            if (m.getTarget() == null) twin.setTarget(null);
        }
        level.playSound(null, m.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1f, 0.6f);
        return twin;
    }

    public static boolean resting(ServerPlayer p) {
        return p.level().getGameTime() < p.getPersistentData().getLongOr(RESTED, Long.MIN_VALUE / 2);
    }

    public static void rest(ServerPlayer p, boolean on) {
        if (on) p.getPersistentData().putLong(RESTED, p.level().getGameTime() + rests());
        else p.getPersistentData().remove(RESTED);
    }

    /**
     * The second carries little: only what its kind always drops, never what only a player's kill brings (a zombie's iron, carrot or
     * potato), and nothing on the never-list or that is a relic. Its drops are rolled again as if no player had killed it.
     */
    static void twinDrops(LivingDropsEvent event) {
        var e = event.getEntity();
        if (!e.getPersistentData().contains(TWIN) || !(e.level() instanceof ServerLevel level)) return;
        var table = e.getLootTable();
        java.util.List<net.minecraft.world.item.ItemStack> rolled = new java.util.ArrayList<>();
        if (table.isPresent()) e.dropFromLootTable(level, event.getSource(), false, table.get(), rolled::add);
        event.getDrops().clear();
        for (var stack : rolled) if (!stack.is(NEVER) && Grade.of(stack) == null)
            event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(level, e.getX(), e.getY(), e.getZ(), stack));
    }

    /** Both halves give half experience. */
    static void halfExperience(LivingExperienceDropEvent event) {
        if (event.getEntity().getPersistentData().contains(MARK)) event.setDroppedExperience(event.getDroppedExperience() / 2);
    }

    /** A divided cube's pieces are divided too, and so is a copy's: the mark and the twin's lot pass on. */
    static void split(MobSplitEvent event) {
        for (Mob child : event.getChildren()) pass(event.getParent(), child);
    }

    /** A mob that turns into another (a zombie drowning, a villager struck) keeps its mark. */
    static void turned(LivingConversionEvent.Post event) {
        pass(event.getEntity(), event.getOutcome());
    }

    private static void pass(net.minecraft.world.entity.Entity from, net.minecraft.world.entity.Entity to) {
        for (String key : new String[] {MARK, TWIN}) if (from.getPersistentData().contains(key)) to.getPersistentData().putBoolean(key, true);
    }

    public static boolean divided(Mob m) {
        return m.getPersistentData().contains(MARK);
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        HELD.clear();
        LAYING.clear();
    }
}
